package com.kilitekrani.deneme

import android.app.KeyguardManager
import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.PowerManager
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

/** Ne zaman oynatılacağına karar verir; neyin çizileceği alt sınıfların işi. */
abstract class LockAwareWallpaper(private val tag: String) : WallpaperService() {

    abstract inner class LockAwareEngine : Engine() {
        private val keyguard = getSystemService(KeyguardManager::class.java)
        private val power = getSystemService(PowerManager::class.java)
        private var surfaceReady = false
        private var playing = false

        private val unlockReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                log("kilit açıldı")
                stopIfOnHome()
            }
        }

        protected fun log(message: String) = SpikeLog.add(this@LockAwareWallpaper, tag, message)

        /** Animasyonu baştan oynatır, bitince son karede bırakır. */
        protected abstract fun play()

        /** Çizimi hemen keser, ekrandaki kare kalır. */
        protected abstract fun stop()

        /** Yeni yüzeye tek bir sabit kare çizer. */
        protected abstract fun drawStill()

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            registerReceiver(
                unlockReceiver, IntentFilter(Intent.ACTION_USER_PRESENT), Context.RECEIVER_NOT_EXPORTED
            )
            log("motor oluştu, hedef=${target()}")
        }

        override fun onWallpaperFlagsChanged(which: Int) {
            super.onWallpaperFlagsChanged(which)
            log("hedef değişti=${target()}")
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            log("yüzey ${width}x$height")
            surfaceReady = true
            if (shouldPlay()) start("yüzey hazır") else drawStill()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            surfaceReady = false
            halt()
            super.onSurfaceDestroyed(holder)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            log("görünür=$visible kilitli=${keyguard.isKeyguardLocked} ekran=${power.isInteractive}")
            if (!visible) halt() else if (surfaceReady && shouldPlay()) start("görünür oldu")
        }

        override fun onCommand(
            action: String, x: Int, y: Int, z: Int, extras: Bundle?, resultRequested: Boolean
        ): Bundle? {
            when (action) {
                COMMAND_WAKING_UP -> {
                    log("ekran açılıyor")
                    if (surfaceReady && !playing && shouldPlay()) start("ekran açıldı")
                }
                COMMAND_GOING_TO_SLEEP -> {
                    log("ekran kapanıyor")
                    halt()
                }
                COMMAND_KEYGUARD_GOING_AWAY -> {
                    log("kilit ekranı kayboluyor")
                    stopIfOnHome()
                }
            }
            return super.onCommand(action, x, y, z, extras, resultRequested)
        }

        override fun onDestroy() {
            unregisterReceiver(unlockReceiver)
            halt()
            log("motor kapandı")
            super.onDestroy()
        }

        private fun shouldPlay() =
            isVisible && !power.isPowerSaveMode && (isPreview || keyguard.isKeyguardLocked)

        private fun start(reason: String) {
            if (playing) return
            playing = true
            log("OYNAT ($reason)")
            play()
        }

        private fun halt() {
            if (!playing) return
            playing = false
            stop()
        }

        /** Ana ekranı da kaplıyorsak kilit açılınca sabit kalırız (B planı). */
        private fun stopIfOnHome() {
            if (!isPreview && wallpaperFlags and WallpaperManager.FLAG_SYSTEM != 0) halt()
        }

        private fun target(): String {
            if (isPreview) return "önizleme"
            val home = wallpaperFlags and WallpaperManager.FLAG_SYSTEM != 0
            val lock = wallpaperFlags and WallpaperManager.FLAG_LOCK != 0
            return when {
                home && lock -> "ana ekran + kilit"
                lock -> "YALNIZCA KİLİT"
                home -> "yalnızca ana ekran"
                else -> "bilinmiyor"
            }
        }
    }

    private companion object {
        // WallpaperManager'da gizli oldukları için değerleri burada.
        const val COMMAND_WAKING_UP = "android.wallpaper.wakingup"
        const val COMMAND_GOING_TO_SLEEP = "android.wallpaper.goingtosleep"
        const val COMMAND_KEYGUARD_GOING_AWAY = "android.wallpaper.keyguardgoingaway"
    }
}
