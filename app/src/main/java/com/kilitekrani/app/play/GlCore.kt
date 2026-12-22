package com.kilitekrani.app.play

import android.content.Context
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES30
import android.view.Surface

/** EGL bağlamı. Yüzeyden ayrılınca bağlam ve dokular korunur, ekrandaki kare kalır. */
class GlCore {
    private var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var context: EGLContext = EGL14.EGL_NO_CONTEXT
    private var config: EGLConfig? = null
    private var surface: EGLSurface = EGL14.EGL_NO_SURFACE

    val hasSurface get() = surface != EGL14.EGL_NO_SURFACE
    val width get() = query(EGL14.EGL_WIDTH)
    val height get() = query(EGL14.EGL_HEIGHT)

    fun useWindow(target: Surface): Boolean {
        if (!target.isValid) return false
        createContext()
        return use(EGL14.eglCreateWindowSurface(display, config, target, intArrayOf(EGL14.EGL_NONE), 0))
    }

    fun useOffscreen(width: Int, height: Int): Boolean {
        createContext()
        val attributes = intArrayOf(EGL14.EGL_WIDTH, width, EGL14.EGL_HEIGHT, height, EGL14.EGL_NONE)
        return use(EGL14.eglCreatePbufferSurface(display, config, attributes, 0))
    }

    fun swap() = EGL14.eglSwapBuffers(display, surface)

    fun dropSurface() {
        if (!hasSurface) return
        EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        EGL14.eglDestroySurface(display, surface)
        surface = EGL14.EGL_NO_SURFACE
    }

    /** Bağlamla birlikte ona ait tüm doku ve programlar da silinir. */
    fun destroy() {
        dropSurface()
        if (context == EGL14.EGL_NO_CONTEXT) return
        EGL14.eglDestroyContext(display, context)
        EGL14.eglReleaseThread()
        context = EGL14.EGL_NO_CONTEXT
    }

    private fun use(next: EGLSurface?): Boolean {
        if (next == null || next == EGL14.EGL_NO_SURFACE) return false
        surface = next
        if (EGL14.eglMakeCurrent(display, surface, surface, context)) return true
        dropSurface()
        return false
    }

    private fun createContext() {
        if (context != EGL14.EGL_NO_CONTEXT) return
        display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        check(EGL14.eglInitialize(display, version, 0, version, 1)) { "EGL başlatılamadı" }
        val attributes = intArrayOf(
            EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_RENDERABLE_TYPE, EGLExt.EGL_OPENGL_ES3_BIT_KHR,
            EGL14.EGL_SURFACE_TYPE, EGL14.EGL_WINDOW_BIT or EGL14.EGL_PBUFFER_BIT,
            EGL14.EGL_NONE,
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val count = IntArray(1)
        check(EGL14.eglChooseConfig(display, attributes, 0, configs, 0, 1, count, 0) && count[0] > 0) {
            "Uygun EGL ayarı yok"
        }
        config = configs[0]
        val version3 = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE)
        context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, version3, 0)
        check(context != EGL14.EGL_NO_CONTEXT) { "EGL bağlamı oluşmadı" }
    }

    private fun query(what: Int) = IntArray(1).also { EGL14.eglQuerySurface(display, surface, what, it, 0) }[0]
}

/** assets/shaders içindeki parça shader'ını tam ekran üçgenle birleştirir; [header] varsa başına eklenir. */
class GlProgram(context: Context, fragment: String, header: String? = null) {
    private val id = GLES30.glCreateProgram()

    init {
        fun read(name: String) = context.assets.open("shaders/$name").bufferedReader().use { it.readText() }
        val shaders = listOf(
            compile(GLES30.GL_VERTEX_SHADER, "quad.vert", read("quad.vert")),
            compile(GLES30.GL_FRAGMENT_SHADER, fragment, header?.let(::read).orEmpty() + read(fragment)),
        )
        shaders.forEach { GLES30.glAttachShader(id, it) }
        GLES30.glLinkProgram(id)
        val status = IntArray(1)
        GLES30.glGetProgramiv(id, GLES30.GL_LINK_STATUS, status, 0)
        check(status[0] != 0) { "$fragment bağlanamadı: ${GLES30.glGetProgramInfoLog(id)}" }
        shaders.forEach(GLES30::glDeleteShader)
    }

    fun use() = GLES30.glUseProgram(id)

    fun uniform(name: String) = GLES30.glGetUniformLocation(id, name)

    private fun compile(type: Int, name: String, source: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        check(status[0] != 0) { "$name derlenemedi: ${GLES30.glGetShaderInfoLog(shader)}" }
        return shader
    }
}
