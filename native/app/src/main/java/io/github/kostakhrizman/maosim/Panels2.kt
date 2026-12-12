package io.github.kostakhrizman.maosim

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

const val RESULTS_LOW = 74f     // just the title showing
const val RESULTS_MID = 220f

/**
 * The results panel (date picked / search). Drag it with a finger: down to a small strip, up to most of the screen.
 * Pulling the list down when it's at the top shrinks the panel; pushing it up grows the panel first.
 */
@Composable
fun ResultsPanel(st: AppState, onPick: (Event) -> Unit) {
    val items = st.visible()
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val high = (maxHeight.value * 0.68f).coerceAtLeast(RESULTS_MID + 80)
        val stops = listOf(RESULTS_LOW, RESULTS_MID, high)
        val anim = remember { Animatable(st.resultsH) }
        fun move(dyPx: Float): Float {           // returns how much was used, in px
            val before = st.resultsH
            st.resultsH = (before - dyPx / density.density).coerceIn(RESULTS_LOW, high)
            return (before - st.resultsH) * density.density
        }
        fun settle(velocity: Float) {
            val h = st.resultsH
            val target = when {
                velocity < -800 -> stops.firstOrNull { it > h + 1 } ?: high          // flung up
                velocity > 800 -> stops.lastOrNull { it < h - 1 } ?: RESULTS_LOW     // flung down
                else -> stops.minBy { kotlin.math.abs(it - h) }
            }
            scope.launch { anim.snapTo(h); anim.animateTo(target, tween(220)) { st.resultsH = value } }
        }
        val conn = remember(high) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                    if (available.y < 0 && st.resultsH < high) Offset(0f, -move(available.y).let { -it }) else Offset.Zero
                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
                    if (available.y > 0 && source == NestedScrollSource.UserInput) Offset(0f, -move(available.y).let { -it }) else Offset.Zero
                override suspend fun onPreFling(available: Velocity): Velocity { settle(available.y); return Velocity.Zero }
            }
        }
        val navH = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
        Surface(
            Modifier.fillMaxWidth().height(st.resultsH.dp + navH).nestedScroll(conn)
                .draggable(rememberDraggableState { move(it) }, Orientation.Vertical, onDragStopped = { settle(it) }),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp), color = Color.White, shadowElevation = 12.dp,
        ) {
            Column {
                Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) { Box(Modifier.size(38.dp, 4.dp).background(Ui.line, CircleShape)) }
                val title = st.a?.let { a ->
                    if (st.b != null) dateText(st.day(a)) + " – " + dateText(st.day(st.b!!)) else dateText(st.day(a))
                } ?: st.near?.let { if (it.me) tr("Near you", "קרוב אליך") else tr("Near ", "ליד ") + it.label.substringBefore(",") } ?: tr("Search", "חיפוש")
                Text("$title · ${items.size} " + if (items.size == 1) tr("thing", "פריט") else tr("things", "פריטים"), Modifier.padding(start = 18.dp, top = 6.dp, bottom = 4.dp),
                    fontSize = 13.sp, color = Ui.muted, fontWeight = FontWeight.SemiBold)
                LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(bottom = 8.dp)) {
                    if (items.isEmpty()) item { Text(tr("Nothing here yet. Tap + to add something.", "אין כאן עדיין כלום. לחצו + כדי להוסיף."), Modifier.padding(18.dp), color = Ui.muted, fontSize = 14.sp) }
                    items(items, key = { it.id }) { e -> EventRow(e, st.km(e)) { onPick(e) } }
                    item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
                }
            }
        }
    }
}

/** Every window slides up from the bottom; drag it down (or tap outside) to close it. */
@Composable
fun Sheet(visible: Boolean, onClose: () -> Unit, tall: Boolean = false, keyboard: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val drag = remember { Animatable(0f) }
    LaunchedEffect(visible) { if (visible) drag.snapTo(0f) }
    fun by(dy: Float): Float { val before = drag.value; scope.launch { drag.snapTo((before + dy).coerceAtLeast(0f)) }; return (before + dy).coerceAtLeast(0f) - before }
    fun settle(v: Float) = scope.launch {
        if (drag.value > 110 * density || v > 1200) onClose() else drag.animateTo(0f, tween(180))
    }
    val conn = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                if (available.y < 0 && drag.value > 0) Offset(0f, by(available.y)) else Offset.Zero
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
                if (available.y > 0 && source == NestedScrollSource.UserInput) Offset(0f, by(available.y)) else Offset.Zero
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (drag.value > 0) { settle(available.y); return available }
                return Velocity.Zero
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(visible, enter = fadeIn(tween(250)), exit = fadeOut(tween(250))) {
            Box(Modifier.fillMaxSize().background(Color(0x33000000)).clickable(remember { MutableInteractionSource() }, null, onClick = onClose))
        }
        AnimatedVisibility(
            visible, modifier = Modifier.align(Alignment.BottomCenter).then(if (keyboard) Modifier.imePadding() else Modifier),
            enter = slideInVertically(tween(320)) { it }, exit = slideOutVertically(tween(280)) { it },
        ) {
            Surface(
                Modifier.fillMaxWidth().then(if (tall) Modifier.statusBarsPadding().padding(top = 40.dp).fillMaxSize() else Modifier)
                    .offset { IntOffset(0, drag.value.roundToInt()) }
                    .nestedScroll(conn)
                    .draggable(rememberDraggableState { by(it) }, Orientation.Vertical, onDragStopped = { settle(it) }),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), color = Color.White, shadowElevation = 16.dp,
            ) {
                Column(Modifier.navigationBarsPadding()) {
                    Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), contentAlignment = Alignment.Center) { Box(Modifier.size(38.dp, 4.dp).background(Ui.line, CircleShape)) }
                    content()
                }
            }
        }
    }
}

/** Categories as small tiles: tap to show / hide that kind of pin. */
@Composable
fun CategoryTiles(st: AppState) {
    val all = st.cats.size == CATEGORIES.size
    Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Categories", "קטגוריות"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ui.ink, modifier = Modifier.weight(1f))
            Text(if (all) tr("Clear", "ניקוי") else tr("Select all", "בחירת הכל"), color = Ui.accent, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { st.cats = if (all) emptySet() else CATEGORIES.keys.toSet(); st.save() }.padding(8.dp))
        }
        CATEGORIES.entries.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (k, c) ->
                    val on = k in st.cats
                    val n = st.countIn(k)
                    Box(Modifier.weight(1f).aspectRatio(0.92f)) {
                        Column(
                            Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                                .background(if (on) Color.White else Ui.field)
                                .border(if (on) 2.dp else 1.dp, if (on) Ui.accent else Ui.line, RoundedCornerShape(16.dp))
                                .clickable { st.cats = if (on) st.cats - k else st.cats + k; st.save() }
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                        ) {
                            Box(Modifier.alpha(if (on) 1f else 0.45f)) { IconDot(k, 34.dp) }
                            Text(c.label.substringBefore(" &"), fontSize = 11.5.sp, lineHeight = 13.sp, textAlign = TextAlign.Center, maxLines = 2,
                                overflow = TextOverflow.Ellipsis, color = if (on) Ui.ink else Ui.muted, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 5.dp))
                        }
                        if (n > 0) Box(Modifier.align(Alignment.TopEnd).padding(5.dp).size(17.dp).background(if (on) Ui.accent else Ui.muted, CircleShape), contentAlignment = Alignment.Center) {
                            Text("$n", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
