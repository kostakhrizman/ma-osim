package io.github.kostakhrizman.maosim

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// ---------------------------------------------------------------- event card

@Composable
fun DetailCard(e: Event, onDelete: (() -> Unit)? = null) {
    val ctx = LocalContext.current
    var ask by remember { mutableStateOf(false) }
    if (ask) AlertDialog(onDismissRequest = { ask = false },
        title = { Text(tr("Delete this?", "למחוק?")) },
        text = { Text(tr("\"${e.name}\" will be removed from the map for everyone.", "\"${e.name}\" יוסר מהמפה אצל כולם.")) },
        confirmButton = { TextButton({ ask = false; onDelete?.invoke() }) { Text(tr("Delete", "מחיקה"), color = Color(0xFFD93025)) } },
        dismissButton = { TextButton({ ask = false }) { Text(tr("Cancel", "ביטול")) } })
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconDot(e.cat, 32.dp); Spacer(Modifier.width(10.dp))
            Text(CATEGORIES.getValue(e.cat).label, color = Ui.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(e.name, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ui.ink, modifier = Modifier.padding(top = 10.dp))
        e.otherName?.let { Text(it, fontSize = 15.sp, color = Ui.muted, modifier = Modifier.fillMaxWidth()) }
        Spacer(Modifier.height(10.dp))
        val whenLine = (if (e.isPlace) (e.`when` ?: tr("Ongoing", "פתוח תמיד")) else whenText(e)) + (e.time?.let { " · $it" } ?: e.startTime?.let { " · $it" } ?: "")
        InfoRow(tr("When", "מתי"), whenLine)
        listOfNotNull(e.venue, e.city).joinToString(", ").takeIf { it.isNotBlank() }?.let { InfoRow(tr("Where", "איפה"), it) }
        e.price?.let { InfoRow(tr("Price", "מחיר"), it) }
        e.phone?.let { p -> InfoRow(tr("Phone", "טלפון"), p, link = true) { call(ctx, p) } }
        e.description?.let { Text(it, fontSize = 14.sp, color = Ui.ink, lineHeight = 20.sp, modifier = Modifier.padding(top = 10.dp)) }
        Spacer(Modifier.height(16.dp))
        if (e.lat != null) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionButton("Waze", Modifier.weight(1f)) { waze(ctx, e) }
            ActionButton("Google Maps", Modifier.weight(1f)) { googleMaps(ctx, e) }
        }
        if (e.start != null) ActionButton(tr("Add to Google Calendar", "הוספה ליומן Google"), Modifier.fillMaxWidth().padding(top = 10.dp), primary = true, icon = Icons.Outlined.CalendarMonth) { addToCalendar(ctx, e) }
        e.url?.let { u ->
            Text(tr("Open the website ↗", "לאתר ולהזמנות ↗"), color = Ui.accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                modifier = Modifier.padding(top = 14.dp, bottom = 10.dp).clip(RoundedCornerShape(6.dp)).clickable { openUrl(ctx, u) }.padding(4.dp))
        }
        if (onDelete != null) Text(tr("Delete", "מחיקה"), color = Color(0xFFD93025), fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            modifier = Modifier.padding(top = 6.dp).clip(RoundedCornerShape(6.dp)).clickable { ask = true }.padding(4.dp))
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String, link: Boolean = false, onClick: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, color = Ui.muted, fontSize = 14.sp, modifier = Modifier.width(64.dp))
        Text(value, color = if (link) Ui.accent else Ui.ink, fontSize = 14.sp, modifier = Modifier.weight(1f).then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier))
    }
}

