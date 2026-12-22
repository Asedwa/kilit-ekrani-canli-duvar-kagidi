package com.kilitekrani.app.media

import kotlin.math.max

/** Kaynağın 0..1 aralığındaki parçası; sol üst köşe (0, 0). */
data class CropRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
}

/** Ekranı tamamen kaplayan görüntünün kaydırma ve yakınlaştırma durumu. Ölçüler piksel. */
data class CropFrame(
    val viewWidth: Float,
    val viewHeight: Float,
    val sourceWidth: Float,
    val sourceHeight: Float,
    val zoom: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
) {
    private val cover = max(viewWidth / sourceWidth, viewHeight / sourceHeight)

    /** Yakınlaştırma uygulanmadan önceki görüntü boyutu. */
    val contentWidth = sourceWidth * cover
    val contentHeight = sourceHeight * cover

    /** Parmak hareketini uygular; [focusX], [focusY] ekran merkezine göredir ve yerinde kalır. */
    fun transform(panX: Float, panY: Float, zoomBy: Float, focusX: Float, focusY: Float): CropFrame {
        val newZoom = (zoom * zoomBy).coerceIn(1f, MAX_ZOOM)
        val ratio = newZoom / zoom
        val limitX = (contentWidth * newZoom - viewWidth) / 2
        val limitY = (contentHeight * newZoom - viewHeight) / 2
        return copy(
            zoom = newZoom,
            offsetX = ((offsetX - focusX) * ratio + focusX + panX).within(limitX),
            offsetY = ((offsetY - focusY) * ratio + focusY + panY).within(limitY),
        )
    }

    fun rect(): CropRect {
        val width = contentWidth * zoom
        val height = contentHeight * zoom
        val left = ((width - viewWidth) / 2 - offsetX) / width
        val top = ((height - viewHeight) / 2 - offsetY) / height
        return CropRect(
            left.coerceIn(0f, 1f),
            top.coerceIn(0f, 1f),
            (left + viewWidth / width).coerceIn(0f, 1f),
            (top + viewHeight / height).coerceIn(0f, 1f),
        )
    }

    private fun Float.within(limit: Float): Float = max(0f, limit).let { coerceIn(-it, it) }

    companion object {
        const val MAX_ZOOM = 6f
    }
}
