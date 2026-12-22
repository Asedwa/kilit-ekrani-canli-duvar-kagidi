package com.kilitekrani.app.ui

import android.app.Application
import android.app.WallpaperManager
import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.util.Size
import android.view.WindowManager
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kilitekrani.app.LockWallpaperService
import com.kilitekrani.app.R
import com.kilitekrani.app.media.CropRect
import com.kilitekrani.app.media.THUMBNAIL_WIDTH
import com.kilitekrani.app.media.Trim
import com.kilitekrani.app.media.VideoInfo
import com.kilitekrani.app.media.decodePhoto
import com.kilitekrani.app.media.readVideoInfo
import com.kilitekrani.app.media.savePhoto
import com.kilitekrani.app.media.saveVideo
import com.kilitekrani.app.model.AppState
import com.kilitekrani.app.model.Pattern
import com.kilitekrani.app.model.PatternKind
import com.kilitekrani.app.model.Photo
import com.kilitekrani.app.model.StateStore
import com.kilitekrani.app.model.Video
import com.kilitekrani.app.model.Wallpaper
import com.kilitekrani.app.play.renderPattern
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface Source {
    val uri: Uri

    class PhotoSource(override val uri: Uri, val image: Bitmap) : Source
    class VideoSource(override val uri: Uri, val info: VideoInfo) : Source
}

sealed interface Screen {
    data object Gallery : Screen
    data class Edit(val source: Source) : Screen
    data class Preview(val id: String) : Screen
}

class AppViewModel(private val app: Application) : AndroidViewModel(app) {
    val store = StateStore(app)

    var state by mutableStateOf(store.load())
        private set
    var screen by mutableStateOf<Screen>(Screen.Gallery)
        private set

    /** Kaydetme yüzdesi; kaydedilmiyorsa null. */
    var progress by mutableStateOf<Int?>(null)
        private set

    @get:StringRes
    var message by mutableStateOf<Int?>(null)

    var active by mutableStateOf(false)
        private set

    /** Duvar kağıdımız ana ekranı da kaplıyor mu? */
    var coversHome by mutableStateOf(false)
        private set

    private var saving: Job? = null

    val screenSize: Size = app.getSystemService(WindowManager::class.java).maximumWindowMetrics.bounds
        .let { Size(it.width(), it.height()) }

    fun refreshActive() {
        val manager = WallpaperManager.getInstance(app)
        val ours = ComponentName(app, LockWallpaperService::class.java)
        coversHome = manager.getWallpaperInfo(WallpaperManager.FLAG_SYSTEM)?.component == ours
        val onLock = manager.getWallpaperInfo(WallpaperManager.FLAG_LOCK)?.component == ours
        // Kilit ekranının kendi duvar kağıdı yoksa ana ekranınkini kullanır.
        val shared = manager.getWallpaperId(WallpaperManager.FLAG_LOCK) < 0
        active = onLock || (coversHome && shared)
    }

    fun open(item: Wallpaper) {
        screen = Screen.Preview(item.id)
    }

    fun back() {
        saving?.cancel()
        screen = Screen.Gallery
    }

    fun change(next: AppState) {
        state = next
        store.save(next)
    }

    fun select(item: Wallpaper) = change(state.copy(selectedId = item.id))

    fun delete(item: Wallpaper) {
        screen = Screen.Gallery
        change(state.remove(item.id))
        store.deleteFiles(item.id)
    }

    fun pick(uri: Uri) {
        viewModelScope.launch {
            try {
                val source = withContext(Dispatchers.IO) {
                    val isVideo = app.contentResolver.getType(uri)?.startsWith("video/") == true
                    if (isVideo) Source.VideoSource(uri, readVideoInfo(app, uri))
                    else Source.PhotoSource(uri, decodePhoto(app, uri, EDIT_MAX_SIDE))
                }
                screen = Screen.Edit(source)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dosya açılamadı", e)
                message = R.string.error_open
            }
        }
    }

    fun save(source: Source, crop: CropRect, trim: Trim?) {
        if (saving?.isActive == true) return
        val id = UUID.randomUUID().toString()
        progress = 0
        saving = viewModelScope.launch {
            try {
                val target = store.mediaFile(id, source is Source.VideoSource)
                val item = when (source) {
                    is Source.PhotoSource -> {
                        withContext(Dispatchers.IO) {
                            savePhoto(app, source.uri, crop, screenSize, target, store.thumbnail(id))
                        }
                        Photo(id)
                    }
                    is Source.VideoSource -> {
                        val part = trim ?: Trim.initial(source.info.durationMs)
                        val length = saveVideo(
                            app, source.uri, crop, part, screenSize, target, store.thumbnail(id),
                        ) { progress = it }
                        Video(id, length)
                    }
                }
                change(state.add(item))
                screen = Screen.Preview(id)
            } catch (e: CancellationException) {
                store.deleteFiles(id)
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dosya hazırlanamadı", e)
                store.deleteFiles(id)
                message = R.string.error_save
            } finally {
                progress = null
            }
        }
    }

    // Kaydırdıkça desenler yeniden çizilmesin; renk değişince eskiler atılır.
    private val patternThumbnails = mutableMapOf<PatternKind, Bitmap>()
    private var thumbnailAccent = 0

    // GL bağlamları sırayla kurulur; aynı anda onlarcası açılmaz.
    private val thumbnailDispatcher = Dispatchers.IO.limitedParallelism(1)

    suspend fun thumbnail(item: Wallpaper, accent: Int): Bitmap? {
        if (item !is Pattern) return withContext(Dispatchers.IO) { BitmapFactory.decodeFile(store.thumbnail(item.id).path) }
        if (accent != thumbnailAccent) {
            patternThumbnails.clear()
            thumbnailAccent = accent
        }
        patternThumbnails[item.kind]?.let { return it }
        val image = withContext(thumbnailDispatcher) {
            renderPattern(app, item.kind, accent, THUMBNAIL_WIDTH, THUMBNAIL_WIDTH * screenSize.height / screenSize.width)
        }
        if (image != null && accent == thumbnailAccent) patternThumbnails[item.kind] = image
        return image
    }

    private companion object {
        const val TAG = "KilitEkrani"
        const val EDIT_MAX_SIDE = 2400
    }
}
