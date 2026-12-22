package com.kilitekrani.deneme

import android.net.Uri
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer

class VideoWallpaper : LockAwareWallpaper("video") {
    override fun onCreateEngine(): Engine = VideoEngine()

    @OptIn(UnstableApi::class)
    private inner class VideoEngine : LockAwareEngine() {
        private var player: ExoPlayer? = null

        override fun play() = open(startMs = 0L, moving = true)

        override fun drawStill() = open(startMs = LAST_FRAME_MS, moving = false)

        override fun stop() = close("durduruldu")

        override fun onSurfaceDestroyed(holder: android.view.SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            close("yüzey kapandı")
        }

        private fun open(startMs: Long, moving: Boolean) {
            close("yeniden açılıyor")
            val begin = SystemClock.elapsedRealtime()
            val next = ExoPlayer.Builder(this@VideoWallpaper).build()
            player = next
            next.volume = 0f
            next.setVideoSurface(surfaceHolder.surface)
            next.addListener(object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    log("ilk kare ${SystemClock.elapsedRealtime() - begin} ms sonra")
                    if (!moving) close("sabit kare çizildi")
                }

                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_ENDED) close("bitti")
                }

                override fun onPlayerError(error: PlaybackException) {
                    log("HATA: ${error.errorCodeName}")
                    close("hata")
                }
            })
            next.setMediaItem(MediaItem.fromUri(Uri.parse("android.resource://$packageName/${R.raw.deneme}")))
            next.seekTo(startMs)
            next.playWhenReady = moving
            next.prepare()
        }

        /** Kod çözücüyü bırakır; ekrandaki son kare yüzeyde kalır. */
        private fun close(reason: String) {
            val current = player ?: return
            player = null
            val dropped = current.videoDecoderCounters?.droppedBufferCount ?: 0
            val shown = current.videoDecoderCounters?.renderedOutputBufferCount ?: 0
            current.release()
            log("$reason: $shown kare gösterildi, $dropped kare atlandı")
        }
    }

    private companion object {
        const val LAST_FRAME_MS = 4_960L
    }
}
