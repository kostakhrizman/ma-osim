package io.github.kostakhrizman.maosim

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

/** One item on the map: an event (has dates) or an ongoing place (no dates). Same fields as events.js on the site. */
@Serializable
data class Event(
    val id: String,
    val kind: String? = null,
    val category: String? = null,
    val title: String = "",
    @SerialName("title_he") val titleHe: String? = null,
    val start: String? = null,
    val end: String? = null,
    val time: String? = null,
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("end_time") val endTime: String? = null,
    val venue: String? = null,
    val city: String? = null,
    val price: String? = null,
    val phone: String? = null,
    val url: String? = null,
    val description: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val added: String? = null,
    /** repeats every week on these days ("sun"…"sat"), e.g. a workshop every Tuesday; no start date then */
    val days: List<String>? = null,
    /** only on chat cards: a short "when" text */
    val `when`: String? = null,
) {
    val cat get() = if (category in CATEGORIES) category!! else "other"
    val weekly get() = start == null && !days.isNullOrEmpty()
    val isPlace get() = start == null && !weekly
    fun onDay(d: LocalDate) = days.orEmpty().any { it.trim().take(3).equals(d.dayOfWeek.name.take(3), ignoreCase = true) }
    val startDate: LocalDate? get() = start?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val endDate: LocalDate? get() = (end ?: start)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
}

@Serializable
data class EventsFile(val updated: String? = null, val events: List<Event> = emptyList())

class Category(private val en: String, private val he: String) { val label get() = tr(en, he) }

val CATEGORIES = linkedMapOf(
    "food" to Category("Food & drink", "אוכל ושתייה"),
    "music" to Category("Music", "מוזיקה"),
    "theater" to Category("Theater & comedy", "תיאטרון וסטנדאפ"),
    "art" to Category("Art & museums", "אמנות ומוזיאונים"),
    "nature" to Category("Nature & hikes", "טבע וטיולים"),
    "family" to Category("Kids & family", "ילדים ומשפחה"),
    "nightlife" to Category("Nightlife", "חיי לילה"),
    "sport" to Category("Sport", "ספורט"),
    "festival" to Category("Festivals & markets", "פסטיבלים ושווקים"),
    "lecture" to Category("Workshops & talks", "סדנאות והרצאות"),
    "tour" to Category("Tours & trips", "סיורים"),
    "other" to Category("Other", "אחר"),
)

/** Map looks (Settings → Map style). Boundary, place-name and POI layers are never drawn in any of them. */
class MapPalette(
    val label: String, val land: String, val water: String, val wood: String, val grass: String, val res: String,
    val bld: String, val mw: String, val pr: String, val sec: String, val minor: String, val rail: String,
    val mask: String, val lc: String, val lh: String,
)

val MAP_STYLES = linkedMapOf(
    "white" to MapPalette("White", "#fbfbfa", "#d5e3ea", "#eaf0e6", "#f0f3ec", "#f4f4f2", "#ebebe8", "#cfd3d6", "#dcdfe1", "#e6e8e9", "#eeeff0", "#dcdcdc", "#d4d6d8", "#3c464b", "#ffffff"),
    "warm" to MapPalette("Warm", "#f7f4ee", "#cfe3ec", "#e3ecd9", "#ecf0e1", "#f1ede6", "#e9e3d9", "#f0c987", "#efd3a0", "#e8e1d4", "#ffffff", "#d6d0c6", "#d8dadb", "#2c3a40", "#ffffff"),
    "colorful" to MapPalette("Colorful", "#f3efe6", "#7fbfec", "#a9d88c", "#c6e6ac", "#ece3d8", "#e2d6c8", "#f39a4e", "#fbcf6e", "#fff3c4", "#ffffff", "#cfc6b8", "#d6d8d9", "#24323a", "#ffffff"),
    "dark" to MapPalette("Dark", "#24282c", "#141b22", "#263129", "#283029", "#2b2f33", "#33373b", "#6b5a3c", "#4d4a43", "#3d4247", "#363b40", "#3a3f44", "#3c3f42", "#e6e9eb", "#111111"),
)

