package com.kilitekrani.deneme

import android.app.Activity
import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var logView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        logView = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            textSize = 11f
            setTextIsSelectable(true)
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addButton("1. Deseni dene") { openPicker(PatternWallpaper::class.java) }
            addButton("2. Videoyu dene") { openPicker(VideoWallpaper::class.java) }
            addButton("3. Ana ekranı sabit görsel yap") { makeHomeStatic() }
            addButton("Günlüğü paylaş") { shareLog() }
            addButton("Günlüğü temizle") { SpikeLog.clear(this@MainActivity); showLog() }
            addView(ScrollView(context).apply { addView(logView) }, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        }
        setContentView(content)
    }

    override fun onResume() {
        super.onResume()
        showLog()
    }

    private fun LinearLayout.addButton(label: String, action: () -> Unit) {
        addView(Button(context).apply { text = label; setOnClickListener { action() } }, MATCH_PARENT, WRAP_CONTENT)
    }

    private fun showLog() {
        logView.text = SpikeLog.read(this)
    }

    private fun openPicker(service: Class<*>) {
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
            .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, ComponentName(this, service))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            SpikeLog.add(this, "uygulama", "HATA: sistem duvar kağıdı ekranı bulunamadı")
            showLog()
        }
    }

    /** Canlı duvar kağıdı iki ekrandayken yalnızca ana ekranı değiştirir; canlı olan kilitte kalmalı. */
    private fun makeHomeStatic() {
        val bounds = windowManager.maximumWindowMetrics.bounds
        val bitmap = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.rgb(24, 48, 96))
        thread {
            val manager = WallpaperManager.getInstance(this)
            manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
            val home = manager.getWallpaperInfo(WallpaperManager.FLAG_SYSTEM)?.serviceName ?: "sabit"
            val lock = manager.getWallpaperInfo(WallpaperManager.FLAG_LOCK)?.serviceName ?: "sabit"
            SpikeLog.add(this, "uygulama", "ana ekran=$home, kilit=$lock")
            runOnUiThread { showLog() }
        }
    }

    private fun shareLog() {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, SpikeLog.read(this))
        startActivity(Intent.createChooser(send, "Günlüğü paylaş"))
    }
}
