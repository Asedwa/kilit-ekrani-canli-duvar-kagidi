package com.kilitekrani.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.opengl.GLES30
import android.util.Log
import android.util.Size
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kilitekrani.app.media.CropFrame
import com.kilitekrani.app.media.THUMBNAIL_WIDTH
import com.kilitekrani.app.media.Trim
import com.kilitekrani.app.media.readVideoInfo
import com.kilitekrani.app.media.saveVideo
import com.kilitekrani.app.model.AppState
import com.kilitekrani.app.model.PatternKind
import com.kilitekrani.app.play.GlCore
import com.kilitekrani.app.play.PatternScene
import com.kilitekrani.app.play.renderPattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.abs

/** Gerçek kodlayıcı ve GPU ile çalışır; sonuçlar "KilitOlcum" etiketiyle günlüğe yazılır. */
@RunWith(AndroidJUnit4::class)
class DeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app: Context = instrumentation.targetContext

    @Test
    fun videoEkranBoyutundaVeDikKaydedilir() {
        val source = File(app.cacheDir, "film.mp4")
        instrumentation.context.assets.open("film.mp4").use { input -> source.outputStream().use(input::copyTo) }
        val target = File(app.cacheDir, "sonuc.mp4")
        val thumbnail = File(app.cacheDir, "sonuc.jpg")
        val uri = Uri.fromFile(source)
        val info = readVideoInfo(app, uri)
        val crop = CropFrame(SCREEN.width.toFloat(), SCREEN.height.toFloat(), info.width.toFloat(), info.height.toFloat())

        val begin = System.nanoTime()
        val length = runBlocking(Dispatchers.Main) {
            saveVideo(app, uri, crop.rect(), Trim(500, 3_500), SCREEN, target, thumbnail) {}
        }
        val seconds = (System.nanoTime() - begin) / 1e9

        val extractor = MediaExtractor().apply { setDataSource(target.path) }
        assertEquals("ses silinmeli", 1, extractor.trackCount)
        val format = extractor.getTrackFormat(0)
        extractor.release()
        val rotation = format.getInteger(MediaFormat.KEY_ROTATION, 0)
        Log.i(TAG, "video: 3 sn, %.1f sn'de çevrildi, %d KB, dönüş %d, %s".format(seconds, target.length() / 1024, rotation, format))
        val saved = readVideoInfo(app, Uri.fromFile(target))
        assertEquals(SCREEN, Size(saved.width, saved.height))
        assertEquals(3_000f, length.toFloat(), 100f)
        assertEquals(THUMBNAIL_WIDTH, BitmapFactory.decodeFile(thumbnail.path).width)
    }

    @Test
    fun desenlerHizliCizilir() {
        val times = PatternKind.entries.associateWith(::millisecondsPerFrame)
        times.forEach { (kind, ms) -> Log.i(TAG, "$kind: kare başına %.2f ms".format(ms)) }
        val slow = times.filterValues { it > MAX_FRAME_MS }
        assertTrue("yavaş desenler: $slow", slow.isEmpty())
    }

    /** Son kareden ilk kareye geçişte sıçrama olmamalı. Kareler ayrıca desenler-N.png olarak kaydedilir. */
    @Test
    fun desenlerSicramadanDonguyeGirer() {
        val jumps = PatternKind.entries.associateWith { changedShare(render(it, 0f), render(it, 0.9999f)) }
            .filterValues { it > 0.002f }
        saveSheet("desenler-1.png", 0f)
        saveSheet("desenler-2.png", 0.37f)
        assertTrue("sıçrayan desenler: $jumps", jumps.isEmpty())
    }

    private fun render(kind: PatternKind, progress: Float) =
        checkNotNull(renderPattern(app, kind, AppState.ACCENTS.first(), SCREEN.width, SCREEN.height, progress))

    /** Belirgin biçimde değişen piksellerin oranı. */
    private fun changedShare(a: Bitmap, b: Bitmap): Float {
        val first = a.pixels()
        val second = b.pixels()
        return first.indices.count { abs(Color.green(first[it]) - Color.green(second[it])) > 40 } / first.size.toFloat()
    }

    private fun Bitmap.pixels() = IntArray(width * height).also { getPixels(it, 0, width, 0, 0, width, height) }

    private fun saveSheet(name: String, progress: Float) {
        val columns = 8
        val rows = (PatternKind.entries.size + columns - 1) / columns
        val sheet = Bitmap.createBitmap(columns * 240, rows * 530, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet).apply { drawColor(Color.DKGRAY) }
        PatternKind.entries.forEachIndexed { index, kind ->
            val image = Bitmap.createScaledBitmap(render(kind, progress), 234, 520, true)
            canvas.drawBitmap(image, index % columns * 240f, index / columns * 530f, null)
        }
        File(app.cacheDir, name).outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun millisecondsPerFrame(kind: PatternKind): Double {
        val core = GlCore()
        assertTrue(core.useOffscreen(SCREEN.width, SCREEN.height))
        val scene = PatternScene(app, kind, Color.RED)
        scene.create()
        GLES30.glViewport(0, 0, SCREEN.width, SCREEN.height)
        repeat(10) { scene.draw(0f, SCREEN.width, SCREEN.height) }
        GLES30.glFinish()
        val begin = System.nanoTime()
        repeat(FRAMES) {
            scene.draw(it / FRAMES.toFloat(), SCREEN.width, SCREEN.height)
            GLES30.glFinish()
        }
        return ((System.nanoTime() - begin) / 1e6 / FRAMES).also { core.destroy() }
    }

    private companion object {
        const val TAG = "KilitOlcum"
        const val FRAMES = 60
        const val MAX_FRAME_MS = 8.0
        val SCREEN = Size(1080, 2400)
    }
}
