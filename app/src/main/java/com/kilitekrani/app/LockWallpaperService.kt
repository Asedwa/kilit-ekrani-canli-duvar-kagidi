package com.kilitekrani.app

import android.app.KeyguardManager
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.os.PowerManager
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.kilitekrani.app.model.Pattern
import com.kilitekrani.app.model.StateStore
import com.kilitekrani.app.play.Conditions
import com.kilitekrani.app.play.FramePlayer
import com.kilitekrani.app.play.PlaybackController
import com.kilitekrani.app.play.PlayerKey
import com.kilitekrani.app.play.createPlayer
import com.kilitekrani.app.play.playerKey

class LockWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = LockEngine()

    private inner class LockEngine : Engine() {
        private val store = StateStore(this@LockWallpaperService)
        private val keyguard = getSystemService(KeyguardManager::class.java)
        private val power = getSystemService(PowerManager::class.java)
        private val wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "kilitekrani:ilk-kare")
        private var state = store.load()
        private var key: PlayerKey? = null
        private var player: FramePlayer? = null
        private var registered = false

        private val controller = PlaybackController {
            Conditions(
                visible = isVisible,
                locked = keyguard.isKeyguardLocked,
                powerSave = power.isPowerSaveMode,
                coversHome = wallpaperFlags and WallpaperManager.FLAG_SYSTEM != 0,
                preview = isPreview,
            )
        }

        private val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_USER_PRESENT -> controller.onUnlocked()
                    Intent.ACTION_SCREEN_OFF -> {
                        // İşlemci ilk kareyi hazırlayana kadar uyumasın.
                        if (!isPreview) wakeLock.acquire(PREPARE_TIMEOUT_MS)
                        controller.onScreenOff()
                    }
                    StateStore.ACTION_CHANGED -> reload()
                }
            }
        }

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(StateStore.ACTION_CHANGED)
            }
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            registered = true
            setOffsetNotificationsEnabled(false)
            reload()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            controller.onSurfaceLost()
            player?.attach(holder.surface)
            controller.onSurfaceReady()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            controller.onSurfaceLost()
            super.onSurfaceDestroyed(holder)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            if (visible) controller.onVisible() else controller.onHidden()
        }

        override fun onCommand(
            action: String, x: Int, y: Int, z: Int, extras: Bundle?, resultRequested: Boolean,
        ): Bundle? {
            when (action) {
                COMMAND_WAKING_UP -> controller.onWakingUp()
                COMMAND_GOING_TO_SLEEP -> controller.onHidden()
                COMMAND_KEYGUARD_GOING_AWAY -> controller.onUnlocked()
            }
            return super.onCommand(action, x, y, z, extras, resultRequested)
        }

        /** Sistem saat ve simge renklerini buna göre seçer. */
        override fun onComputeColors(): WallpaperColors? {
            val item = state.selected
            if (item is Pattern) {
                return WallpaperColors(Color.valueOf(Color.BLACK), Color.valueOf(state.accent), null)
            }
            val bitmap = BitmapFactory.decodeFile(store.thumbnail(item.id).path) ?: return null
            return WallpaperColors.fromBitmap(bitmap)
        }

        override fun onDestroy() {
            // Sistem bunu iki kez veya onCreate olmadan çağırabiliyor.
            if (registered) unregisterReceiver(receiver)
            registered = false
            controller.release()
            super.onDestroy()
        }

        private fun reload() {
            state = store.load()
            val next = state.playerKey(state.selected)
            if (next == key) return
            key = next
            val created = createPlayer(this@LockWallpaperService, store, next, controller::onEnded)
            surfaceHolder.surface?.takeIf { it.isValid }?.let(created::attach)
            player = created
            controller.setPlayer(created)
            notifyColorsChanged()
        }
    }

    private companion object {
        const val PREPARE_TIMEOUT_MS = 800L

        // WallpaperManager'da gizli oldukları için değerleri burada.
        const val COMMAND_WAKING_UP = "android.wallpaper.wakingup"
        const val COMMAND_GOING_TO_SLEEP = "android.wallpaper.goingtosleep"
        const val COMMAND_KEYGUARD_GOING_AWAY = "android.wallpaper.keyguardgoingaway"
    }
}
