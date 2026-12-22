package com.kilitekrani.app

import com.kilitekrani.app.model.AppState
import com.kilitekrani.app.model.Photo
import com.kilitekrani.app.model.PhotoMotion
import com.kilitekrani.app.model.Quality
import com.kilitekrani.app.model.Speed
import com.kilitekrani.app.model.Video
import org.junit.Assert.assertEquals
import org.junit.Test

class AppStateTest {
    private val photo = Photo("a", PhotoMotion.DOTS)
    private val video = Video("b", 9_500, loop = true)

    @Test fun `kaydedilip aynen okunur`() {
        val state = AppState("b", listOf(photo, video), 0xFF3D7BFF.toInt(), Speed.FAST, Quality.HIGH)
        assertEquals(state, AppState.fromJson(state.toJson()))
    }

    @Test fun `eksik veya bilinmeyen alanlarda varsayılana döner`() {
        assertEquals(AppState(), AppState.fromJson("""{"speed":"YOK","media":[{"type":"yeni"}]}"""))
    }

    @Test fun `seçili öğe silinince desene döner`() {
        val state = AppState().add(photo).copy(selectedId = "a").remove("a")
        assertEquals(AppState.PATTERNS.first(), state.selected)
        assertEquals(emptyList<Any>(), state.media)
    }
}
