package com.kilitekrani.app.play

import android.content.Context
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import android.view.Surface
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.FileDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.RenderersFactory
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.video.MediaCodecVideoRenderer
import androidx.media3.extractor.ExtractorsFactory
import androidx.media3.extractor.mp4.Mp4Extractor
import androidx.media3.extractor.text.SubtitleParser
import com.kilitekrani.app.BuildConfig
import java.io.File

/** Dönüştürülmüş videoyu donanım kod çözücüsüyle oynatır; iş bitince kod çözücüyü bırakır. */
@OptIn(UnstableApi::class)
class VideoPlayer(
    private val context: Context,
    private val file: File,
    private val durationMs: Long,
    private val loop: Boolean,
    private val onEnded: () -> Unit,
) : FramePlayer {
    private var surface: Surface? = null
    private var player: ExoPlayer? = null

    override val restsAnywhere = true

    override fun attach(surface: Surface) {
        this.surface = surface
    }

    override fun detach() {
        close()
        surface = null
    }

    override fun play() = open(startMs = 0, moving = true)

    override fun stop() = close()

    override fun showStart() = open(startMs = 0, moving = false)

    override fun showEnd() = open(startMs = (durationMs - LAST_FRAME_MARGIN_MS).coerceAtLeast(0), moving = false)

    override fun release() = detach()

    private fun open(startMs: Long, moving: Boolean) {
        close()
        val target = surface?.takeIf { it.isValid } ?: return
        val begin = SystemClock.elapsedRealtime()
        // Yalnızca görüntü ve MP4: ses, altyazı ve diğer biçimler hiç yüklenmez.
        val renderers = RenderersFactory { handler, videoListener, _, _, _ ->
            arrayOf<Renderer>(
                MediaCodecVideoRenderer(context, MediaCodecSelector.DEFAULT, 0L, handler, videoListener, 10)
            )
        }
        val extractors = ExtractorsFactory { arrayOf(Mp4Extractor(SubtitleParser.Factory.UNSUPPORTED)) }
        val source = ProgressiveMediaSource.Factory(FileDataSource.Factory(), extractors)
        val buffers = DefaultLoadControl.Builder().setBufferDurationsMs(1_000, 2_000, 100, 100).build()
        val next = ExoPlayer.Builder(context, renderers, source).setLoadControl(buffers).build()
        player = next
        next.setVideoSurface(target)
        next.repeatMode = if (loop && moving) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        next.addListener(object : Player.Listener {
            override fun onRenderedFirstFrame() {
                if (player !== next) return
                if (BuildConfig.DEBUG) Log.d(TAG, "video ilk kare ${SystemClock.elapsedRealtime() - begin} ms")
                if (!moving) close()
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (player !== next || state != Player.STATE_ENDED) return
                close()
                if (moving) onEnded()
            }

            override fun onPlayerError(error: PlaybackException) {
                if (player !== next) return
                Log.e(TAG, "Video oynatılamadı: ${error.errorCodeName}", error)
                close()
                if (moving) onEnded()
            }
        })
        next.setMediaItem(MediaItem.fromUri(Uri.fromFile(file)), startMs)
        next.playWhenReady = moving
        next.prepare()
    }

    private fun close() {
        val current = player ?: return
        player = null
        if (BuildConfig.DEBUG) current.videoDecoderCounters?.let {
            Log.d(TAG, "video ${it.renderedOutputBufferCount} kare, ${it.droppedBufferCount} atlandı")
        }
        current.release()
    }

    private companion object {
        const val TAG = "KilitEkrani"
        const val LAST_FRAME_MARGIN_MS = 45L
    }
}
