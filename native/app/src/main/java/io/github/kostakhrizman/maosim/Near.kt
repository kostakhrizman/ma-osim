package io.github.kostakhrizman.maosim

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** "Near me" / "near a place": the center of a search and how far around it (km). */
data class Near(val label: String, val lat: Double, val lng: Double, val me: Boolean = false)

val RADII = listOf(5, 10, 25, 50)

fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val r = Math.toRadians(1.0)
    val h = sin((lat2 - lat1) * r / 2).pow(2) + cos(lat1 * r) * cos(lat2 * r) * sin((lng2 - lng1) * r / 2).pow(2)
    return 12742 * asin(sqrt(h))
}

fun zoomFor(km: Int) = when { km <= 5 -> 12.0; km <= 10 -> 11.0; km <= 25 -> 9.8; else -> 8.8 }

/** OpenStreetMap's free address search, limited to Israel. */
object Places {
    suspend fun find(q: String): List<Near> = withContext(Dispatchers.IO) {
        runCatching {
            val r = http("https://nominatim.openstreetmap.org/search?format=json&limit=6&countrycodes=il&q=" +
                java.net.URLEncoder.encode(q, "UTF-8"), headers = mapOf("Accept-Language" to tr("en,he", "he,en")))
            if (r.code != 200) return@runCatching emptyList()
            json.parseToJsonElement(r.body).jsonArray.mapNotNull { el ->
                val o = el.jsonObject
                val lat = o["lat"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: return@mapNotNull null
                val lng = o["lon"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: return@mapNotNull null
                val name = o["display_name"]?.jsonPrimitive?.content ?: q
                Near(name.split(", ").take(3).joinToString(", "), lat, lng)
            }
        }.getOrDefault(emptyList())
    }
}

/** The "Near…" sheet: near me, or type a city / address, and how far. */
@Composable
fun NearPanel(st: AppState, onMe: () -> Unit, onPick: (Near) -> Unit) {
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var found by remember { mutableStateOf<List<Near>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var none by remember { mutableStateOf(false) }
    fun go() {
        val t = text.trim(); if (t.isEmpty() || busy) return
        busy = true; none = false
        scope.launch { found = Places.find(t); none = found.isEmpty(); busy = false }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Search near", "חיפוש לפי מקום"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ui.ink, modifier = Modifier.weight(1f))
            if (st.near != null) Text(tr("Clear", "ניקוי"), color = Ui.accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { st.near = null }.padding(6.dp))
        }
        Spacer(Modifier.height(10.dp))
        NearRow(Icons.Filled.MyLocation, tr("Near me", "קרוב אליי"), st.near?.me == true, onMe)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().height(46.dp).border(1.dp, Color(0xFFDADCE0), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, null, tint = Ui.muted, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f)) {
                if (text.isEmpty()) Text(tr("City or address (Hebrew OK)", "עיר או כתובת"), color = Ui.muted, fontSize = 15.sp)
                BasicTextField(text, { text = it }, singleLine = true, textStyle = TextStyle(fontSize = 15.sp, color = Ui.ink),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { go() }),
                    modifier = Modifier.fillMaxWidth())
            }
            Text(if (busy) "…" else tr("Find", "חיפוש"), color = Ui.accent, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { go() }.padding(6.dp))
        }
        if (none) Text(tr("Nothing found. Try a city name.", "לא נמצא. נסו שם של עיר."), color = Ui.muted, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        found.forEach { p -> NearRow(Icons.Outlined.Place, p.label, st.near?.label == p.label) { onPick(p) } }
        Text(tr("How far", "מרחק"), color = Ui.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RADII.forEach { km ->
                val on = st.radius == km
                Box(Modifier.clip(RoundedCornerShape(18.dp)).background(if (on) Ui.accent else Color(0xFFF1F3F4)).clickable { st.radius = km; st.save() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("$km " + tr("km", "ק״מ"), color = if (on) Color.White else Ui.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun NearRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, on: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp).clip(RoundedCornerShape(12.dp))
        .background(if (on) Ui.accent.copy(alpha = .1f) else Color.Transparent).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Ui.accent, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(10.dp))
        Text(text, color = Ui.ink, fontSize = 15.sp, maxLines = 2)
    }
}
