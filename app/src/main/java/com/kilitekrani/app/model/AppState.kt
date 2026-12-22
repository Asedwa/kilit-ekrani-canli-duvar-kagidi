package com.kilitekrani.app.model

import org.json.JSONArray
import org.json.JSONObject

/** Adlar kayıtlı ayarlarda geçer, değiştirilmemeli. [shader], assets/shaders içindeki dosyadır. */
enum class PatternKind(val shader: String) {
    DOTS("dots"),
    GLOW("glow"),
    RINGS("rings"),
    WAVES("waves"),
    ORBIT("orbit"),
    MOON("moon"),
    AURORA("aurora"),
    SILK("silk"),
    LAVA("lava"),
    STARS("stars"),
    HORIZON("horizon"),
    RAIN("rain"),
    PULSE("pulse"),
    SPIRAL("spiral"),
    CONTOUR("contour"),
    HIVE("hive"),
    TILES("tiles"),
    EQUALIZER("equalizer"),
    RADAR("radar"),
    WEB("web"),
    BEAMS("beams"),
    MORSE("morse"),
    MOIRE("moire"),
}

enum class PhotoMotion { STILL, ZOOM, DOTS }

enum class Speed(val factor: Float) { SLOW(0.7f), NORMAL(1f), FAST(1.5f) }

/** Desen ve fotoğraf animasyonunun kare hızı ve süresi. */
enum class Quality(val fps: Int, val lengthFactor: Float) {
    SAVER(24, 0.6f), BALANCED(30, 1f), HIGH(60, 1f)
}

sealed interface Wallpaper {
    val id: String
}

data class Pattern(val kind: PatternKind) : Wallpaper {
    override val id = "pattern-${kind.name}"
}

data class Photo(override val id: String, val motion: PhotoMotion = PhotoMotion.ZOOM) : Wallpaper

data class Video(override val id: String, val durationMs: Long, val loop: Boolean = false) : Wallpaper

data class AppState(
    val selectedId: String = PATTERNS.first().id,
    val media: List<Wallpaper> = emptyList(),
    val accent: Int = ACCENTS.first(),
    val speed: Speed = Speed.NORMAL,
    val quality: Quality = Quality.BALANCED,
) {
    val selected: Wallpaper get() = find(selectedId) ?: PATTERNS.first()

    fun find(id: String): Wallpaper? = (media + PATTERNS).find { it.id == id }

    fun add(item: Wallpaper) = copy(media = listOf(item) + media)

    fun update(item: Wallpaper) = copy(media = media.map { if (it.id == item.id) item else it })

    fun remove(id: String) = copy(
        media = media.filterNot { it.id == id },
        selectedId = if (selectedId == id) PATTERNS.first().id else selectedId,
    )

    fun toJson(): String = JSONObject()
        .put("selected", selectedId)
        .put("accent", accent)
        .put("speed", speed.name)
        .put("quality", quality.name)
        .put("media", JSONArray(media.mapNotNull(::encode)))
        .toString()

    companion object {
        val PATTERNS: List<Pattern> = PatternKind.entries.map(::Pattern)
        val ACCENTS = listOf(0xFFD71921, 0xFFF2F2F2, 0xFFFFC700, 0xFF3D7BFF, 0xFF2FBF71).map { it.toInt() }

        fun fromJson(text: String): AppState {
            val json = JSONObject(text)
            val media = json.optJSONArray("media") ?: JSONArray()
            return AppState(
                selectedId = json.optString("selected", PATTERNS.first().id),
                media = (0 until media.length()).mapNotNull { decode(media.getJSONObject(it)) },
                accent = json.optInt("accent", ACCENTS.first()),
                speed = enumOr(json.optString("speed"), Speed.NORMAL),
                quality = enumOr(json.optString("quality"), Quality.BALANCED),
            )
        }

        private fun encode(item: Wallpaper): JSONObject? = when (item) {
            is Pattern -> null
            is Photo -> JSONObject().put("type", "photo").put("id", item.id).put("motion", item.motion.name)
            is Video -> JSONObject().put("type", "video").put("id", item.id)
                .put("durationMs", item.durationMs).put("loop", item.loop)
        }

        private fun decode(json: JSONObject): Wallpaper? = when (json.optString("type")) {
            "photo" -> Photo(json.getString("id"), enumOr(json.optString("motion"), PhotoMotion.ZOOM))
            "video" -> Video(json.getString("id"), json.getLong("durationMs"), json.optBoolean("loop"))
            else -> null
        }

        private inline fun <reified T : Enum<T>> enumOr(name: String, fallback: T): T =
            enumValues<T>().find { it.name == name } ?: fallback
    }
}
