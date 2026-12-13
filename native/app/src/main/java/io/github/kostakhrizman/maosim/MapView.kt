package io.github.kostakhrizman.maosim

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

/** One pin as the map should show it now. */
data class PinState(val e: Event, val hit: Boolean, val dim: Boolean)

/** What the map screen can ask the map to do. */
class MapControl {
    internal var map: MapLibreMap? = null
    fun flyTo(lat: Double, lng: Double, zoom: Double = 12.5, always: Boolean = false) {
        val z = if (always) zoom else maxOf(zoom, map?.cameraPosition?.zoom ?: 0.0)
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), z), 700)
    }
}

/** The style: OpenFreeMap vector tiles drawn in our palette. No boundary, place-name or POI layers at all. */
fun styleJson(c: Context, p: MapPalette): String {
    fun fill(id: String, layer: String, color: String, filter: JSONArray? = null, minzoom: Double? = null) = JSONObject().apply {
        put("id", id); put("type", "fill"); put("source", "omt"); put("source-layer", layer)
        filter?.let { put("filter", it) }; minzoom?.let { put("minzoom", it) }
        put("paint", JSONObject().put("fill-color", color))
    }
    fun widths(vararg zw: Double) = JSONArray().apply { put("interpolate"); put(JSONArray().put("linear")); put(JSONArray().put("zoom")); zw.forEach { put(it) } }
    fun line(id: String, classes: List<String>, color: String, w: JSONArray, minzoom: Double? = null, dash: Boolean = false) = JSONObject().apply {
        put("id", id); put("type", "line"); put("source", "omt"); put("source-layer", "transportation")
        put("filter", JSONArray().put("match").put(JSONArray().put("get").put("class")).put(JSONArray(classes)).put(true).put(false))
        minzoom?.let { put("minzoom", it) }
        put("layout", JSONObject().put("line-cap", "round").put("line-join", "round"))
        put("paint", JSONObject().put("line-color", color).put("line-width", w).apply { if (dash) put("line-dasharray", JSONArray().put(3).put(3)) })
    }
    fun cls(vararg v: String) = JSONArray().put("match").put(JSONArray().put("get").put("class")).put(JSONArray(v.toList())).put(true).put(false)
    fun cityLayer(tier: Int, minzoom: Double?, size: Double) = JSONObject().apply {
        put("id", "city$tier"); put("type", "symbol"); put("source", "cities")
        put("filter", JSONArray().put("==").put(JSONArray().put("get").put("t")).put(tier))
        minzoom?.let { put("minzoom", it) }
        put("layout", JSONObject().put("text-field", JSONArray().put("get").put("n")).put("text-font", JSONArray().put("Noto Sans Regular"))
            .put("text-size", size).put("text-allow-overlap", false))
        put("paint", JSONObject().put("text-color", p.lc).put("text-halo-color", p.lh).put("text-halo-width", 1.6).put("text-opacity", if (tier == 0) 0.85 else 1.0))
    }
    val mask = runCatching { c.assets.open("others.geojson").bufferedReader().readText() }.getOrDefault("""{"type":"FeatureCollection","features":[]}""")
    val cities = JSONObject().put("type", "FeatureCollection").put("features", JSONArray().apply {
        CITIES.forEach { (n, ll, t) ->
            put(JSONObject().put("type", "Feature").put("properties", JSONObject().put("n", cityName(n)).put("t", t))
                .put("geometry", JSONObject().put("type", "Point").put("coordinates", JSONArray().put(ll.second).put(ll.first))))
        }
    })
    val layers = JSONArray().apply {
        put(JSONObject().put("id", "land").put("type", "background").put("paint", JSONObject().put("background-color", p.land)))
        put(fill("wood", "landcover", p.wood, cls("wood", "forest")))
        put(fill("grass", "landcover", p.grass, cls("grass")))
        put(fill("residential", "landuse", p.res, cls("residential")))
        put(fill("park", "park", p.wood))
        // water above the green: marine nature reserves lie in the sea and showed as green squares on it
        put(fill("water", "water", p.water))
        put(fill("building", "building", p.bld, minzoom = 13.0))
        put(JSONObject().put("id", "waterway").put("type", "line").put("source", "omt").put("source-layer", "waterway")
            .put("paint", JSONObject().put("line-color", p.water).put("line-width", 1)))
        put(line("rail", listOf("rail"), p.rail, widths(9.0, 0.6, 14.0, 1.2), 9.0, dash = true))
        put(line("minor", listOf("minor", "service"), p.minor, widths(12.0, 0.6, 16.0, 5.0), 12.0))
        put(line("secondary", listOf("secondary", "tertiary"), p.sec, widths(9.0, 0.6, 14.0, 3.0), 9.0))
        put(line("primary", listOf("trunk", "primary"), p.pr, widths(6.0, 0.5, 10.0, 1.5, 14.0, 4.5)))
        put(line("motorway", listOf("motorway"), p.mw, widths(6.0, 0.8, 10.0, 2.2, 14.0, 5.5)))
        // neighbouring countries in gray, above the streets (Judea & Samaria are part of the land, never masked)
        put(JSONObject().put("id", "mask").put("type", "fill").put("source", "mask")
            .put("paint", JSONObject().put("fill-color", p.mask).put("fill-outline-color", p.mask)))
        put(cityLayer(0, 9.5, 11.5)); put(cityLayer(1, 8.0, 12.5)); put(cityLayer(2, null, 13.5))
        put(JSONObject().put("id", "pins").put("type", "symbol").put("source", "pins")
            .put("layout", JSONObject().put("icon-image", JSONArray().put("get").put("icon")).put("icon-anchor", "bottom")
                // smaller when zoomed out, full size from street level
                .put("icon-size", JSONArray("[\"interpolate\",[\"linear\"],[\"zoom\"],6,0.4,9,0.6,12,0.85,14,1]"))
                .put("icon-allow-overlap", true).put("icon-ignore-placement", true)
                .put("symbol-sort-key", JSONArray().put("get").put("z")))
            .put("paint", JSONObject().put("icon-opacity", JSONArray().put("get").put("op"))))
        // my location: soft halo + blue dot with a white ring
        put(JSONObject().put("id", "me-halo").put("type", "circle").put("source", "me")
            .put("paint", JSONObject().put("circle-radius", 18).put("circle-color", "#1a6fe0").put("circle-opacity", 0.16)))
        put(JSONObject().put("id", "me-dot").put("type", "circle").put("source", "me")
            .put("paint", JSONObject().put("circle-radius", 7).put("circle-color", "#1a6fe0").put("circle-stroke-color", "#ffffff").put("circle-stroke-width", 2.5)))
    }
    return JSONObject().apply {
        put("version", 8)
        put("glyphs", "https://tiles.openfreemap.org/fonts/{fontstack}/{range}.pbf")
        put("sources", JSONObject()
            .put("omt", JSONObject().put("type", "vector").put("url", "https://tiles.openfreemap.org/planet"))
            .put("mask", JSONObject().put("type", "geojson").put("data", JSONObject(mask)))
            .put("cities", JSONObject().put("type", "geojson").put("data", cities))
            .put("me", JSONObject().put("type", "geojson").put("data", JSONObject().put("type", "FeatureCollection").put("features", JSONArray())))
            .put("pins", JSONObject().put("type", "geojson").put("data", JSONObject().put("type", "FeatureCollection").put("features", JSONArray()))))
        put("layers", layers)
    }.toString()
}

