package io.github.kostakhrizman.maosim

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

const val SITE = "https://kostakhrizman.github.io/ma-osim/"
const val REPO = "kostakhrizman/ma-osim"
const val OWNER = "kostakhrizman"

val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; explicitNulls = false }

/** Settings saved on the phone. */
class Prefs(c: Context) {
    private val p: SharedPreferences = c.getSharedPreferences("whats-next", Context.MODE_PRIVATE)
    var cats: Set<String>
        get() = p.getStringSet("cats", null)?.filter { it in CATEGORIES }?.toSet()?.takeIf { it.isNotEmpty() } ?: CATEGORIES.keys
        set(v) = p.edit().putStringSet("cats", v).apply()
    var places: Boolean get() = p.getBoolean("places", true); set(v) = p.edit().putBoolean("places", v).apply()
    var past: Boolean get() = p.getBoolean("past", false); set(v) = p.edit().putBoolean("past", v).apply()
    var locate: Boolean get() = p.getBoolean("locate", false); set(v) = p.edit().putBoolean("locate", v).apply()
    var radius: Int get() = p.getInt("radius", 10); set(v) = p.edit().putInt("radius", v).apply()
    var he: Boolean get() = p.getBoolean("he", true); set(v) = p.edit().putBoolean("he", v).apply()
    var style: String
        get() = p.getString("style", "white")!!.takeIf { it in MAP_STYLES } ?: "white"
        set(v) = p.edit().putString("style", v).apply()
    var pin: String
        get() = p.getString("pin", "graphite")!!.takeIf { it in PIN_COLORS } ?: "graphite"
        set(v) = p.edit().putString("pin", v).apply()
    var key: String get() = p.getString("key", "")!!; set(v) = p.edit().putString("key", v).apply()
    var gemini: String get() = p.getString("gemini", "")!!; set(v) = p.edit().putString("gemini", v).apply()
    /** Google Maps Platform key (Places API), when it's not the Gemini key's project */
    var maps: String get() = p.getString("maps", "")!!; set(v) = p.edit().putString("maps", v).apply()
    var issue: Int get() = p.getInt("issue", 0); set(v) = p.edit().putInt("issue", v).apply()
}

/** The events live on the site (events.json, written by the PC's AI inbox); a copy is kept for offline starts. */
object EventsRepo {
    private fun cache(c: Context) = File(c.filesDir, "events.json")

    fun cached(c: Context): List<Event> =
        runCatching { json.decodeFromString<EventsFile>(cache(c).readText()).events }.getOrDefault(emptyList()).usable()

    suspend fun fetch(c: Context): List<Event>? = withContext(Dispatchers.IO) {
        runCatching {
            val h = URL(SITE + "events.json?t=" + System.currentTimeMillis()).openConnection() as HttpURLConnection
            h.connectTimeout = 10000; h.readTimeout = 15000; h.useCaches = false
            val text = try { h.inputStream.bufferedReader().readText() } finally { h.disconnect() }
            val list = json.decodeFromString<EventsFile>(text).events.usable()
            cache(c).writeText(text)
            list
        }.getOrNull()
    }

    /** after the app itself saved new events: keep them for the next start too */
    fun store(c: Context, list: List<Event>) = runCatching { cache(c).writeText(json.encodeToString(EventsFile(today().toString(), list))) }

    private fun List<Event>.usable() = filter { it.lat != null && it.lng != null }
}