// ---------------------------------------------------------------- settings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsPanel(st: AppState, onRefresh: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var upd by remember { mutableStateOf(0) }   // 0 checking, 1 couldn't, 2 newer, 3 latest
    var failed by remember { mutableStateOf("") }
    var newer by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(Unit) {
        val p = Updater.published(ctx)
        newer = p != null && p.built > Updater.built
        upd = when { p == null -> 1; newer -> 2; else -> 3 }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Text(tr("Settings", "הגדרות"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ui.ink, modifier = Modifier.padding(vertical = 8.dp))

        val updText = failed.ifEmpty { when (upd) { 0 -> tr("Checking…", "בודק…"); 1 -> tr("Couldn't check", "לא הצלחתי לבדוק"); 2 -> tr("A new version is ready", "יש גרסה חדשה"); else -> tr("You have the latest version", "יש לך את הגרסה האחרונה") } }
        Row1(Icons.Outlined.SystemUpdate, tr("Update to the latest version", "עדכון לגרסה האחרונה"), progress?.let { tr("Downloading", "מוריד") + " ${(it * 100).toInt()}%" } ?: updText) {
            if (!newer || progress != null) return@Row1
            if (!Updater.mayInstall(ctx)) { toast(ctx, tr("Allow installs from What's Next, then tap Update again", "אשרו התקנות מהאפליקציה, ואז לחצו שוב על עדכון")); return@Row1 }
            scope.launch {
                progress = 0f
                runCatching { Updater.download(ctx) { p -> scope.launch { progress = p } } }
                    .onSuccess { progress = null; Updater.install(ctx, it) }
                    .onFailure { progress = null; failed = tr("Download failed", "ההורדה נכשלה") + " (${it.javaClass.simpleName}: ${it.message ?: ""}). " + tr("Try again", "נסו שוב") }
            }
        }
        progress?.let { LinearProgressIndicator(progress = { it }, Modifier.fillMaxWidth().padding(bottom = 6.dp), color = Ui.accent) }
        Row1(Icons.Outlined.Refresh, tr("Refresh events", "רענון האירועים"), "${st.events.size} " + tr("on the map", "על המפה"), onRefresh)

        Section(tr("Language", "שפה"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LangChip("עברית", Lang.he) { Lang.he = true; st.prefs.he = true }
            LangChip("English", !Lang.he) { Lang.he = false; st.prefs.he = false }
        }

        Section(tr("Map style", "סגנון מפה"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MAP_STYLES.forEach { (k, p) ->
                Chip(styleName(k, p.label), st.style == k, swatch = hex(p.land), swatch2 = hex(p.mw)) { st.style = k; st.save() }
            }
        }
        Section(tr("Pin color", "צבע הסיכות"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PIN_COLORS.forEach { (k, v) -> Chip(pinName(k, v.first), st.pin == k, swatch = Color(v.second)) { st.pin = k; st.save() } }
        }

        Section(tr("Show", "להציג"))
        Toggle(tr("Ongoing places", "מקומות קבועים"), tr("Restaurants and spots with no date", "מסעדות ומקומות בלי תאריך"), st.places) { st.places = it; st.save() }
        Toggle(tr("Past events", "אירועים שעברו"), tr("Events that are already over", "אירועים שכבר הסתיימו"), st.past) { st.past = it; st.save() }
        Toggle(tr("Start map at my location", "לפתוח את המפה במיקום שלי"), tr("Uses the phone's approximate location", "משתמש במיקום של הטלפון"), st.locate) { st.locate = it; st.save() }

        Section(tr("Gemini key (the AI)", "מפתח Gemini (הבינה המלאכותית)"))
        Text(if (st.gemini.isBlank()) tr("From Google. It stays on this phone.", "מ-Google. נשמר רק בטלפון הזה.") else tr("Saved on this phone. Paste a new one to replace it.", "שמור בטלפון. הדביקו חדש כדי להחליף."), color = Ui.muted, fontSize = 13.sp)
        Text(if (st.gemini.isBlank()) tr("Get a key ↗", "קבלת מפתח ↗") else tr("Get a new key ↗", "קבלת מפתח חדש ↗"), color = Ui.accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(6.dp)).clickable { openUrl(ctx, "https://aistudio.google.com/apikey") }.padding(4.dp))
        KeyField(if (st.gemini.isBlank()) "AIza…" else "••••••••") { st.gemini = it; st.prefs.gemini = it; toast(ctx, tr("Gemini key saved", "מפתח Gemini נשמר")) }

        Section(tr("Google Maps key (finds places fast)", "מפתח Google Maps (מוצא מקומות מהר)"))
        Text(if (st.maps.isBlank()) tr("Optional. From Google Cloud → Credentials. It stays on this phone.", "לא חובה. מ-Google Cloud ← Credentials. נשמר רק בטלפון הזה.") else tr("Saved on this phone. Paste a new one to replace it.", "שמור בטלפון. הדביקו חדש כדי להחליף."), color = Ui.muted, fontSize = 13.sp)
        Text(tr("Open Credentials ↗", "פתיחת Credentials ↗"), color = Ui.accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(6.dp)).clickable { openUrl(ctx, "https://console.cloud.google.com/apis/credentials") }.padding(4.dp))
        KeyField(if (st.maps.isBlank()) "AIza…" else "••••••••") { st.maps = it; st.prefs.maps = it; toast(ctx, tr("Maps key saved", "מפתח Maps נשמר")) }

        Section(tr("GitHub key", "מפתח GitHub"))
        Text(if (st.key.isBlank()) tr("Needed for the + chat. It stays on this phone.", "נדרש לצ'אט של +. נשמר רק בטלפון הזה.") else tr("Saved on this phone. Paste a new one to replace it.", "שמור בטלפון. הדביקו חדש כדי להחליף."),
            color = Ui.muted, fontSize = 13.sp)
        KeyField(if (st.key.isBlank()) "github_pat_…" else "••••••••") { st.key = it; st.prefs.key = it; toast(ctx, tr("Key saved", "המפתח נשמר")) }

        Section(tr("Family", "משפחה"))
        Row1(Icons.Outlined.Share, tr("Share the app", "שיתוף האפליקציה"), tr("Send the install link", "שליחת קישור ההתקנה")) { shareApp(ctx) }
        if (st.key.isNotBlank()) Row1(Icons.Outlined.ContentCopy, tr("Copy the GitHub key", "העתקת מפתח GitHub"), tr("Paste it in the other phone's Settings to add events too", "להדביק בהגדרות בטלפון השני כדי להוסיף אירועים")) {
            copyText(ctx, "GitHub key", st.key); toast(ctx, tr("GitHub key copied", "מפתח GitHub הועתק"))
        }
        if (st.gemini.isNotBlank()) Row1(Icons.Outlined.ContentCopy, tr("Copy the Gemini key", "העתקת מפתח Gemini"), tr("Same, for the AI chat", "אותו דבר, לצ'אט")) {
            copyText(ctx, "Gemini key", st.gemini); toast(ctx, tr("Gemini key copied", "מפתח Gemini הועתק"))
        }

        val built = if (BuildConfig.BUILT > 0) DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH)
            .format(java.time.Instant.ofEpochMilli(BuildConfig.BUILT).atZone(ZoneId.systemDefault())) else "dev"
        Text("What’s Next ${BuildConfig.VERSION_NAME} · " + tr("built", "נבנתה") + " $built", color = Ui.muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 20.dp))
    }
}

