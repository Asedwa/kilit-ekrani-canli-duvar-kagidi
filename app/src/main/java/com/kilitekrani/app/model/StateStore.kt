package com.kilitekrani.app.model

import android.content.Context
import android.content.Intent
import android.util.AtomicFile
import android.util.Log
import org.json.JSONException
import java.io.File
import java.io.IOException

/**
 * Seçimleri ve eklenen dosyaları uygulamanın kendi klasöründe tutar.
 * Arayüz ve duvar kağıdı ayrı süreçlerde çalışır; yalnızca arayüz yazar, servis yayınla haber alır.
 */
class StateStore(private val context: Context) {
    private val stateFile = AtomicFile(File(context.filesDir, "state.json"))
    private val mediaDir = File(context.filesDir, "media").apply { mkdirs() }

    fun load(): AppState = try {
        AppState.fromJson(stateFile.readFully().decodeToString())
    } catch (e: IOException) {
        AppState() // İlk açılış
    } catch (e: JSONException) {
        Log.e("KilitEkrani", "Ayarlar okunamadı", e)
        AppState()
    }

    fun save(state: AppState) {
        val out = stateFile.startWrite()
        try {
            out.write(state.toJson().encodeToByteArray())
            stateFile.finishWrite(out)
        } catch (e: IOException) {
            stateFile.failWrite(out)
            throw e
        }
        context.sendBroadcast(Intent(ACTION_CHANGED).setPackage(context.packageName))
    }

    fun mediaFile(item: Wallpaper) = mediaFile(item.id, item is Video)

    fun mediaFile(id: String, video: Boolean) = File(mediaDir, id + if (video) ".mp4" else ".jpg")

    fun thumbnail(id: String) = File(mediaDir, "$id.thumb.jpg")

    fun deleteFiles(id: String) {
        mediaFile(id, true).delete()
        mediaFile(id, false).delete()
        thumbnail(id).delete()
    }

    companion object {
        const val ACTION_CHANGED = "com.kilitekrani.app.STATE_CHANGED"
    }
}
