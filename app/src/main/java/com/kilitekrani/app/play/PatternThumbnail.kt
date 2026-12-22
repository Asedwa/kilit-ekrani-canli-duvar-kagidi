package com.kilitekrani.app.play

import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLES30
import com.kilitekrani.app.model.PatternKind
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Deseni ekran dışında çizer; [progress] verilmezse durağan karesini. Ana iş parçacığında çağrılmamalı. */
fun renderPattern(
    context: Context, kind: PatternKind, accent: Int, width: Int, height: Int, progress: Float = 1f,
): Bitmap? {
    val core = GlCore()
    try {
        if (!core.useOffscreen(width, height)) return null
        val scene = PatternScene(context, kind, accent)
        scene.create()
        GLES30.glViewport(0, 0, width, height)
        scene.draw(progress, width, height)
        val pixels = ByteBuffer.allocateDirect(width * height * 4).order(ByteOrder.nativeOrder())
        GLES30.glReadPixels(0, 0, width, height, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, pixels)
        val raw = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        raw.copyPixelsFromBuffer(pixels)
        // GL satırları alttan başlar.
        val flip = android.graphics.Matrix().apply { setScale(1f, -1f) }
        return Bitmap.createBitmap(raw, 0, 0, width, height, flip, false)
    } finally {
        core.destroy()
    }
}
