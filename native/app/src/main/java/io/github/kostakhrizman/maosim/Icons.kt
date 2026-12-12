package io.github.kostakhrizman.maosim

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.PathParser

/** One line icon per category, 24x24 stroke paths (same as icons.js on the site). Circles written as two arcs. */
private fun circle(cx: Float, cy: Float, r: Float) = "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0"

val ICON_PATHS: Map<String, String> = mapOf(
    "food" to "M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2M7 2v20M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3Zm0 0v7",
    "music" to "M9 18V5l12-2v13" + circle(6f, 18f, 3f) + circle(18f, 16f, 3f),
    "theater" to "M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2ZM13 5v2M13 17v2M13 11v2",
    "art" to "M12 22a10 10 0 1 1 10-10c0 2.8-2.2 4-4 4h-2a2 2 0 0 0-1.5 3.3A1.7 1.7 0 0 1 12 22Z" + circle(7.5f, 10.5f, 1f) + circle(10.5f, 6.5f, 1f) + circle(15.5f, 7.5f, 1f),
    "nature" to "m8 3 4 8 5-5 5 15H2L8 3z",
    "family" to "M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z",
    "nightlife" to "M8 22h8M12 11v11m7-19-7 8-7-8Z",
    "sport" to circle(12f, 12f, 10f) + "M4.9 4.9c4 4 10.2 4 14.2 0M4.9 19.1c4-4 10.2-4 14.2 0",
    "festival" to "M3.5 21 14 3M20.5 21 10 3M15.5 21 12 15l-3.5 6M2 21h20",
    "lecture" to "M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3ZM19 10v2a7 7 0 0 1-14 0v-2M12 19v3",
    "tour" to circle(12f, 12f, 10f) + "m16.24 7.76-1.8 5.41a2 2 0 0 1-1.27 1.27L7.76 16.24l1.8-5.41a2 2 0 0 1 1.27-1.27z",
    "other" to "M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z",
)

private val pathCache = HashMap<String, Path>()
fun iconPath(k: String): Path = pathCache.getOrPut(k) { PathParser.createPathFromPathData(ICON_PATHS[k] ?: ICON_PATHS.getValue("other")) }

/** A category icon in Compose (line drawing, like the site). */
@Composable
fun CatIcon(k: String, size: Dp, color: Color, modifier: Modifier = Modifier) {
    val p = remember(k) { iconPath(k).asComposePath() }
    ComposeCanvas(modifier.size(size)) {
        val s = this.size.minDimension / 24f
        scale(s, s, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(p, color, style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/**
 * Map pin pictures: a teardrop (events) or rounded square (ongoing places) in the pin color with a white icon.
 * "hit" = on the picked date: a little bigger, with a blue ring.
 */
object PinArt {
    const val ACCENT = 0xFF1A6FE0.toInt()

    fun bitmap(density: Float, k: String, place: Boolean, hit: Boolean, color: Int): Bitmap {
        val scale = if (hit) 1.18f else 1f
        val body = 32f * density * scale                  // pin size
        val pad = 6f * density                            // room for ring + shadow
        val w = (body + 2 * pad).toInt(); val h = (body * (if (place) 1f else 1.08f) + 2 * pad).toInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val shape = Path()
        val cx = w / 2f
        val r = body / 2f
        if (place) {
            val s = body * 0.94f
            shape.addRoundRect(RectF(cx - s / 2, pad, cx + s / 2, pad + s), 9f * density * scale, 9f * density * scale, Path.Direction.CW)
        } else {
            // circle on top, point at the bottom (the classic pin)
            val cy = pad + r
            val tipY = h - pad
            shape.addCircle(cx, cy, r, Path.Direction.CW)
            val tri = Path().apply {
                moveTo(cx - r * 0.72f, cy + r * 0.69f); lineTo(cx, tipY); lineTo(cx + r * 0.72f, cy + r * 0.69f); close()
            }
            shape.op(tri, Path.Op.UNION)
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL; setShadowLayer(3f * density, 0f, 1.5f * density, 0x55000000) }
        if (hit) c.drawPath(shape, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = ACCENT; style = Paint.Style.STROKE; strokeWidth = 8f * density })
        c.drawPath(shape, fill)
        c.drawPath(shape, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * density })
        // the icon, white, centered in the round part
        val iconSize = 15f * density * scale
        val icy = if (place) pad + body * 0.47f else pad + r
        val m = Matrix().apply { setScale(iconSize / 24f, iconSize / 24f); postTranslate(cx - iconSize / 2, icy - iconSize / 2) }
        val ip = Path(iconPath(k)).apply { transform(m) }
        c.drawPath(ip, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.2f * iconSize / 24f
            strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        })
        return bmp
    }

    fun name(k: String, place: Boolean, hit: Boolean) = (if (place) "place-" else "pin-") + k + (if (hit) "-hit" else "")
}
