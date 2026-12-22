package com.kilitekrani.app.play

import android.view.Surface

/** Bir duvar kağıdını yüzeye çizer. Durduğunda son çizilen kare ekranda kalır. */
interface FramePlayer {
    /** Animasyonun herhangi bir karesi sabit görsel olarak düzgün duruyor mu? */
    val restsAnywhere: Boolean

    fun attach(surface: Surface)

    /** Döndüğünde yüzey artık kullanılmıyordur. */
    fun detach()

    fun play()
    fun stop()
    fun showStart()
    fun showEnd()
    fun release()
}
