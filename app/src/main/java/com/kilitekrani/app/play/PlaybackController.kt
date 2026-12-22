package com.kilitekrani.app.play

data class Conditions(
    val visible: Boolean,
    val locked: Boolean,
    val powerSave: Boolean,
    val coversHome: Boolean,
    val preview: Boolean,
)

/** Hangi anda neyin çizileceğine karar verir. Yalnızca ana iş parçacığından çağrılır. */
class PlaybackController(private val conditions: () -> Conditions) {
    private enum class Shown { NOTHING, START, PARTIAL, END }

    private var player: FramePlayer? = null
    private var surfaceReady = false
    private var playing = false
    private var shown = Shown.NOTHING

    fun setPlayer(next: FramePlayer) {
        player?.release()
        player = next
        reset()
        settle()
    }

    fun onSurfaceReady() {
        surfaceReady = true
        reset()
        settle()
    }

    fun onSurfaceLost() {
        surfaceReady = false
        reset()
        player?.detach()
    }

    fun onVisible() = settle()

    /** Görünürlük bilgisi henüz gelmemiş olabilir; o zaman ekrandaki kareye dokunmayız. */
    fun onWakingUp() {
        if (shouldPlay()) settle()
    }

    fun onHidden() = halt()

    /** Ekran karanlıkken ilk kareyi hazırlarız; böylece açılışta eski kare görünmez. */
    fun onScreenOff() {
        halt()
        if (!surfaceReady) return
        if (conditions().powerSave) showEnd() else showStart()
    }

    /** Ana ekranı da kaplıyorsak kilit açılınca hareket durur. Yarım kalamayan animasyon sonuna kadar oynar. */
    fun onUnlocked() {
        val now = conditions()
        if (now.coversHome && !now.preview && player?.restsAnywhere == true) halt()
    }

    fun onEnded() {
        playing = false
        shown = Shown.END
    }

    fun release() {
        player?.release()
        player = null
        reset()
    }

    private fun shouldPlay() = conditions().run { visible && !powerSave && (preview || locked) }

    private fun settle() {
        val current = player ?: return
        if (!surfaceReady || playing) return
        val partialIsFine = shown == Shown.PARTIAL && current.restsAnywhere
        when {
            shouldPlay() -> {
                playing = true
                shown = Shown.PARTIAL
                current.play()
            }
            shown != Shown.END && !partialIsFine -> showEnd()
        }
    }

    private fun showStart() {
        if (shown == Shown.START) return
        shown = Shown.START
        player?.showStart()
    }

    private fun showEnd() {
        if (shown == Shown.END) return
        shown = Shown.END
        player?.showEnd()
    }

    private fun halt() {
        if (!playing) return
        playing = false
        player?.stop()
    }

    private fun reset() {
        playing = false
        shown = Shown.NOTHING
    }
}
