package com.kilitekrani.app.media

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import android.util.Size
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Crop
import androidx.media3.effect.FrameDropEffect
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class VideoInfo(val width: Int, val height: Int, val durationMs: Long)

/** Boyutlar, telefonda görüldüğü yöne göredir. */
fun readVideoInfo(context: Context, uri: Uri): VideoInfo = MediaMetadataRetriever().use { reader ->
    reader.setDataSource(context, uri)
    fun number(key: Int) = reader.extractMetadata(key)?.toLongOrNull() ?: 0L
    val width = number(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH).toInt()
    val height = number(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT).toInt()
    val duration = number(MediaMetadataRetriever.METADATA_KEY_DURATION)
    require(width > 0 && height > 0 && duration > 0) { "Video bilgisi okunamadı" }
    val sideways = number(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION) % 180 != 0L
    if (sideways) VideoInfo(height, width, duration) else VideoInfo(width, height, duration)
}

/**
 * Sırayla denenen kodlama biçimleri. Dikey kayıtta ekranda döndürme gerekmez; ama bazı kodlayıcılar
 * 2400 piksel yüksekliği kabul etmez, onlarda tam boyutu korumak için yan kaydedilir.
 */
private data class Encoding(val mimeType: String, val upright: Boolean, val scale: Float)

private val ENCODINGS = listOf(
    Encoding(MimeTypes.VIDEO_H265, upright = true, scale = 1f),
    Encoding(MimeTypes.VIDEO_H265, upright = false, scale = 1f),
    Encoding(MimeTypes.VIDEO_H264, upright = true, scale = 1f),
    Encoding(MimeTypes.VIDEO_H264, upright = false, scale = 1f),
    Encoding(MimeTypes.VIDEO_H264, upright = false, scale = 0.75f),
)

/**
 * Seçilen bölümü ekran boyutunda, 30 kare, sessiz videoya çevirir. Ana iş parçacığında çağrılır.
 * Dönen değer sonucun süresidir (ms).
 */
@OptIn(UnstableApi::class)
suspend fun saveVideo(
    context: Context,
    uri: Uri,
    crop: CropRect,
    trim: Trim,
    screen: Size,
    target: File,
    thumbnail: File,
    onProgress: (Int) -> Unit,
): Long {
    for ((index, encoding) in ENCODINGS.withIndex()) {
        try {
            encode(context, uri, crop, trim, screen, encoding, target, onProgress)
            break
        } catch (e: ExportException) {
            if (index == ENCODINGS.lastIndex || !e.isEncoderError()) throw e
            Log.w("KilitEkrani", "$encoding desteklenmiyor, sıradaki deneniyor")
        }
    }
    return withContext(Dispatchers.IO) {
        MediaMetadataRetriever().use { reader ->
            reader.setDataSource(target.path)
            val frame = checkNotNull(reader.getFrameAtTime(0)) { "Küçük resim alınamadı" }
            saveThumbnail(frame, thumbnail)
            checkNotNull(reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)).toLong()
        }
    }
}

@OptIn(UnstableApi::class)
private suspend fun encode(
    context: Context,
    uri: Uri,
    crop: CropRect,
    trim: Trim,
    screen: Size,
    encoding: Encoding,
    target: File,
    onProgress: (Int) -> Unit,
) = coroutineScope {
    // Kodlayıcılar çift sayı ister.
    val width = (screen.width * encoding.scale / 2).toInt() * 2
    val height = (screen.height * encoding.scale / 2).toInt() * 2
    val clipping = MediaItem.ClippingConfiguration.Builder()
        .setStartPositionMs(trim.startMs)
        .setEndPositionMs(trim.endMs)
        .build()
    val effects = Effects(
        emptyList(),
        listOf(
            FrameDropEffect.createDefaultFrameDropEffect(FPS),
            Crop(2 * crop.left - 1, 2 * crop.right - 1, 1 - 2 * crop.bottom, 1 - 2 * crop.top),
            Presentation.createForWidthAndHeight(width, height, Presentation.LAYOUT_SCALE_TO_FIT),
        ),
    )
    val item = EditedMediaItem.Builder(MediaItem.Builder().setUri(uri).setClippingConfiguration(clipping).build())
        .setRemoveAudio(true)
        .setEffects(effects)
        .build()
    val composition = Composition.Builder(EditedMediaItemSequence.Builder(item).build())
        .setHdrMode(Composition.HDR_MODE_TONE_MAP_HDR_TO_SDR_USING_OPEN_GL)
        .build()
    // Saniyede bir tam kare: son kareye hızlı ulaşılır.
    val encoder = VideoEncoderSettings.Builder().setBitrate(BITRATE).setiFrameIntervalSeconds(1f).build()
    // Kitaplık desteklenmeyen boyutu sessizce küçültebilir; buna yalnızca son denemede izin veririz.
    val encoders = DefaultEncoderFactory.Builder(context)
        .setRequestedVideoEncoderSettings(encoder)
        .setEnableFallback(encoding == ENCODINGS.last())
        .build()
    val transformer = Transformer.Builder(context)
        .setVideoMimeType(encoding.mimeType)
        .setPortraitEncodingEnabled(encoding.upright)
        .setEncoderFactory(encoders)
        .build()

    val progress = launch {
        val holder = ProgressHolder()
        while (true) {
            if (transformer.getProgress(holder) == Transformer.PROGRESS_STATE_AVAILABLE) onProgress(holder.progress)
            delay(200)
        }
    }
    try {
        transformer.export(composition, target)
    } finally {
        progress.cancel()
    }
}

@OptIn(UnstableApi::class)
private suspend fun Transformer.export(composition: Composition, target: File) =
    suspendCancellableCoroutine { continuation ->
        addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, result: ExportResult) = continuation.resume(Unit)

            override fun onError(composition: Composition, result: ExportResult, exception: ExportException) =
                continuation.resumeWithException(exception)
        })
        continuation.invokeOnCancellation { cancel() }
        start(composition, target.path)
    }

@OptIn(UnstableApi::class)
private fun ExportException.isEncoderError() = errorCode == ExportException.ERROR_CODE_ENCODER_INIT_FAILED ||
    errorCode == ExportException.ERROR_CODE_ENCODING_FORMAT_UNSUPPORTED ||
    errorCode == ExportException.ERROR_CODE_ENCODING_FAILED

private const val FPS = 30f
private const val BITRATE = 8_000_000