/** Pins: one color for all, a different icon per category (Settings → Pin color). */
val PIN_COLORS = linkedMapOf(
    "graphite" to ("Graphite" to 0xFF3D454B),
    "red" to ("Gray-red" to 0xFFA0464A),
    "slate" to ("Slate blue" to 0xFF3F5F86),
)

/** City labels the app draws itself (the tiles have no labels). tier 2 = always, 1 = closer, 0 = closest. */
val CITIES = listOf(
    Triple("Jerusalem", 31.778 to 35.225, 2), Triple("Tel Aviv", 32.08 to 34.78, 2), Triple("Haifa", 32.794 to 34.99, 2),
    Triple("Be'er Sheva", 31.252 to 34.791, 2), Triple("Eilat", 29.557 to 34.952, 2), Triple("Tiberias", 32.795 to 35.531, 2),
    Triple("Ariel", 32.105 to 35.17, 2), Triple("Hebron", 31.53 to 35.095, 2), Triple("Mitzpe Ramon", 30.61 to 34.80, 2),
    Triple("Katzrin", 32.99 to 35.69, 2), Triple("Kiryat Shmona", 33.207 to 35.57, 2),
    Triple("Shechem", 32.22 to 35.26, 1), Triple("Ma'ale Adumim", 31.777 to 35.30, 1), Triple("Safed", 32.965 to 35.496, 1),
    Triple("Netanya", 32.33 to 34.86, 1), Triple("Ashdod", 31.80 to 34.65, 1), Triple("Nazareth", 32.70 to 35.30, 1),
    Triple("Jericho", 31.86 to 35.46, 1), Triple("Ashkelon", 31.67 to 34.57, 1), Triple("Modi'in", 31.90 to 35.01, 1),
    Triple("Afula", 32.61 to 35.29, 1), Triple("Akko", 32.93 to 35.08, 1), Triple("Dimona", 31.07 to 35.03, 1),
    Triple("Arad", 31.26 to 35.21, 1), Triple("Ein Gedi", 31.46 to 35.39, 1), Triple("Beit She'an", 32.50 to 35.50, 1),
    Triple("Gush Etzion", 31.655 to 35.12, 1), Triple("Beit Shemesh", 31.75 to 34.99, 1), Triple("Shiloh", 32.053 to 35.29, 1),
    Triple("Nahariya", 33.01 to 35.10, 0), Triple("Herzliya", 32.165 to 34.84, 0), Triple("Rehovot", 31.89 to 34.81, 0),
    Triple("Efrat", 31.653 to 35.153, 0), Triple("Kiryat Arba", 31.535 to 35.125, 0), Triple("Beit El", 31.94 to 35.22, 0),
    Triple("Kedumim", 32.21 to 35.16, 0), Triple("Karnei Shomron", 32.17 to 35.10, 0), Triple("Ma'ale Efraim", 32.08 to 35.40, 0),
    Triple("Zichron Ya'akov", 32.57 to 34.95, 0), Triple("Caesarea", 32.50 to 34.90, 0), Triple("Rosh Pina", 32.97 to 35.54, 0),
    Triple("Yeruham", 30.99 to 34.93, 0), Triple("Ofakim", 31.31 to 34.62, 0), Triple("Sderot", 31.525 to 34.595, 0),
    Triple("Kfar Saba", 32.175 to 34.907, 0), Triple("Petah Tikva", 32.09 to 34.885, 0), Triple("Rishon LeZion", 31.96 to 34.80, 0),
    Triple("Hadera", 32.44 to 34.92, 0), Triple("Yad HaShmona", 31.797 to 35.094, 0),
)

object Ui {
    val ink = Color(0xFF1D2A30)
    val muted = Color(0xFF6B7A80)
    val line = Color(0xFFE3E8EA)
    val accent = Color(0xFF1A6FE0)
    val accentSoft = Color(0xFFEEF4FD)
    val dayText = Color(0xFF15191C)
    val dayMuted = Color(0xFF8B9499)
    val field = Color(0xFFF2F5F6)
}

fun hex(s: String) = Color(android.graphics.Color.parseColor(s))
