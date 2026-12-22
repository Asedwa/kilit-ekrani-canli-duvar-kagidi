package com.kilitekrani.app.media

/** Videodan alınacak bölüm, milisaniye. */
data class Trim(val startMs: Long, val endMs: Long) {
    val lengthMs get() = endMs - startMs

    /** Kaydırıcıdan gelen yeni uçları süre sınırlarına uydurur; hareket eden uç korunur. */
    fun moveTo(newStart: Long, newEnd: Long, totalMs: Long): Trim {
        var start = newStart.coerceIn(0, totalMs)
        var end = newEnd.coerceIn(start, totalMs)
        val startMoved = newStart != startMs
        val length = (end - start).coerceIn(minOf(MIN_MS, totalMs), MAX_MS)
        if (startMoved) {
            end = start + length
            if (end > totalMs) {
                end = totalMs
                start = end - length
            }
        } else {
            start = end - length
            if (start < 0) {
                start = 0
                end = length
            }
        }
        return Trim(start, end)
    }

    companion object {
        const val MIN_MS = 1_000L
        const val MAX_MS = 10_000L

        fun initial(totalMs: Long) = Trim(0, minOf(totalMs, MAX_MS))
    }
}
