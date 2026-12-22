package com.kilitekrani.deneme

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Olayları hem logcat'e hem uygulamada okunabilen bir dosyaya yazar. */
object SpikeLog {
    private val time = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")

    private fun file(context: Context) = File(context.filesDir, "gunluk.txt")

    @Synchronized
    fun add(context: Context, source: String, message: String) {
        Log.i("KilitDeneme", "$source $message")
        file(context).appendText("${LocalTime.now().format(time)} $source $message\n")
    }

    @Synchronized
    fun read(context: Context): String {
        val header = "${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}, ${Build.DISPLAY}\n"
        return header + (file(context).takeIf { it.exists() }?.readText() ?: "")
    }

    @Synchronized
    fun clear(context: Context) {
        file(context).delete()
    }
}
