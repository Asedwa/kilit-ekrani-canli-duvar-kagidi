package com.kilitekrani.app.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.util.Size
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

const val THUMBNAIL_WIDTH = 360

/** Uzun kenarı en çok [maxSide] olacak şekilde, sRGB ve doğru yönde açar. */
fun decodePhoto(context: Context, uri: Uri, maxSide: Int): Bitmap =
    decode(context, uri) { size -> min(1f, maxSide.toFloat() / max(size.width, size.height)) }

/** Seçilen bölümü tam ekran boyutunda kaydeder; çizerken yeniden ölçekleme gerekmez. */
fun savePhoto(context: Context, uri: Uri, crop: CropRect, screen: Size, target: File, thumbnail: File) {
    val source = decode(context, uri) { size -> min(1f, screen.width / (crop.width * size.width)) }
    val from = Rect(
        (crop.left * source.width).roundToInt(), (crop.top * source.height).roundToInt(),
        (crop.right * source.width).roundToInt(), (crop.bottom * source.height).roundToInt(),
    )
    val result = Bitmap.createBitmap(screen.width, screen.height, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    Canvas(result).drawBitmap(source, from, RectF(0f, 0f, screen.width.toFloat(), screen.height.toFloat()), paint)
    source.recycle()
    saveJpeg(result, target, 95)
    saveThumbnail(result, thumbnail)
    result.recycle()
}

fun saveThumbnail(image: Bitmap, target: File) {
    val height = (THUMBNAIL_WIDTH.toFloat() * image.height / image.width).roundToInt()
    saveJpeg(Bitmap.createScaledBitmap(image, THUMBNAIL_WIDTH, height, true), target, 88)
}

private fun saveJpeg(image: Bitmap, target: File, quality: Int) {
    target.outputStream().use { check(image.compress(Bitmap.CompressFormat.JPEG, quality, it)) { "JPEG yazılamadı" } }
}

private fun decode(context: Context, uri: Uri, scaleFor: (Size) -> Float): Bitmap =
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
        val scale = scaleFor(info.size)
        decoder.setTargetSize(
            (info.size.width * scale).roundToInt().coerceAtLeast(1),
            (info.size.height * scale).roundToInt().coerceAtLeast(1),
        )
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
    }
