package com.kilitekrani.app

import android.view.Surface
import com.kilitekrani.app.play.Conditions
import com.kilitekrani.app.play.FramePlayer
import com.kilitekrani.app.play.PlaybackController
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackControllerTest {
    private class FakePlayer(override val restsAnywhere: Boolean = true) : FramePlayer {
        val calls = mutableListOf<String>()
        override fun attach(surface: Surface) = Unit
        override fun detach() { calls += "detach" }
        override fun play() { calls += "play" }
        override fun stop() { calls += "stop" }
        override fun showStart() { calls += "start" }
        override fun showEnd() { calls += "end" }
        override fun release() { calls += "release" }
        fun take() = calls.toList().also { calls.clear() }
    }

    private var now = Conditions(visible = false, locked = false, powerSave = false, coversHome = false, preview = false)
    private val controller = PlaybackController { now }

    private fun ready(player: FakePlayer = FakePlayer()): FakePlayer {
        controller.setPlayer(player)
        controller.onSurfaceReady()
        player.take()
        return player
    }

    @Test fun `yeni yüzeye kilit yokken sabit kare çizer`() {
        val player = FakePlayer()
        controller.setPlayer(player)
        assertEquals(emptyList<String>(), player.take())
        controller.onSurfaceReady()
        assertEquals(listOf("end"), player.take())
    }

    @Test fun `ekran kapanınca ilk kareyi hazırlar, açılınca bir kez oynatır`() {
        val player = ready()
        controller.onScreenOff()
        assertEquals(listOf("start"), player.take())
        now = now.copy(locked = true)
        controller.onWakingUp()
        assertEquals("görünmeden çizim olmamalı", emptyList<String>(), player.take())
        now = now.copy(visible = true)
        controller.onVisible()
        controller.onWakingUp()
        assertEquals(listOf("play"), player.take())
    }

    @Test fun `bitince yeniden görünür olsa da ekran kapanana kadar durur`() {
        val player = ready()
        now = now.copy(locked = true, visible = true)
        controller.onVisible()
        controller.onEnded()
        player.take()
        controller.onHidden()
        assertEquals(emptyList<String>(), player.take())
        controller.onScreenOff()
        assertEquals(listOf("start"), player.take())
    }

    @Test fun `oynarken ekran kapanırsa hemen durur`() {
        val player = ready()
        now = now.copy(locked = true, visible = true)
        controller.onVisible()
        player.take()
        controller.onScreenOff()
        assertEquals(listOf("stop", "start"), player.take())
    }

    @Test fun `pil tasarrufunda hiç oynamaz`() {
        now = now.copy(powerSave = true, locked = true, visible = true)
        val player = ready()
        controller.onScreenOff()
        controller.onVisible()
        assertEquals(emptyList<String>(), player.take())
    }

    @Test fun `iki ekranı kaplarken kilit açılınca durur ve öyle kalır`() {
        now = now.copy(coversHome = true, locked = true, visible = true)
        val player = ready()
        now = now.copy(locked = false)
        controller.onUnlocked()
        assertEquals(listOf("stop"), player.take())
        controller.onHidden()
        controller.onVisible()
        assertEquals(emptyList<String>(), player.take())
    }

    @Test fun `yarım kalamayan animasyon kilit açılınca sonuna kadar oynar`() {
        now = now.copy(coversHome = true, locked = true, visible = true)
        val player = ready(FakePlayer(restsAnywhere = false))
        now = now.copy(locked = false)
        controller.onUnlocked()
        assertEquals(emptyList<String>(), player.take())
        controller.onHidden()
        controller.onVisible()
        assertEquals(listOf("stop", "end"), player.take())
    }

    @Test fun `parmak iziyle doğrudan ana ekrana geçince ilk karede takılı kalmaz`() {
        now = now.copy(coversHome = true)
        val player = ready()
        controller.onScreenOff()
        player.take()
        now = now.copy(visible = true)
        controller.onVisible()
        assertEquals(listOf("end"), player.take())
    }

    @Test fun `içerik değişince eskisi bırakılır, yenisi çizilir`() {
        val old = ready()
        val next = FakePlayer()
        controller.setPlayer(next)
        assertEquals(listOf("release"), old.take())
        assertEquals(listOf("end"), next.take())
    }

    @Test fun `yüzey yokken çizim yapılmaz`() {
        val player = ready()
        controller.onSurfaceLost()
        assertEquals(listOf("detach"), player.take())
        now = now.copy(locked = true, visible = true)
        controller.onVisible()
        controller.onScreenOff()
        assertEquals(emptyList<String>(), player.take())
    }
}
