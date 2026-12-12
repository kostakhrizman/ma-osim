package io.github.kostakhrizman.maosim

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

const val DAYS_AHEAD = 120

/** Everything the screen shows; the web app's `state`. */
class AppState(val prefs: Prefs, initialEvents: List<Event>) {
    var events by mutableStateOf(initialEvents)
    var a by mutableStateOf<Int?>(null)          // picked day (index from today)
    var b by mutableStateOf<Int?>(null)          // end of a picked range
    var q by mutableStateOf("")
    var cats by mutableStateOf(prefs.cats)
    var places by mutableStateOf(prefs.places)
    var past by mutableStateOf(prefs.past)
    var locate by mutableStateOf(prefs.locate)
    var style by mutableStateOf(prefs.style)
    var pin by mutableStateOf(prefs.pin)
    var key by mutableStateOf(prefs.key)
    var gemini by mutableStateOf(prefs.gemini)
    var chat by mutableStateOf<List<ChatMsg>>(emptyList())
    var thinking by mutableStateOf(false)
    var panel by mutableStateOf<String?>(null)   // "detail" | "settings" | "chat" | "menu"
    var detail by mutableStateOf<Event?>(null)
    var draft by mutableStateOf("")
    /** where the phone is (lat to lng), when location is allowed */
    var me by mutableStateOf<Pair<Double, Double>?>(null)
    /** height of the results panel in dp (the user drags it: small / middle / tall) */
    var resultsH by mutableStateOf(RESULTS_MID)
    /** "near me" / near a place, and how many km around it */
    var near by mutableStateOf<Near?>(null)
    var radius by mutableStateOf(prefs.radius)

    val focus get() = a != null || q.isNotBlank() || near != null
    fun km(e: Event): Double? { val n = near ?: return null; return if (e.lat == null || e.lng == null) null else distanceKm(n.lat, n.lng, e.lat, e.lng) }
    private fun nearMatch(e: Event): Boolean = near == null || (km(e)?.let { it <= radius } ?: false)
    fun day(i: Int): LocalDate = today().plusDays(i.toLong())

    private fun dateMatch(e: Event): Boolean {
        val ai = a ?: return true
        val from = day(ai); val to = day(b ?: ai)
        if (e.weekly) return generateSequence(from) { it.plusDays(1) }.takeWhile { it <= to }.take(7).any { e.onDay(it) }
        val s = e.startDate ?: return false           // ongoing places (restaurants…) are there every day: not shown for a picked date
        return s <= to && (e.endDate ?: s) >= from
    }
    private fun textMatch(e: Event): Boolean {
        val t = q.trim(); if (t.isEmpty()) return true
        return listOfNotNull(e.title, e.titleHe, e.venue, e.city, e.description, CATEGORIES[e.cat]?.label)
            .any { it.contains(t, ignoreCase = true) }
    }
    private fun notOver(e: Event): Boolean = past || e.isPlace || e.weekly || (e.endDate?.let { it >= today() } ?: true)
    private fun base(e: Event) = e.cat in cats && (places || !e.isPlace)

    /** what matches the picked date / search */
    fun visible(): List<Event> = events.filter { base(it) && notOver(it) && dateMatch(it) && textMatch(it) && nearMatch(it) }
        .let { l -> if (near != null) l.sortedBy { km(it) ?: 9999.0 } else l.sortedWith(compareBy<Event> { it.isPlace }.thenBy { it.start ?: "" }.thenBy { it.title }) }

    fun pins(): List<PinState> {
        val items = visible(); val hit = items.map { it.id }.toSet()
        if (!focus) return items.map { PinState(it, hit = false, dim = false) }
        return events.filter { base(it) && !it.isPlace && (it.id in hit || notOver(it)) }.map { PinState(it, hit = it.id in hit, dim = it.id !in hit) }
    }
    fun countIn(cat: String) = events.count { it.cat == cat && (places || !it.isPlace) && notOver(it) && dateMatch(it) && textMatch(it) && nearMatch(it) }
    fun hasEventsOn(i: Int): Boolean { val d = day(i); return events.any { e -> (e.weekly && e.onDay(d)) || e.startDate?.let { it <= d && (e.endDate ?: it) >= d } == true } }

    fun tapDay(n: Int) {
        if (n == a || n == b) { a = null; b = null }
        else if (a == null || b != null || n < a!!) { a = n; b = null }
        else b = n
    }
    fun save() {
        prefs.cats = cats; prefs.places = places; prefs.past = past; prefs.locate = locate
        prefs.style = style; prefs.pin = pin; prefs.radius = radius
    }
}

