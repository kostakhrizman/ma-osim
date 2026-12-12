package io.github.kostakhrizman.maosim

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Hebrew / English (Settings → Language). Hebrew is the default; the screen goes right-to-left with it. */
object Lang {
    var he by mutableStateOf(true)
}

fun tr(en: String, he: String) = if (Lang.he) he else en

private val HE_DAY = listOf("ב׳", "ג׳", "ד׳", "ה׳", "ו׳", "ש׳", "א׳")   // Monday … Sunday
private val HE_MONTH = listOf("ינו׳", "פבר׳", "מרץ", "אפר׳", "מאי", "יוני", "יולי", "אוג׳", "ספט׳", "אוק׳", "נוב׳", "דצמ׳")
private val HE_DAY_KEY = mapOf("sun" to "א׳", "mon" to "ב׳", "tue" to "ג׳", "wed" to "ד׳", "thu" to "ה׳", "fri" to "ו׳", "sat" to "שבת")

/** "Tue" / "יום ג׳" */
fun dayName(d: LocalDate): String = if (Lang.he) (if (d.dayOfWeek.value == 6) "שבת" else "יום " + HE_DAY[d.dayOfWeek.value - 1])
    else d.format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH))

fun monthName(d: LocalDate): String = if (Lang.he) HE_MONTH[d.monthValue - 1] else d.format(DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH))

/** "Tue 15 Dec" / "ג׳ 15 דצמ׳" */
fun dateText(d: LocalDate, month: Boolean = true): String =
    if (Lang.he) HE_DAY[d.dayOfWeek.value - 1] + " " + d.dayOfMonth + (if (month) " " + monthName(d) else "")
    else d.format(DateTimeFormatter.ofPattern(if (month) "EEE d MMM" else "EEE d", Locale.ENGLISH))

/** "tue" → "Tue" / "ג׳" */
fun weekdayKey(k: String): String { val s = k.trim().take(3).lowercase(); return if (Lang.he) HE_DAY_KEY[s] ?: s else s.replaceFirstChar { it.uppercase() } }

/** the name to show: Hebrew name in Hebrew mode when there is one */
val Event.name: String get() = if (Lang.he) titleHe ?: title else title
/** the other language's name, shown small under the main one */
val Event.otherName: String? get() = if (Lang.he) title.takeIf { titleHe != null && it != titleHe } else titleHe

val CITY_HE = mapOf(
    "Jerusalem" to "ירושלים", "Tel Aviv" to "תל אביב", "Haifa" to "חיפה", "Be'er Sheva" to "באר שבע", "Eilat" to "אילת",
    "Tiberias" to "טבריה", "Ariel" to "אריאל", "Hebron" to "חברון", "Mitzpe Ramon" to "מצפה רמון", "Katzrin" to "קצרין",
    "Kiryat Shmona" to "קריית שמונה", "Shechem" to "שכם", "Ma'ale Adumim" to "מעלה אדומים", "Safed" to "צפת", "Netanya" to "נתניה",
    "Ashdod" to "אשדוד", "Nazareth" to "נצרת", "Jericho" to "יריחו", "Ashkelon" to "אשקלון", "Modi'in" to "מודיעין", "Afula" to "עפולה",
    "Akko" to "עכו", "Dimona" to "דימונה", "Arad" to "ערד", "Ein Gedi" to "עין גדי", "Beit She'an" to "בית שאן", "Gush Etzion" to "גוש עציון",
    "Beit Shemesh" to "בית שמש", "Shiloh" to "שילה", "Nahariya" to "נהריה", "Herzliya" to "הרצליה", "Rehovot" to "רחובות", "Efrat" to "אפרת",
    "Kiryat Arba" to "קריית ארבע", "Beit El" to "בית אל", "Kedumim" to "קדומים", "Karnei Shomron" to "קרני שומרון",
    "Ma'ale Efraim" to "מעלה אפרים", "Zichron Ya'akov" to "זכרון יעקב", "Caesarea" to "קיסריה", "Rosh Pina" to "ראש פינה",
    "Yeruham" to "ירוחם", "Ofakim" to "אופקים", "Sderot" to "שדרות", "Kfar Saba" to "כפר סבא", "Petah Tikva" to "פתח תקווה",
    "Rishon LeZion" to "ראשון לציון", "Hadera" to "חדרה", "Yad HaShmona" to "יד השמונה",
)
fun cityName(en: String) = if (Lang.he) CITY_HE[en] ?: en else en

private val STYLE_HE = mapOf("white" to "לבן", "warm" to "חם", "colorful" to "צבעוני", "dark" to "כהה")
private val PIN_HE = mapOf("graphite" to "גרפיט", "red" to "אדום-אפור", "slate" to "כחול-אפור")
fun styleName(k: String, en: String) = if (Lang.he) STYLE_HE[k] ?: en else en
fun pinName(k: String, en: String) = if (Lang.he) PIN_HE[k] ?: en else en
