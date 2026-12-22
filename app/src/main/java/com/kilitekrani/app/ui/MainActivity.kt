package com.kilitekrani.app.ui

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import com.kilitekrani.app.LockWallpaperService
import com.kilitekrani.app.R

private val Colors = darkColorScheme(
    primary = Color(0xFFF2F2F2),
    onPrimary = Color.Black,
    secondaryContainer = Color(0xFFF2F2F2),
    onSecondaryContainer = Color.Black,
    background = Color.Black,
    onBackground = Color(0xFFF2F2F2),
    surface = Color.Black,
    onSurface = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFFA6A6A6),
    surfaceContainerLow = Color(0xFF161616),
    surfaceContainerHigh = Color(0xFF1C1C1C),
    surfaceContainerHighest = Color(0xFF2A2A2A),
    outline = Color(0xFF5C5C5C),
    outlineVariant = Color(0xFF333333),
    error = Color(0xFFFF6B70),
)

class MainActivity : ComponentActivity() {
    private val model: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(TRANSPARENT), SystemBarStyle.dark(TRANSPARENT))
        window.isNavigationBarContrastEnforced = false
        setContent {
            MaterialTheme(colorScheme = Colors) {
                model.message?.let { text ->
                    LaunchedEffect(text) {
                        Toast.makeText(this@MainActivity, text, Toast.LENGTH_LONG).show()
                        model.message = null
                    }
                }
                val screen = model.screen
                BackHandler(enabled = screen != Screen.Gallery) { model.back() }
                when (screen) {
                    Screen.Gallery -> GalleryScreen(model, ::changeHome)
                    is Screen.Edit -> EditScreen(model, screen.source)
                    is Screen.Preview -> {
                        val item = model.state.find(screen.id)
                        if (item != null) PreviewScreen(model, item, ::openSystemPicker)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        model.refreshActive()
    }

    private fun openSystemPicker() = open(
        Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, ComponentName(this, LockWallpaperService::class.java),
        )
    )

    private fun changeHome() = open(Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), getString(R.string.change_home)))

    private fun open(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            model.message = R.string.error_no_picker
        }
    }
}
