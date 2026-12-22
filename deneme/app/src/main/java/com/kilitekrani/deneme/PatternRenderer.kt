package com.kilitekrani.deneme

import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES30
import android.os.Handler
import android.os.HandlerThread
import android.view.Choreographer
import android.view.Surface
import java.util.concurrent.CountDownLatch

/** Nokta desenini kendi iş parçacığında çizer; animasyon bitince hiç kare üretmez. */
class PatternRenderer(private val report: (String) -> Unit) : Choreographer.FrameCallback {
    private val thread = HandlerThread("desen-gl").apply { start() }
    private val handler = Handler(thread.looper)

    private var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var context: EGLContext = EGL14.EGL_NO_CONTEXT
    private var config: EGLConfig? = null
    private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
    private var program = 0
    private var phaseLocation = 0
    private var sizeLocation = 0

    private var running = false
    private var startNanos = 0L
    private var lastFrameNanos = 0L
    private var startPhase = 0f
    private var phase = 0f
    private var frames = 0
    private var totalMs = 0.0
    private var worstMs = 0.0

    fun play(surface: Surface) {
        handler.post {
            if (!attach(surface)) return@post
            surface.setFrameRate(FPS, Surface.FRAME_RATE_COMPATIBILITY_DEFAULT)
            running = true
            startNanos = 0L
            lastFrameNanos = 0L
            startPhase = phase
            frames = 0
            totalMs = 0.0
            worstMs = 0.0
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun stop() {
        handler.post { finish("durduruldu") }
    }

    fun drawStill(surface: Surface) {
        handler.post { if (attach(surface)) draw() }
    }

    /** Yüzey yok edilmeden önce GL'in onu bıraktığından emin olur. */
    fun releaseSurface() {
        val done = CountDownLatch(1)
        handler.post {
            finish("yüzey kapandı")
            detach()
            done.countDown()
        }
        done.await()
    }

    fun shutdown() {
        handler.post {
            finish("motor kapandı")
            detach()
            if (display != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglDestroyContext(display, context)
                EGL14.eglReleaseThread()
                display = EGL14.EGL_NO_DISPLAY
            }
        }
        thread.quitSafely()
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        if (startNanos == 0L) startNanos = frameTimeNanos
        val elapsed = (frameTimeNanos - startNanos) / 1e9f
        // Panel 60-120 Hz arası gezebilir; zamanı ölçerek 30 FPS'te kalırız.
        if (frameTimeNanos - lastFrameNanos >= FRAME_NANOS - TOLERANCE_NANOS) {
            lastFrameNanos = frameTimeNanos
            val t = (elapsed / DURATION_SECONDS).coerceIn(0f, 1f)
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            phase = startPhase + TRAVEL * eased
            draw()
        }
        if (elapsed >= DURATION_SECONDS) finish("bitti") else Choreographer.getInstance().postFrameCallback(this)
    }

    private fun finish(reason: String) {
        if (!running) return
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
        phase %= PHASE_PERIOD
        val average = if (frames == 0) 0.0 else totalMs / frames
        report("%s: %d kare, ortalama %.2f ms, en kötü %.2f ms".format(reason, frames, average, worstMs))
    }

    private fun draw() {
        val begin = System.nanoTime()
        val size = IntArray(2)
        EGL14.eglQuerySurface(display, eglSurface, EGL14.EGL_WIDTH, size, 0)
        EGL14.eglQuerySurface(display, eglSurface, EGL14.EGL_HEIGHT, size, 1)
        GLES30.glViewport(0, 0, size[0], size[1])
        GLES30.glUseProgram(program)
        GLES30.glUniform1f(phaseLocation, phase)
        GLES30.glUniform2f(sizeLocation, size[0].toFloat(), size[1].toFloat())
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
        GLES30.glFinish() // Yalnızca denemede: GPU süresini de ölçmek için.
        val ms = (System.nanoTime() - begin) / 1e6
        EGL14.eglSwapBuffers(display, eglSurface)
        frames++
        totalMs += ms
        worstMs = maxOf(worstMs, ms)
    }

    private fun attach(surface: Surface): Boolean {
        if (eglSurface != EGL14.EGL_NO_SURFACE) return true
        if (!surface.isValid) return false
        if (display == EGL14.EGL_NO_DISPLAY) createContext()
        eglSurface = EGL14.eglCreateWindowSurface(display, config, surface, intArrayOf(EGL14.EGL_NONE), 0)
        if (eglSurface == EGL14.EGL_NO_SURFACE ||
            !EGL14.eglMakeCurrent(display, eglSurface, eglSurface, context)
        ) {
            report("HATA: EGL yüzeyi açılamadı 0x${Integer.toHexString(EGL14.eglGetError())}")
            detach()
            return false
        }
        if (program == 0) createProgram()
        return true
    }

    private fun detach() {
        if (eglSurface == EGL14.EGL_NO_SURFACE) return
        EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        EGL14.eglDestroySurface(display, eglSurface)
        eglSurface = EGL14.EGL_NO_SURFACE
    }

    private fun createContext() {
        display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        check(EGL14.eglInitialize(display, version, 0, version, 1)) { "EGL başlatılamadı" }
        val attributes = intArrayOf(
            EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_RENDERABLE_TYPE, EGLExt.EGL_OPENGL_ES3_BIT_KHR, EGL14.EGL_NONE
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val count = IntArray(1)
        check(EGL14.eglChooseConfig(display, attributes, 0, configs, 0, 1, count, 0) && count[0] > 0) {
            "Uygun EGL ayarı yok"
        }
        config = configs[0]
        context = EGL14.eglCreateContext(
            display, config, EGL14.EGL_NO_CONTEXT,
            intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE), 0
        )
        check(context != EGL14.EGL_NO_CONTEXT) { "EGL bağlamı oluşmadı" }
    }

    private fun createProgram() {
        program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, compile(GLES30.GL_VERTEX_SHADER, VERTEX))
        GLES30.glAttachShader(program, compile(GLES30.GL_FRAGMENT_SHADER, FRAGMENT))
        GLES30.glLinkProgram(program)
        val status = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) report("HATA: program ${GLES30.glGetProgramInfoLog(program)}")
        phaseLocation = GLES30.glGetUniformLocation(program, "uPhase")
        sizeLocation = GLES30.glGetUniformLocation(program, "uSize")
    }