@Composable
fun WhatsNextApp(st: AppState, showMap: Boolean = true) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val control = remember { MapControl() }
    val density = LocalDensity.current

    LaunchedEffect(Unit) { EventsRepo.fetch(ctx)?.let { st.events = it } }

    // my location: a blue dot on the map, and the button that brings the map to it
    var granted by remember { mutableStateOf(hasLocation(ctx)) }
    var flyWhenFound by remember { mutableStateOf(st.locate) }
    val locPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        granted = r.values.any { it }
        if (!granted) toast(ctx, tr("Location is off for What's Next", "המיקום כבוי לאפליקציה"))
    }
    DisposableEffect(granted) {
        if (!granted) return@DisposableEffect onDispose {}
        lastLocation(ctx)?.let { st.me = it }
        val stop = watchLocation(ctx) { st.me = it }
        onDispose { stop() }
    }
    LaunchedEffect(st.me, flyWhenFound) {
        val m = st.me ?: return@LaunchedEffect
        if (flyWhenFound) { flyWhenFound = false; control.flyTo(m.first, m.second, 14.0) }
    }
    LaunchedEffect(st.locate) { if (st.locate && !granted) locPerm.launch(LOCATION_PERMS) }
    fun goToMe() {
        if (!granted) { flyWhenFound = true; locPerm.launch(LOCATION_PERMS); return }
        val m = st.me
        if (m == null) { flyWhenFound = true; toast(ctx, tr("Finding your location…", "מחפש את המיקום שלך…")) } else control.flyTo(m.first, m.second, 14.0, always = true)
    }

    fun show(e: Event) {
        if (e.lat != null && e.lng != null) control.flyTo(e.lat, e.lng, 13.0)
        st.detail = e; st.panel = "detail"
    }

    // searching near somewhere: bring the map to that circle
    LaunchedEffect(st.near, st.radius) { st.near?.let { control.flyTo(it.lat, it.lng, zoomFor(st.radius), always = true) } }
    fun nearMe() {
        val m = st.me
        if (m == null) { goToMe(); toast(ctx, tr("Finding your location… tap Near me again in a moment", "מחפש את המיקום שלך… לחצו שוב על קרוב אליי בעוד רגע")); return }
        st.near = Near("you", m.first, m.second, me = true); st.panel = null
    }

    BackHandler(enabled = st.panel != null || st.a != null || st.q.isNotEmpty() || st.near != null) {
        when {
            st.panel != null -> st.panel = null
            st.q.isNotEmpty() -> st.q = ""
            st.near != null -> st.near = null
            else -> { st.a = null; st.b = null }
        }
    }

    val pinColor = PIN_COLORS.getValue(st.pin).second
    Box(Modifier.fillMaxSize().background(hex(MAP_STYLES.getValue(st.style).land))) {
        if (showMap) EventMap(
            styleKey = st.style + if (Lang.he) "|he" else "|en", pinColor = pinColor, pins = st.pins(), me = st.me, control = control,
            bottomInset = with(density) { (if (st.focus) (st.resultsH + 10).dp else 84.dp).roundToPx() },
            onPin = { id -> st.events.firstOrNull { it.id == id }?.let { show(it) } },
            modifier = Modifier.fillMaxSize(),
        )

        Column(Modifier.fillMaxWidth().statusBarsPadding()) {
            Header(st)
            st.near?.let { n ->
                Row(Modifier.padding(start = 16.dp, top = 8.dp).shadow(3.dp, RoundedCornerShape(16.dp)).background(Color.White, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp)).clickable { st.panel = "near" }.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (n.me) Icons.Filled.MyLocation else Icons.Outlined.Place, null, tint = Ui.accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Within ${st.radius} km of ${if (n.me) "you" else n.label.substringBefore(",")}", "עד ${st.radius} ק״מ ${if (n.me) "ממך" else "מ" + n.label.substringBefore(",")}"), fontSize = 13.sp, color = Ui.ink, fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Outlined.Close, tr("Stop searching near", "ביטול"), tint = Ui.muted, modifier = Modifier.padding(start = 4.dp).size(26.dp).clip(CircleShape).clickable { st.near = null }.padding(5.dp))
                }
            }
            DayStrip(st)
        }

        // results (only when a date is picked or something is searched)
        AnimatedVisibility(
            visible = st.focus, modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(320)) { it }, exit = slideOutVertically(tween(280)) { it },
        ) { ResultsPanel(st) { show(it) } }

        // categories (bottom left) and "+" = AI chat (bottom right)
        val lift by androidx.compose.animation.core.animateDpAsState(if (st.focus) (st.resultsH - 4).dp else 0.dp, tween(if (st.focus) 60 else 320), label = "lift")
        Row(
            Modifier.fillMaxWidth().align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp).offset(y = -lift),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom,
        ) {
            Fab(onClick = { st.panel = if (st.panel == "menu") null else "menu" }, white = true) {
                CategoriesGlyph(); if (st.cats.size < CATEGORIES.size) Badge(st.cats.size)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).shadow(5.dp, CircleShape).background(Color.White, CircleShape).clip(CircleShape).clickable { goToMe() }, contentAlignment = Alignment.Center) {
                    Icon(if (st.me != null) Icons.Filled.MyLocation else Icons.Filled.LocationSearching, tr("My location", "המיקום שלי"), tint = if (st.me != null) Ui.accent else Ui.ink, modifier = Modifier.size(24.dp))
                }
                Fab(onClick = { st.panel = "chat" }, white = false) { Icon(Icons.Filled.Add, tr("Add with AI", "הוספה עם AI"), tint = Color.White, modifier = Modifier.size(30.dp)) }
            }
        }

        Sheet(st.panel == "menu", { st.panel = null }) { CategoryTiles(st) }
        Sheet(st.panel == "near", { st.panel = null }, keyboard = true) { NearPanel(st, onMe = { nearMe() }, onPick = { st.near = it; st.panel = null }) }
        Sheet(st.panel == "detail", { st.panel = null }) { st.detail?.let { e -> DetailCard(e, onDelete = {
            if (st.key.isBlank()) { toast(ctx, tr("Add the GitHub key in Settings first", "קודם הוסיפו את מפתח GitHub בהגדרות")); return@DetailCard }
            st.panel = null; toast(ctx, tr("Deleting…", "מוחק…"))
            scope.launch {
                runCatching { RepoEvents.apply(st.key, emptyList(), listOf(e.id)) }
                    .onSuccess { list -> st.events = list.filter { it.lat != null && it.lng != null }; EventsRepo.store(ctx, list); toast(ctx, tr("Deleted", "נמחק")) }
                    .onFailure { toast(ctx, it.message ?: tr("Couldn't delete", "המחיקה נכשלה")) }
            }
        }) } }
        Sheet(st.panel == "settings", { st.panel = null }, tall = true) { SettingsPanel(st, onRefresh = {
            scope.launch { EventsRepo.fetch(ctx)?.let { st.events = it; toast(ctx, tr("Events updated", "האירועים עודכנו")) } ?: toast(ctx, tr("Couldn't reach the site", "אין חיבור לאתר")) }
        }) }
        Sheet(st.panel == "chat", { st.panel = null }, tall = true, keyboard = true) {
            ChatPanel(st, onShow = { card ->
                st.panel = null
                show(st.events.firstOrNull { it.id == card.id } ?: card)
            })
        }
    }
}

