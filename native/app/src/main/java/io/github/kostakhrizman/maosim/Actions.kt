package io.github.kostakhrizman.maosim

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

val TZ: ZoneId = ZoneId.of("Asia/Jerusalem")
fun today(): LocalDate = LocalDate.now(TZ)

/** "Thu 18 Dec" or "Thu 18 – Sat 20 Dec" */
fun whenText(e: Event): String {
    if (e.weekly) return tr("Every ", "כל יום ") + e.days.orEmpty().joinToString(tr(" & ", " ו")) { weekdayKey(it) }
    val a = e.startDate ?: return e.`when` ?: tr("Ongoing", "פתוח תמיד")
    val b = e.endDate ?: a
    return if (a == b) dateText(a) else dateText(a, month = a.month != b.month) + " – " + dateText(b)
}

private fun open(c: Context, uri: String) {
    try { c.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    catch (_: ActivityNotFoundException) { Toast.makeText(c, tr("No app can open this", "אין אפליקציה שיכולה לפתוח את זה"), Toast.LENGTH_SHORT).show() }
}

fun openUrl(c: Context, url: String) = open(c, url)
fun waze(c: Context, e: Event) = open(c, "https://waze.com/ul?ll=${e.lat},${e.lng}&navigate=yes")
fun googleMaps(c: Context, e: Event) = open(c, "https://www.google.com/maps/dir/?api=1&destination=${e.lat},${e.lng}")
fun call(c: Context, phone: String) = open(c, "tel:" + phone.filter { it.isDigit() || it == '+' })

/** Adds the event to the phone's calendar (Google Calendar opens with it filled in; the user taps Save). */
fun addToCalendar(c: Context, e: Event) {
    val start = e.startDate ?: return
    val end = e.endDate ?: start
    val i = Intent(Intent.ACTION_INSERT).setData(CalendarContract.Events.CONTENT_URI)
        .putExtra(CalendarContract.Events.TITLE, e.title.ifBlank { e.titleHe ?: "Event" })
        .putExtra(CalendarContract.Events.EVENT_LOCATION, listOfNotNull(e.venue, e.city).joinToString(", "))
        .putExtra(CalendarContract.Events.DESCRIPTION, listOfNotNull(e.titleHe, e.time, e.description, e.url).joinToString("\n"))
    val st = e.startTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
    if (st != null) {
        val et = e.endTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: st.plusHours(2)
        val endDay = if (e.endTime != null || end == start) end else start
        i.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start.atTime(st).atZone(TZ).toInstant().toEpochMilli())
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endDay.atTime(et).atZone(TZ).toInstant().toEpochMilli())
            .putExtra(CalendarContract.Events.EVENT_TIMEZONE, TZ.id)
    } else {
        // all-day events are stored in UTC midnights
        i.putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    }
    try { c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    catch (_: ActivityNotFoundException) { Toast.makeText(c, tr("No calendar app found", "לא נמצאה אפליקציית יומן"), Toast.LENGTH_SHORT).show() }
}

fun shareApp(c: Context) {
    val text = tr("What's Next: events and things to do around Israel on a map.\nInstall: ${SITE}whats-next.apk\nTo add events too, ask me for the key and paste it in Settings → GitHub key.",
        "What's Next: אירועים ודברים לעשות בכל הארץ, על מפה.\nהתקנה: ${SITE}whats-next.apk\nכדי להוסיף אירועים, בקשו ממני את המפתח והדביקו אותו בהגדרות ← מפתח GitHub.")
    c.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), tr("Share What's Next", "שיתוף האפליקציה"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

fun copyText(c: Context, label: String, text: String) {
    val cm = c.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text).apply {
        description.extras = android.os.PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    })
}