@Composable
private fun KeyField(hint: String, onSave: (String) -> Unit) {
    var keyIn by remember { mutableStateOf("") }
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(44.dp).background(Ui.field, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
            if (keyIn.isEmpty()) Text(hint, color = Ui.muted, fontSize = 14.sp)
            BasicTextField(keyIn, { keyIn = it.trim() }, singleLine = true, visualTransformation = PasswordVisualTransformation(),
                textStyle = TextStyle(fontSize = 14.sp, color = Ui.ink), modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.width(8.dp))
        ActionButton(tr("Save", "שמירה"), primary = true) { if (keyIn.isNotBlank()) { onSave(keyIn); keyIn = "" } }
    }
}

@Composable
private fun Section(t: String) = Text(t, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ui.muted, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))

@Composable
private fun Row1(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(Ui.accentSoft, CircleShape), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Ui.accent, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(12.dp))
        Column { Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ui.ink); Text(sub, fontSize = 13.sp, color = Ui.muted) }
    }
}

@Composable
private fun Toggle(title: String, sub: String, on: Boolean, set: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { set(!on) }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, fontSize = 15.sp, color = Ui.ink); Text(sub, fontSize = 12.sp, color = Ui.muted) }
        Switch(on, set, colors = SwitchDefaults.colors(checkedTrackColor = Ui.accent))
    }
}

@Composable
private fun Chip(label: String, on: Boolean, swatch: Color, swatch2: Color? = null, onClick: () -> Unit) {
    Row(
        Modifier.height(40.dp).clip(RoundedCornerShape(20.dp)).background(Color.White)
            .border(if (on) 2.dp else 1.dp, if (on) Ui.accent else Ui.line, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(18.dp).background(swatch, CircleShape).border(1.dp, Ui.line, CircleShape), contentAlignment = Alignment.Center) {
            swatch2?.let { Box(Modifier.size(width = 12.dp, height = 3.dp).background(it, CircleShape)) }
        }
        Spacer(Modifier.width(8.dp)); Text(label, fontSize = 14.sp, color = Ui.ink)
    }
}