fun toast(c: Context, s: String) = android.widget.Toast.makeText(c, s, android.widget.Toast.LENGTH_SHORT).show()

val LOCATION_PERMS = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

fun hasLocation(c: Context) = LOCATION_PERMS.any { ContextCompat.checkSelfPermission(c, it) == PackageManager.PERMISSION_GRANTED }

@SuppressLint("MissingPermission")
private fun lastLocation(c: Context): Pair<Double, Double>? = runCatching {
    val lm = c.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    lm.getProviders(true).mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }?.let { it.latitude to it.longitude }
}.getOrNull()

/** Location updates while the app is open (GPS and network); returns a function that stops them. */
@SuppressLint("MissingPermission")
private fun watchLocation(c: Context, on: (Pair<Double, Double>) -> Unit): () -> Unit {
    val lm = c.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val l = android.location.LocationListener { on(it.latitude to it.longitude) }
    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
    providers.forEach { runCatching { lm.requestLocationUpdates(it, 5000L, 10f, l, android.os.Looper.getMainLooper()) } }
    return { runCatching { lm.removeUpdates(l) } }
}

// ---------------------------------------------------------------- header + days

@Composable
private fun Header(st: AppState) {
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 10.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(buildAnnotatedString {
            append("What’s "); withStyle(SpanStyle(color = Ui.accent)) { append("Next") }
        }, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Ui.ink)
        Spacer(Modifier.width(12.dp))
        Row(
            Modifier.weight(1f).height(40.dp).shadow(3.dp, RoundedCornerShape(20.dp)).background(Color.White, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Search, null, tint = Ui.muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Box(Modifier.weight(1f)) {
                if (st.q.isEmpty()) Text(tr("Search", "חיפוש"), color = Ui.muted, fontSize = 15.sp)
                BasicTextField(st.q, { st.q = it }, singleLine = true, textStyle = TextStyle(fontSize = 15.sp, color = Ui.ink), modifier = Modifier.fillMaxWidth())
            }
            if (st.q.isNotEmpty()) Icon(Icons.Outlined.Close, tr("Clear", "ניקוי"), tint = Ui.muted, modifier = Modifier.size(18.dp).clickable { st.q = "" })
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Outlined.Place, tr("Search near", "חיפוש לפי מקום"), tint = if (st.near != null) Ui.accent else Ui.muted,
                modifier = Modifier.size(30.dp).clip(CircleShape).clickable { st.panel = "near" }.padding(5.dp))
        }
        Spacer(Modifier.width(4.dp))
        Box(Modifier.size(44.dp).clip(CircleShape).clickable { st.panel = "settings" }, contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Settings, tr("Settings", "הגדרות"), tint = Ui.ink, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun DayStrip(st: AppState) {
    val wd = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH); val mo = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)
    LazyRow(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(DAYS_AHEAD) { i ->
            val d = st.day(i)
            val sel = st.a != null && (i == st.a || i == (st.b ?: st.a))
            val inRange = st.a != null && st.b != null && i > st.a!! && i < st.b!!
            Column(
                Modifier.width(58.dp).height(84.dp).shadow(3.dp, RoundedCornerShape(18.dp))
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .then(if (sel) Modifier.border(2.dp, Ui.accent, RoundedCornerShape(18.dp)) else if (inRange) Modifier.border(1.dp, Ui.accent.copy(alpha = .45f), RoundedCornerShape(18.dp)) else Modifier)
                    .clip(RoundedCornerShape(18.dp)).clickable { st.tapDay(i) },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                Text(if (i == 0) tr("Today", "היום") else dayName(d), fontSize = 11.sp, color = Ui.dayMuted, fontWeight = FontWeight.SemiBold)
                Text(d.dayOfMonth.toString(), fontSize = 22.sp, color = Ui.dayText, fontWeight = FontWeight.Bold)
                Text(monthName(d), fontSize = 11.sp, color = Ui.dayMuted)
                Box(Modifier.padding(top = 3.dp).size(5.dp).background(if (st.hasEventsOn(i)) Ui.accent else Color.Transparent, CircleShape))
            }
        }
    }
}

