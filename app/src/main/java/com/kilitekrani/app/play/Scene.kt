package com.kilitekrani.app.play

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.opengl.GLES30
import android.opengl.GLUtils
import com.kilitekrani.app.model.PatternKind
import com.kilitekrani.app.model.PhotoMotion
import java.io.File

/** 0..1 arasındaki ilerlemeyi kareye çeviren çizim. Tüm işlevler GL iş parçacığında çağrılır. */
interface Scene {
    /** Normal hızda saniye; 0 ise görsel hareketsizdir. */
    val durationSeconds: Float
    val restsAnywhere: Boolean

    fun create()
    fun draw(progress: Float, width: Int, height: Int)
}

class PatternScene(
    private val context: Context,
    private val kind: PatternKind,
    private val accent: Int,
) : Scene {
    override val durationSeconds = 4f
    override val restsAnywhere = true
    private lateinit var program: GlProgram
    private var phase = 0
    private var size = 0

    override fun create() {
        program = GlProgram(context, "${kind.shader}.frag", header = "pattern.glsl")
        phase = program.uniform("uPhase")
        size = program.uniform("uSize")
        program.use()
        GLES30.glUniform3f(
            program.uniform("uAccent"),
            Color.red(accent) / 255f, Color.green(accent) / 255f, Color.blue(accent) / 255f,
        )
    }

    override fun draw(progress: Float, width: Int, height: Int) {
        program.use()
        GLES30.glUniform1f(phase, (progress % 1f) * TAU)
        GLES30.glUniform2f(size, width.toFloat(), height.toFloat())
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
    }

    private companion object {
        const val TAU = 6.2831853f
    }
}

class PhotoScene(
    private val context: Context,
    private val file: File,
    private val motion: PhotoMotion,
) : Scene {
    override val durationSeconds = if (motion == PhotoMotion.STILL) 0f else 1.6f
    override val restsAnywhere = false
    private lateinit var program: GlProgram
    private var progressLocation = 0
    private var size = 0

    override fun create() {
        program = GlProgram(context, "photo.frag")
        progressLocation = program.uniform("uProgress")
        size = program.uniform("uSize")
        program.use()
        GLES30.glUniform1i(program.uniform("uMotion"), if (motion == PhotoMotion.DOTS) 1 else 0)
        GLES30.glUniform1i(program.uniform("uPhoto"), 0)

        val bitmap = checkNotNull(BitmapFactory.decodeFile(file.path)) { "Fotoğraf okunamadı" }
        val texture = IntArray(1)
        GLES30.glGenTextures(1, texture, 0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture[0])
        for (filter in listOf(GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_TEXTURE_MAG_FILTER)) {
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, filter, GLES30.GL_LINEAR)
        }
        for (wrap in listOf(GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_TEXTURE_WRAP_T)) {
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, wrap, GLES30.GL_CLAMP_TO_EDGE)
        }
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bitmap, 0)
        bitmap.recycle()
    }

    override fun draw(progress: Float, width: Int, height: Int) {
        program.use()
        GLES30.glUniform1f(progressLocation, progress)
        GLES30.glUniform2f(size, width.toFloat(), height.toFloat())
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
    }
}
