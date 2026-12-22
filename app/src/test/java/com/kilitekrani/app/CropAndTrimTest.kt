package com.kilitekrani.app

import com.kilitekrani.app.media.CropFrame
import com.kilitekrani.app.media.Trim
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CropAndTrimTest {
    private val landscape = CropFrame(1080f, 2400f, 4000f, 3000f)

    @Test fun `yatay fotoğraf ekranı kaplar ve ortalanır`() {
        val rect = landscape.rect()
        assertEquals(0f, rect.top, 1e-4f)
        assertEquals(1f, rect.bottom, 1e-4f)
        assertEquals(0.5f, (rect.left + rect.right) / 2, 1e-4f)
        assertEquals("ekran oranı korunur", 1080f / 2400f, rect.width * 4000f / (rect.height * 3000f), 1e-3f)
    }

    @Test fun `kenardan dışarı kaydırılamaz`() {
        assertEquals(0f, landscape.transform(1e6f, 1e6f, 1f, 0f, 0f).rect().left, 1e-4f)
        assertEquals(1f, landscape.transform(-1e6f, 0f, 1f, 0f, 0f).rect().right, 1e-4f)
    }

    @Test fun `yakınlaştırma sınırlı ve oranı bozmaz`() {
        val zoomed = landscape.transform(0f, 0f, 100f, 200f, -300f)
        assertEquals(CropFrame.MAX_ZOOM, zoomed.zoom, 0f)
        val rect = zoomed.rect()
        assertEquals(1080f / 2400f, rect.width * 4000f / (rect.height * 3000f), 1e-3f)
        assertEquals(1f, zoomed.transform(0f, 0f, 0.001f, 0f, 0f).zoom, 0f)
    }

    @Test fun `uzun videoda ilk on saniye seçilir`() {
        assertEquals(Trim(0, 10_000), Trim.initial(60_000))
        assertEquals(Trim(0, 4_000), Trim.initial(4_000))
    }

    @Test fun `bitiş ilerleyince pencere birlikte kayar`() {
        assertEquals(Trim(20_000, 30_000), Trim(0, 10_000).moveTo(0, 30_000, 60_000))
    }

    @Test fun `başlangıç geri gidince pencere birlikte kayar`() {
        assertEquals(Trim(5_000, 15_000), Trim(20_000, 30_000).moveTo(5_000, 30_000, 60_000))
    }

    @Test fun `en kısa süre ve video sınırı aşılmaz`() {
        val end = Trim(50_000, 60_000).moveTo(60_000, 60_000, 60_000)
        assertEquals(Trim(59_000, 60_000), end)
        val short = Trim(0, 600).moveTo(300, 600, 600)
        assertTrue(short.startMs >= 0 && short.endMs <= 600)
    }
}