// ---------------------------------------------------------------- AI chat

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatPanel(st: AppState, onShow: (Event) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val list = rememberLazyListState()
    var error by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { if (st.chat.isEmpty()) st.chat = ChatStore.load(ctx) }

    fun send(text: String) {
        val t = text.trim(); val img = st.draftImg
        if (t.isEmpty() && img == null || st.thinking) return
        st.draftImg = null
        st.chat = st.chat + ChatMsg(true, t, img = img); ChatStore.save(ctx, st.chat)
        st.thinking = true; error = ""
        scope.launch {
            runCatching {
                val (reply, add, more) = Gemini.ask(st.gemini, st.chat, st.events, mapsKey = st.maps)
                val (remove, options) = more
                if (add.isNotEmpty() || remove.isNotEmpty()) {
                    // show it on the map right away; saving to the site goes on in the background
                    val ids = add.map { it.id }.toSet() + remove
                    st.events = st.events.filter { it.id !in ids } + add
                    scope.launch {
                        runCatching { RepoEvents.apply(st.key, add, remove) }
                            .onSuccess { l -> st.events = l.filter { it.lat != null && it.lng != null }; EventsRepo.store(ctx, l) }
                            .onFailure { toast(ctx, tr("Not saved to the site: ", "לא נשמר באתר: ") + (it.message ?: "")) }
                    }
                }
                ChatMsg(false, reply, cards = add, options = options)
            }.onSuccess { st.chat = st.chat + it; ChatStore.save(ctx, st.chat) }
             .onFailure { error = it.message ?: tr("Something went wrong", "משהו השתבש") }
            st.thinking = false
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Add with AI", "הוספה עם AI"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ui.ink, modifier = Modifier.weight(1f))
            if (st.chat.isNotEmpty()) Text(tr("Clear", "ניקוי"), color = Ui.muted, fontSize = 14.sp,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { st.chat = emptyList(); ChatStore.save(ctx, st.chat) }.padding(8.dp))
        }
        val missing = listOfNotNull(tr("Gemini key", "מפתח Gemini").takeIf { st.gemini.isBlank() }, tr("GitHub key", "מפתח GitHub").takeIf { st.key.isBlank() })
        if (missing.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Hello(); Text(tr("To start, add your ${missing.joinToString(" and ")} once in Settings.", "כדי להתחיל, הוסיפו ${missing.joinToString(" ו")} פעם אחת בהגדרות."), color = Ui.muted, fontSize = 14.sp, modifier = Modifier.padding(vertical = 12.dp))
                ActionButton(tr("Open Settings", "להגדרות"), primary = true) { st.panel = "settings" }
            }
            return@Column
        }
        val count = st.chat.size + (if (st.thinking) 1 else 0)
        LaunchedEffect(count) { if (count > 0) list.animateScrollToItem(count + 1) }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (st.chat.isEmpty()) item { Hello() }
            items(st.chat.size) { i ->
                val m = st.chat[i]
                if (m.me) { m.img?.let { Picture(it) }; if (m.text.isNotEmpty()) Bubble(m.text, me = true) } else BotReply(m, onShow = onShow, onSay = ::send)
            }
            item {
                if (st.thinking) Text(tr("Reading and adding…", "קורא ומוסיף…"), color = Ui.muted, fontSize = 13.sp, modifier = Modifier.padding(6.dp))
                else if (error.isNotEmpty()) Text(error, color = Color(0xFFB0600D), fontSize = 13.sp, modifier = Modifier.padding(6.dp))
            }
        }
        st.draftImg?.let { p ->
            Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Picture(p, small = true)
                Spacer(Modifier.width(8.dp))
                Text(tr("Picture attached", "תמונה מצורפת"), color = Ui.muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text("✕", color = Ui.muted, fontSize = 18.sp, modifier = Modifier.clickable { st.draftImg = null }.padding(8.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Bottom) {
            Box(Modifier.weight(1f).heightIn(min = 46.dp).background(Ui.field, RoundedCornerShape(23.dp)).padding(horizontal = 16.dp, vertical = 12.dp)) {
                if (st.draft.isEmpty()) Text(tr("A link, or tell me about an event…", "קישור, או ספרו לי על אירוע…"), color = Ui.muted, fontSize = 15.sp)
                BasicTextField(st.draft, { st.draft = it }, maxLines = 5, textStyle = TextStyle(fontSize = 15.sp, color = Ui.ink), modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(46.dp).background(if (st.thinking) Ui.muted else Ui.accent, CircleShape).clip(CircleShape).clickable { val t = st.draft; if (!st.thinking) { st.draft = ""; send(t) } }, contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.Send, tr("Send", "שליחה"), tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun Hello() = Text(
    tr("Send a link, a link with a few words, or just text, like \"Jazz in Modi'in Thursday 8pm, free\". The AI reads it and puts it on the map in a few seconds.",
        "שלחו קישור, קישור עם כמה מילים, או סתם טקסט, למשל \"ג׳אז במודיעין ביום חמישי ב-20:00, בחינם\". הבינה המלאכותית קוראת ומוסיפה למפה תוך כמה שניות."),
    color = Ui.muted, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(12.dp),
)

/** a picture the user sent (a screenshot), from the phone's files */
@Composable
private fun Picture(path: String, small: Boolean = false) {
    val bmp = remember(path) { runCatching { android.graphics.BitmapFactory.decodeFile(path, android.graphics.BitmapFactory.Options().apply { inSampleSize = if (small) 8 else 2 })?.asImageBitmap() }.getOrNull() } ?: return
    Box(if (small) Modifier else Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        androidx.compose.foundation.Image(bmp, null, contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = (if (small) Modifier.size(44.dp) else Modifier.widthIn(max = 220.dp).heightIn(max = 300.dp)).clip(RoundedCornerShape(12.dp)))
    }
}

@Composable
private fun Bubble(text: String, me: Boolean, faded: Boolean = false) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (me) Alignment.CenterEnd else Alignment.CenterStart) {
        Text(text, color = if (me) Color.White else Ui.ink, fontSize = 15.sp,
            modifier = Modifier.widthIn(max = 300.dp)
                .background(if (me) Ui.accent.copy(alpha = if (faded) .55f else 1f) else Ui.field, RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 10.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BotReply(r: ChatMsg, onShow: (Event) -> Unit, onSay: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth(0.9f).background(Ui.field, RoundedCornerShape(18.dp)).padding(12.dp)) {
        if (r.text.isNotBlank()) Text(r.text, color = Ui.ink, fontSize = 15.sp, lineHeight = 21.sp)
        r.cards.forEach { c ->
            Row(Modifier.fillMaxWidth().padding(top = 8.dp).background(Color.White, RoundedCornerShape(12.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                IconDot(c.cat, 30.dp); Spacer(Modifier.width(10.dp))
                Column {
                    Text(c.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Ui.ink)
                    Text(listOfNotNull(CATEGORIES.getValue(c.cat).label, c.city, if (c.isPlace) tr("Ongoing", "פתוח תמיד") else whenText(c)).joinToString(" · "), fontSize = 12.sp, color = Ui.muted)
                }
            }
        }
        val hasButtons = r.cards.isNotEmpty() || r.options.isNotEmpty()
        if (hasButtons) FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            r.cards.filter { it.lat != null }.forEach { c -> SmallBtn(tr("Show on map", "להראות במפה")) { onShow(c) } }
            r.cards.filter { it.start != null }.forEach { c -> SmallBtn(tr("Add to Google Calendar", "הוספה ליומן")) { addToCalendar(ctx, c) } }
            r.options.forEach { o -> SmallBtn(o, primary = true) { onSay(o) } }
        }
    }
}

@Composable
private fun SmallBtn(t: String, primary: Boolean = false, onClick: () -> Unit) {
    Text(t, color = if (primary) Color.White else Ui.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(if (primary) Ui.accent else Color.White)
            .border(1.dp, if (primary) Ui.accent else Ui.line, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp))
}

@Composable
private fun LangChip(label: String, on: Boolean, onClick: () -> Unit) {
    Box(Modifier.height(40.dp).clip(RoundedCornerShape(20.dp)).background(if (on) Ui.accent else Color.White)
        .border(1.dp, if (on) Ui.accent else Ui.line, RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else Ui.ink)
    }
}