    private fun compile(type: Int, source: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) report("HATA: shader ${GLES30.glGetShaderInfoLog(shader)}")
        return shader
    }

    private companion object {
        const val FPS = 30f
        const val FRAME_NANOS = 33_333_333L
        const val TOLERANCE_NANOS = 3_000_000L
        const val DURATION_SECONDS = 4f
        const val TRAVEL = 6.2831853f
        // Shader'daki tüm hızlar tam sayı olduğundan bu periyotta desen kendini tekrarlar.
        const val PHASE_PERIOD = 6.2831853f

        const val VERTEX = """#version 300 es
void main() {
    vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
    gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);
}
"""

        const val FRAGMENT = """#version 300 es
precision highp float;
uniform float uPhase;
uniform vec2 uSize;
out vec4 color;
void main() {
    float cell = uSize.x / 36.0;
    vec2 id = floor(gl_FragCoord.xy / cell);
    vec2 local = fract(gl_FragCoord.xy / cell) - 0.5;
    vec2 p = (id + 0.5) * cell / uSize.x;
    float aspect = uSize.y / uSize.x;
    float wave = sin(p.x * 5.0 + uPhase) + sin(p.y * 4.0 - uPhase) + sin((p.x + p.y) * 3.5 + 2.0 * uPhase);
    float level = smoothstep(-1.2, 2.6, wave);
    // Saatin durduğu üst bölge sade kalsın.
    level *= 1.0 - 0.75 * smoothstep(0.62, 0.80, p.y / aspect);
    float radius = mix(0.05, 0.40, level);
    float edge = 1.0 / cell;
    float dot = 1.0 - smoothstep(radius - edge, radius + edge, length(local));
    vec3 tint = level > 0.93 ? vec3(0.84, 0.10, 0.13) : vec3(mix(0.16, 0.92, level));
    color = vec4(tint * dot, 1.0);
}
"""
    }
}
