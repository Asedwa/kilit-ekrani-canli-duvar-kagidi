package com.kilitekrani.app.play

import android.content.Context
import com.kilitekrani.app.model.AppState
import com.kilitekrani.app.model.Pattern
import com.kilitekrani.app.model.Photo
import com.kilitekrani.app.model.StateStore
import com.kilitekrani.app.model.Video
import com.kilitekrani.app.model.Wallpaper

/** Oynatıcıyı etkileyen her şey; aynıysa yeniden kurmaya gerek yoktur. */
data class PlayerKey(val item: Wallpaper, val accent: Int, val fps: Int, val lengthFactor: Float)

fun AppState.playerKey(item: Wallpaper): PlayerKey {
    // Kullanılmayan ayarları sabitleriz ki değişmeleri boş yere yeniden çizdirmesin.
    if (item is Video) return PlayerKey(item, 0, 0, 0f)
    return PlayerKey(item, if (item is Pattern) accent else 0, quality.fps, quality.lengthFactor / speed.factor)
}

fun createPlayer(context: Context, store: StateStore, key: PlayerKey, onEnded: () -> Unit): FramePlayer {
    val scene = when (val item = key.item) {
        is Video -> return VideoPlayer(context, store.mediaFile(item), item.durationMs, item.loop, onEnded)
        is Photo -> PhotoScene(context, store.mediaFile(item), item.motion)
        is Pattern -> PatternScene(context, item.kind, key.accent)
    }
    // Fotoğrafın belirişi zaten kısa; tasarruf modu yalnızca desenlerin süresini kısaltır.
    val length = if (key.item is Photo) key.lengthFactor.coerceAtLeast(0.6f) else key.lengthFactor
    return GlPlayer(scene, key.fps, scene.durationSeconds * length, onEnded)
}
