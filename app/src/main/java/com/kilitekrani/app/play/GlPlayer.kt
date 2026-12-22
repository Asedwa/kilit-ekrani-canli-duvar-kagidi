package com.kilitekrani.app.play

import android.opengl.GLES30
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.Log
import android.view.Choreographer
import android.view.Surface
import com.kilitekrani.app.BuildConfig
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Sahneyi kendi iş parçacığında çizer. Animasyon bitince yüzeyi bırakır; tamponlar serbest kalır. */
class GlPlayer(
    private val scene: Scene,
    private val fps: Int,
    private val durationSeconds: Float,
    private val onEnded: () -> Unit,
) : FramePlayer, Choreographer.FrameCallback {
    private val thread = HandlerThread("cizim").apply { start() }
    private val handler = Handler(thread.looper)
    private val main = Handler(Looper.getMainLooper())
    private val core = GlCore()
    private val frameNanos = 1_000_000_000L / fps

    private var surface: Surface? = null
    private var created = false
    private var running = false
    private var startNanos = 0L
    private var lastFrameNanos = 0L
    private var frames = 0
    private var totalMs = 0.0

    /** Yalnızca ana iş parçacığında; eski bir oynatmanın bitiş haberini ayıklar. */
    private var playId = 0

    override val restsAnywhere = scene.restsAnywhere

    override fun attach(surface: Surface) {
        handler.post { this.surface = surface }
    }

    override fun detach() {
        playId++
        val done = CountDownLatch(1)
        handler.post {
            pause()
            surface = null
            done.countDown()
        }
        done.await(1, TimeUnit.SECONDS)
    }

    override fun play() {
        val id = ++playId
        handler.post {
            pause()
            if (durationSeconds <= 0f) {
                drawOnce(1f)
                finished(id)
                return@post
            }
            if (!prepare()) return@post
            surface?.setFrameRate(fps.toFloat(), Surface.FRAME_RATE_COMPATIBILITY_DEFAULT)
            running = true
            currentId = id
            startNanos = 0L
            lastFrameNanos = 0L
            frames = 0
            totalMs = 0.0
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    private var currentId = 0

    override fun stop() {
        playId++
        handler.post { pause() }
    }

    override fun showStart() {
        playId++
        handler.post { drawOnce(if (durationSeconds <= 0f) 1f else 0f) }
    }

    override fun showEnd() {
        playId++
        handler.post { drawOnce(1f) }
    }

    override fun release() {
        playId++
        val done = CountDownLatch(1)
        handler.post {
            pause()
            core.destroy()
            done.countDown()
        }
        thread.quitSafely()
        done.await(1, TimeUnit.SECONDS)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        if (startNanos == 0L) startNanos = frameTimeNanos
        val t = ((frameTimeNanos - startNanos) / 1e9f / durationSeconds).coerceAtMost(1f)
        // Panel 60 ile 120 Hz arasında gezebilir; istenen hızda kalmak için geçen süreye bakarız.
        if (t >= 1f || frameTimeNanos - lastFrameNanos >= frameNanos - TOLERANCE_NANOS) {
            lastFrameNanos = frameTimeNanos
            draw(easeOut(t))
        }
        if (t < 1f) {
            Choreographer.getInstance().postFrameCallback(this)
        } else {
            pause()
            finished(currentId)
        }
    }

    private fun finished(id: Int) {
        main.post { if (id == playId) onEnded() }
    }

    private fun drawOnce(progress: Float) {
        pause()
        if (!prepare()) return
        draw(progress)
        // Hareketsiz görselin bir daha çizilmesi gerekmez; dokuyu da bırakırız.
        if (durationSeconds <= 0f) {
            core.destroy()
            created = false
        } else {
            core.dropSurface()
        }
    }

    private fun prepare(): Boolean {
        val target = surface ?: return false
        if (!core.hasSurface && !core.useWindow(target)) return false
        if (created) return true
        return try {
            scene.create()
            created = true
            true
        } catch (e: IllegalStateException) {
            Log.e(TAG, "Sahne hazırlanamadı", e)
            core.destroy()
            false
        }
    }

    private fun draw(progress: Float) {
        val begin = System.nanoTime()
        GLES30.glViewport(0, 0, core.width, core.height)
        scene.draw(progress, core.width, core.height)
        if (BuildConfig.DEBUG) {
            GLES30.glFinish() // Yalnızca ölçüm için: GPU süresini de içersin.
            frames++
            totalMs += (System.nanoTime() - begin) / 1e6
        }
        core.swap()
    }

    private fun pause() {
        if (running) {
            running = false
            Choreographer.getInstance().removeFrameCallback(this)
            surface?.takeIf { it.isValid }?.setFrameRate(0f, Surface.FRAME_RATE_COMPATIBILITY_DEFAULT)
            if (BuildConfig.DEBUG && frames > 0) Log.d(TAG, "%d kare, ortalama %.2f ms".format(frames, totalMs / frames))
        }
        core.dropSurface()
    }

    private fun easeOut(t: Float) = 1f - (1f - t) * (1f - t) * (1f - t)

    private companion object {
        const val TAG = "KilitEkrani"
        const val TOLERANCE_NANOS = 3_000_000L
    }
}