// ---------------------------------------------------------------- results panel

@Composable
fun EventRow(e: Event, km: Double? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconDot(e.cat, 34.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(e.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ui.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOfNotNull(if (e.isPlace) tr("Ongoing", "פתוח תמיד") else whenText(e), e.city, km?.let { if (it < 1) "${(it * 1000).toInt()} " + tr("m", "מ׳") else "%.1f ".format(it) + tr("km", "ק״מ") }).joinToString(" · "), fontSize = 13.sp, color = Ui.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun IconDot(cat: String, size: androidx.compose.ui.unit.Dp) {
    Box(Modifier.size(size).background(Ui.accentSoft, CircleShape), contentAlignment = Alignment.Center) { CatIcon(cat, size * 0.5f, Ui.accent) }
}

// ---------------------------------------------------------------- buttons + sheets

@Composable
private fun Fab(onClick: () -> Unit, white: Boolean, content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier.size(58.dp).shadow(6.dp, CircleShape).background(if (white) Color.White else Ui.accent, CircleShape).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center, content = content,
    )
}

@Composable
private fun CategoriesGlyph() {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(2) { Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) { repeat(2) { Box(Modifier.size(9.dp).background(Ui.ink, RoundedCornerShape(3.dp))) } } }
    }
}

@Composable
private fun BoxScope.Badge(n: Int) {
    Box(Modifier.align(Alignment.TopEnd).offset(x = (-4).dp, y = 4.dp).size(18.dp).background(Ui.accent, CircleShape), contentAlignment = Alignment.Center) {
        Text("$n", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ActionButton(text: String, modifier: Modifier = Modifier, primary: Boolean = false, icon: ImageVector? = null, onClick: () -> Unit) {
    Row(
        modifier.height(46.dp).clip(RoundedCornerShape(14.dp))
            .background(if (primary) Ui.accent else Color.White)
            .then(if (primary) Modifier else Modifier.border(BorderStroke(1.dp, Ui.line), RoundedCornerShape(14.dp)))
            .clickable(onClick = onClick).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let { Icon(it, null, tint = if (primary) Color.White else Ui.ink, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, color = if (primary) Color.White else Ui.ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}