@Composable
fun EventMap(
    styleKey: String, pinColor: Long, pins: List<PinState>, me: Pair<Double, Double>?, control: MapControl,
    bottomInset: Int, onPin: (String) -> Unit, modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    val density = LocalDensity.current.density
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val view = remember {
        MapLibre.getInstance(ctx)
        MapView(ctx).apply { onCreate(Bundle()) }
    }
    val holder = remember { arrayOfNulls<Any>(3) } // [loaded style key, pin color, Style]

    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, ev ->
            when (ev) {
                Lifecycle.Event.ON_START -> view.onStart()
                Lifecycle.Event.ON_RESUME -> view.onResume()
                Lifecycle.Event.ON_PAUSE -> view.onPause()
                Lifecycle.Event.ON_STOP -> view.onStop()
                Lifecycle.Event.ON_DESTROY -> view.onDestroy()
                else -> {}
            }
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }

    fun addImages(style: Style, color: Long) {
        CATEGORIES.keys.forEach { k ->
            for (place in listOf(false, true)) for (hit in listOf(false, true))
                style.addImage(PinArt.name(k, place, hit), PinArt.bitmap(density, k, place, hit, color.toInt()))
        }
    }
    fun setPins(style: Style, list: List<PinState>) {
        val fc = FeatureCollection.fromFeatures(list.map { s ->
            Feature.fromGeometry(Point.fromLngLat(s.e.lng!!, s.e.lat!!)).apply {
                addStringProperty("id", s.e.id)
                addStringProperty("icon", PinArt.name(s.e.cat, s.e.isPlace, s.hit))
                addNumberProperty("op", if (s.dim) 0.28 else 1.0)
                addNumberProperty("z", if (s.hit) 2 else if (s.dim) 0 else 1)
            }
        })
        style.getSourceAs<GeoJsonSource>("pins")?.setGeoJson(fc)
    }
    fun setMe(style: Style, m: Pair<Double, Double>?) {
        style.getSourceAs<GeoJsonSource>("me")?.setGeoJson(FeatureCollection.fromFeatures(
            listOfNotNull(m?.let { Feature.fromGeometry(Point.fromLngLat(it.second, it.first)) })))
    }

    LaunchedEffect(Unit) {
        view.getMapAsync { map ->
            control.map = map
            map.uiSettings.apply {
                isRotateGesturesEnabled = false; isTiltGesturesEnabled = false; isCompassEnabled = false
                isLogoEnabled = false
                attributionGravity = Gravity.BOTTOM or Gravity.END
            }
            map.setMinZoomPreference(6.0); map.setMaxZoomPreference(18.0)
            map.setLatLngBoundsForCameraTarget(LatLngBounds.Builder().include(LatLng(34.5, 37.5)).include(LatLng(28.5, 32.5)).build())
            map.cameraPosition = CameraPosition.Builder().target(LatLng(31.86, 35.02)).zoom(9.0).build()
            map.addOnMapClickListener { ll ->
                val pt = map.projection.toScreenLocation(ll)
                val f = map.queryRenderedFeatures(android.graphics.RectF(pt.x - 24, pt.y - 40, pt.x + 24, pt.y + 8), "pins").firstOrNull()
                f?.getStringProperty("id")?.let { onPin(it); true } ?: false
            }
        }
    }

    // style (map look) changes: reload the whole style; pin color changes: redraw the pin pictures only
    LaunchedEffect(styleKey, pinColor, pins) {
        view.getMapAsync { map ->
            val loadedKey = holder[0] as String?; val loadedColor = holder[1] as Long?; val st = holder[2] as Style?
            if (loadedKey != styleKey || st == null) {
                map.setStyle(Style.Builder().fromJson(styleJson(ctx, MAP_STYLES.getValue(styleKey.substringBefore("|"))))) { style ->
                    holder[0] = styleKey; holder[1] = pinColor; holder[2] = style
                    addImages(style, pinColor); setPins(style, pins); setMe(style, me)
                }
            } else {
                if (loadedColor != pinColor) { addImages(st, pinColor); holder[1] = pinColor }
                setPins(st, pins)
            }
        }
    }
    LaunchedEffect(me) { view.getMapAsync { (holder[2] as Style?)?.let { setMe(it, me) } } }
    LaunchedEffect(bottomInset) {
        view.getMapAsync { map -> map.uiSettings.setAttributionMargins(0, 0, (8 * density).toInt(), bottomInset + (4 * density).toInt()) }
    }

    AndroidView(factory = { view }, modifier = modifier)
}
