// ---------- config ----------
const REPO = "kostakhrizman/ma-osim";   // "+" saves links as issues here (the inbox)
const CATEGORIES = {
  food:      { label: "Food & drink",        color: "#e0a21b" },
  music:     { label: "Music",               color: "#d6456d" },
  theater:   { label: "Theater & comedy",    color: "#8a5cd6" },
  art:       { label: "Art & museums",       color: "#2f8fd6" },
  nature:    { label: "Nature & hikes",      color: "#2fa35a" },
  family:    { label: "Kids & family",       color: "#ef7a32" },
  nightlife: { label: "Nightlife",           color: "#b23ab2" },
  sport:     { label: "Sport",               color: "#17a69a" },
  festival:  { label: "Festivals & markets", color: "#c9a300" },
  lecture:   { label: "Talks & workshops",   color: "#5468d4" },
  tour:      { label: "Tours & trips",       color: "#a0703f" },
  other:     { label: "Other",               color: "#7d8a90" }
};
const DAYS_AHEAD = 120;

// City labels drawn by the app (tiles have no labels). tier 2 = always, 1 = zoom >= 9, 0 = zoom >= 10.5
const CITIES = [
  ["Jerusalem", 31.778, 35.225, 2], ["Tel Aviv", 32.08, 34.78, 2], ["Haifa", 32.794, 34.99, 2],
  ["Be'er Sheva", 31.252, 34.791, 2], ["Eilat", 29.557, 34.952, 2], ["Tiberias", 32.795, 35.531, 2],
  ["Ariel", 32.105, 35.17, 2], ["Hebron", 31.53, 35.095, 2], ["Mitzpe Ramon", 30.61, 34.80, 2],
  ["Katzrin", 32.99, 35.69, 2], ["Kiryat Shmona", 33.207, 35.57, 2],
  ["Shechem", 32.22, 35.26, 1], ["Ma'ale Adumim", 31.777, 35.30, 1], ["Safed", 32.965, 35.496, 1],
  ["Netanya", 32.33, 34.86, 1], ["Ashdod", 31.80, 34.65, 1], ["Nazareth", 32.70, 35.30, 1],
  ["Jericho", 31.86, 35.46, 1], ["Ashkelon", 31.67, 34.57, 1], ["Modi'in", 31.90, 35.01, 1],
  ["Afula", 32.61, 35.29, 1], ["Akko", 32.93, 35.08, 1], ["Dimona", 31.07, 35.03, 1],
  ["Arad", 31.26, 35.21, 1], ["Ein Gedi", 31.46, 35.39, 1], ["Beit She'an", 32.50, 35.50, 1],
  ["Gush Etzion", 31.655, 35.12, 1], ["Beit Shemesh", 31.75, 34.99, 1], ["Shiloh", 32.053, 35.29, 1],
  ["Nahariya", 33.01, 35.10, 0], ["Herzliya", 32.165, 34.84, 0], ["Rehovot", 31.89, 34.81, 0],
  ["Efrat", 31.653, 35.153, 0], ["Kiryat Arba", 31.535, 35.125, 0], ["Beit El", 31.94, 35.22, 0],
  ["Kedumim", 32.21, 35.16, 0], ["Karnei Shomron", 32.17, 35.10, 0], ["Ma'ale Efraim", 32.08, 35.40, 0],
  ["Zichron Ya'akov", 32.57, 34.95, 0], ["Caesarea", 32.50, 34.90, 0], ["Rosh Pina", 32.97, 35.54, 0],
  ["Yeruham", 30.99, 34.93, 0], ["Ofakim", 31.31, 34.62, 0], ["Sderot", 31.525, 34.595, 0],
  ["Kfar Saba", 32.175, 34.907, 0], ["Petah Tikva", 32.09, 34.885, 0], ["Rishon LeZion", 31.96, 34.80, 0],
  ["Hadera", 32.44, 34.92, 0], ["Yad HaShmona", 31.797, 35.094, 0]
];

// ---------- helpers ----------
const $ = id => document.getElementById(id);
const pad = n => String(n).padStart(2, "0");
const iso = d => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
const TODAY = new Date(); TODAY.setHours(0, 0, 0, 0);
const dayAt = n => { const d = new Date(TODAY); d.setDate(d.getDate() + n); return d; };
const fmt = s => new Date(s + "T00:00").toLocaleDateString("en-GB", { weekday: "short", day: "numeric", month: "short" });
const whenText = e => !e.start ? "Ongoing" : (!e.end || e.end === e.start) ? fmt(e.start) : `${fmt(e.start)} – ${fmt(e.end)}`;
const todayIso = iso(TODAY);
const esc = s => String(s ?? "").replace(/[&<>"]/g, ch => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[ch]));
const KEYS = Object.keys(CATEGORIES);
const catOf = e => CATEGORIES[e.category] ? e.category : "other";

// ---------- state ----------
const state = { a: null, b: null, cats: new Set(KEYS), places: true, past: false, locate: false, style: "white", pin: "graphite", q: "" };
try {
  const s = JSON.parse(localStorage.getItem("ma-osim") || "null");
  if (s) {
    state.cats = new Set((s.cats || KEYS).filter(k => CATEGORIES[k])); if (!state.cats.size) state.cats = new Set(KEYS);
    state.places = s.places !== false; state.past = !!s.past; state.locate = !!s.locate; if (s.style) state.style = s.style; if (s.pin) state.pin = s.pin;
  }
} catch (_) {}
const save = () => { try { localStorage.setItem("ma-osim", JSON.stringify({ cats: [...state.cats], places: state.places, past: state.past, locate: state.locate, style: state.style, pin: state.pin })); } catch (_) {} };

// App version: the Android app opens the site with ?app=N
const qs = new URLSearchParams(location.search);
if (qs.get("app")) localStorage.setItem("ma-osim-app", qs.get("app"));
const APP_VERSION = +(localStorage.getItem("ma-osim-app") || 0);   // 0 = opened in a browser

// ---------- map ----------
const map = L.map("map", { zoomControl: false, attributionControl: true, minZoom: 7, maxZoom: 18, zoomSnap: 0.5,
  maxBounds: [[28.5, 32.5], [34.5, 37.5]], maxBoundsViscosity: 0.8 }).setView([31.86, 35.02], 10);
map.attributionControl.setPrefix(false).addAttribution('<a href="https://openfreemap.org" target="_blank">OpenFreeMap</a> © <a href="https://www.openstreetmap.org/copyright" target="_blank">OpenStreetMap</a>');

// Map styles. Boundary, place-name and POI layers are never drawn in any of them.
const MAP_STYLES = {
  white:    { label: "White",    land: "#fbfbfa", water: "#d5e3ea", wood: "#eaf0e6", grass: "#f0f3ec", res: "#f4f4f2", bld: "#ebebe8", mw: "#cfd3d6", pr: "#dcdfe1", sec: "#e6e8e9", minor: "#eeeff0", rail: "#dcdcdc", mask: "#d4d6d8", lc: "#3c464b", lh: "#fff" },
  warm:     { label: "Warm",     land: "#f7f4ee", water: "#cfe3ec", wood: "#e3ecd9", grass: "#ecf0e1", res: "#f1ede6", bld: "#e9e3d9", mw: "#f0c987", pr: "#efd3a0", sec: "#e8e1d4", minor: "#ffffff", rail: "#d6d0c6", mask: "#d8dadb", lc: "#2c3a40", lh: "#fff" },
  colorful: { label: "Colorful", land: "#f3efe6", water: "#7fbfec", wood: "#a9d88c", grass: "#c6e6ac", res: "#ece3d8", bld: "#e2d6c8", mw: "#f39a4e", pr: "#fbcf6e", sec: "#fff3c4", minor: "#ffffff", rail: "#cfc6b8", mask: "#d6d8d9", lc: "#24323a", lh: "#fff" },
  dark:     { label: "Dark",     land: "#24282c", water: "#141b22", wood: "#263129", grass: "#283029", res: "#2b2f33", bld: "#33373b", mw: "#6b5a3c", pr: "#4d4a43", sec: "#3d4247", minor: "#363b40", rail: "#3a3f44", mask: "#3c3f42", lc: "#e6e9eb", lh: "#111" }
};
if (!MAP_STYLES[state.style]) state.style = "white";
const none = [];
const f = fill => ({ fill: true, fillColor: fill, fillOpacity: 1, stroke: false });
const tileStyles = p => ({
  water: f(p.water),
  landcover: q => q.class === "wood" || q.class === "forest" ? f(p.wood) : q.class === "grass" ? f(p.grass) : none,
  landuse: q => q.class === "residential" ? f(p.res) : none,
  park: f(p.wood),
  building: f(p.bld),
  waterway: { color: p.water, weight: 1 },
  transportation: (q, z) => {
    const c = q.class;
    if (c === "motorway") return { color: p.mw, weight: z >= 11 ? 3 : 2 };
    if (c === "trunk" || c === "primary") return { color: p.pr, weight: z >= 11 ? 2.4 : 1.6 };
    if (c === "secondary" || c === "tertiary") return z >= 10 ? { color: p.sec, weight: 1.2 } : none;
    if (c === "minor" || c === "service") return z >= 13 ? { color: p.minor, weight: 1 } : none;
    if (c === "rail") return z >= 10 ? { color: p.rail, weight: 1, dashArray: "3 3" } : none;
    return none;
  },
  boundary: none, aeroway: none, aerodrome_label: none, place: none, poi: none, transportation_name: none,
  water_name: none, housenumber: none, mountain_peak: none, landuse_overlay: none, waterway_label: none
});
const FALLBACK_TILES = "https://tiles.openfreemap.org/planet/20261122_124456_pt/{z}/{x}/{y}.pbf";
const tileUrl = fetch("https://tiles.openfreemap.org/planet").then(r => r.json()).then(j => j.tiles[0]).catch(() => FALLBACK_TILES);
let tiles = null;

// Neighbouring countries in gray, above the tiles (Judea & Samaria stay part of the land).
map.createPane("mask"); map.getPane("mask").style.zIndex = 450; map.getPane("mask").style.pointerEvents = "none";
const mask = L.geoJSON({ type: "FeatureCollection", features: GEO.others.map(g => ({ type: "Feature", geometry: g, properties: {} })) },
  { pane: "mask", interactive: false }).addTo(map);

function applyStyle() {
  const p = MAP_STYLES[state.style];
  map.getContainer().style.background = p.land;
  document.documentElement.style.setProperty("--land", p.land);
  mask.setStyle({ fillColor: p.mask, fillOpacity: 1, color: p.mask, weight: 1 });
  document.documentElement.style.setProperty("--lc", p.lc);
  document.documentElement.style.setProperty("--lh", p.lh);
  tileUrl.then(url => {
    if (tiles) map.removeLayer(tiles);
    tiles = L.vectorGrid.protobuf(url, { vectorTileLayerStyles: tileStyles(p), maxNativeZoom: 14, maxZoom: 18, interactive: false }).addTo(map);
  });
}
applyStyle();

map.createPane("labels"); map.getPane("labels").style.zIndex = 460; map.getPane("labels").style.pointerEvents = "none";
const cityMarkers = CITIES.map(([name, lat, lng, tier]) => {
  const m = L.marker([lat, lng], { icon: L.divIcon({ className: "", html: "", iconSize: [0, 0] }), interactive: false, keyboard: false, pane: "labels" })
    .bindTooltip(name, { permanent: true, direction: "center", className: "city" + (tier ? "" : " minor"), pane: "labels" }).addTo(map);
  m.tier = tier; return m;
});
function updateCityLabels() {
  const z = map.getZoom();
  cityMarkers.forEach(m => { const el = m.getTooltip().getElement(); if (el) el.style.display = (m.tier === 2 || (m.tier === 1 && z >= 9) || z >= 10.5) ? "" : "none"; });
}
map.on("zoomend", updateCityLabels);

// ---------- pins: one color for all, an icon per category ----------
const PIN_COLORS = { graphite: { label: "Graphite", color: "#3d454b" }, red: { label: "Gray-red", color: "#a0464a" }, slate: { label: "Slate blue", color: "#3f5f86" } };
if (!PIN_COLORS[state.pin]) state.pin = "graphite";
const applyPin = () => document.documentElement.style.setProperty("--pin", PIN_COLORS[state.pin].color);
applyPin();
const pinHtml = (k, place) => `<div class="pin ${place ? "place" : ""}"><span>${iconSvg(k, 15)}</span></div>`;

// ---------- Google Calendar (opens a prefilled event; you pick the reminder there) ----------
const CAL_ICON = '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18M12 14v4M10 16h4"/></svg>';
function gcalUrl(e) {
  const d = s => s.replace(/-/g, "");
  const next = s => { const x = new Date(s + "T00:00"); x.setDate(x.getDate() + 1); return iso(x); };
  const t = s => (s || "").replace(":", "") + "00";
  const end = e.end || e.start;
  let dates;
  if (e.start_time) {
    const endTime = e.end_time || (String(+e.start_time.slice(0, 2) + 2).padStart(2, "0") + e.start_time.slice(2));
    dates = `${d(e.start)}T${t(e.start_time)}/${d(e.end_time || end === e.start ? end : e.start)}T${t(endTime)}`;
  } else dates = `${d(e.start)}/${d(next(end))}`;
  const p = new URLSearchParams({ action: "TEMPLATE", text: e.title || e.title_he || "Event", dates, ctz: "Asia/Jerusalem",
    details: [e.title_he, e.time, e.description, e.url].filter(Boolean).join("\n"), location: [e.venue, e.city].filter(Boolean).join(", ") });
  return "https://calendar.google.com/calendar/render?" + p.toString();
}

// ---------- navigate (Waze / Google Maps) + calendar buttons ----------
const wazeUrl = (lat, lng) => `https://waze.com/ul?ll=${lat},${lng}&navigate=yes`;
const gmapsUrl = (lat, lng) => `https://www.google.com/maps/dir/?api=1&destination=${lat},${lng}`;
function actionsHtml(e) {
  const b = [];
  if (typeof e.lat === "number") {
    b.push(`<a class="calbtn" href="${wazeUrl(e.lat, e.lng)}" target="_blank" rel="noopener">Waze</a>`);
    b.push(`<a class="calbtn" href="${gmapsUrl(e.lat, e.lng)}" target="_blank" rel="noopener">Google Maps</a>`);
  }
  if (e.start) b.push(`<a class="calbtn" href="${esc(gcalUrl(e))}" target="_blank" rel="noopener">${CAL_ICON} Calendar</a>`);
  return b.length ? `<div class="popacts">${b.join("")}</div>` : "";
}

// ---------- event card (slides up from the bottom) ----------
function openDetail(e) {
  if (!e) return;
  const k = CATEGORIES[e.category] ? e.category : "other";
  const rows = [["When", (e.start ? whenText(e) : e.when || "Ongoing") + (e.time ? ` · ${e.time}` : e.start_time ? ` · ${e.start_time}` : "")],
    ["Where", [e.venue, e.city].filter(Boolean).join(", ")], ["Price", e.price], ["Phone", e.phone]].filter(r => r[1]);
  const nav = typeof e.lat === "number";
  $("evbody").innerHTML = `
    <div class="evhd"><span class="ci big">${iconSvg(k, 16)}</span><div><div class="cat">${esc(CATEGORIES[k].label)}</div></div></div>
    <h3>${esc(e.title)}</h3>${e.title_he ? `<div class="he" dir="rtl">${esc(e.title_he)}</div>` : ""}
    <div class="info">${rows.map(([a, b]) => `<div><span>${a}</span><span>${a === "Phone" ? `<a href="tel:${esc(b.replace(/[^\d+]/g, ""))}">${esc(b)}</a>` : esc(b)}</span></div>`).join("")}</div>
    ${e.description ? `<div class="desc">${esc(e.description)}</div>` : ""}
    <div class="big3">
      ${nav ? `<a href="${wazeUrl(e.lat, e.lng)}" target="_blank" rel="noopener">Waze</a><a href="${gmapsUrl(e.lat, e.lng)}" target="_blank" rel="noopener">Google Maps</a>` : ""}
      ${e.start ? `<a class="wide" href="${esc(gcalUrl(e))}" target="_blank" rel="noopener">${CAL_ICON} Add to Google Calendar</a>` : ""}
    </div>
    ${e.url ? `<a class="src" href="${esc(e.url)}" target="_blank" rel="noopener">Open original page ↗</a>` : ""}`;
  openPanel("detail");
}

// ---------- events ----------
const EVENTS = (window.EVENTS || []).filter(e => typeof e.lat === "number" && typeof e.lng === "number");
const eventLayer = L.layerGroup().addTo(map);
const markers = new Map();
EVENTS.forEach(e => {
  const c = CATEGORIES[catOf(e)];
  const icon = L.divIcon({ className: "", html: `${pinHtml(catOf(e), e.kind === "place")}`,
    iconSize: [32, 32], iconAnchor: [16, 34], popupAnchor: [0, -32] });
  const rows = [["When", whenText(e) + (e.time ? ` · ${e.time}` : "")], ["Where", [e.venue, e.city].filter(Boolean).join(", ")],
    ["Price", e.price], ["Phone", e.phone]].filter(r => r[1]);
  const html = `<div class="pop"><div class="pop-cat">${esc(c.label)}</div>
    <div class="pop-t">${esc(e.title)}</div>${e.title_he ? `<div class="pop-he" dir="rtl">${esc(e.title_he)}</div>` : ""}
    ${rows.map(([k, v]) => `<div class="pop-row"><span>${k}:</span> ${esc(v)}</div>`).join("")}
    ${e.description ? `<div class="pop-row">${esc(e.description)}</div>` : ""}
    ${e.url ? `<div class="pop-row"><a href="${esc(e.url)}" target="_blank" rel="noopener">Open original page ↗</a></div>` : ""}
    ${actionsHtml(e)}</div>`;
  const m = L.marker([e.lat, e.lng], { icon, title: e.title });
  m.on("click", () => { highlight(e.id); openDetail(e); });
  markers.set(e.id, m);
});

// ---------- filtering ----------
function dateMatch(e) {
  if (!e.start) return state.places;
  const end = e.end || e.start;
  if (state.a === null) return state.past || end >= todayIso;   // no date picked = all upcoming (or all, with "Past events")
  const from = iso(dayAt(state.a)), to = iso(dayAt(state.b ?? state.a));
  return e.start <= to && end >= from;
}
const textMatch = e => !state.q || [e.title, e.title_he, e.venue, e.city, e.description].join(" ").toLowerCase().includes(state.q.toLowerCase());
const visible = () => EVENTS.filter(e => state.cats.has(catOf(e)) && dateMatch(e) && textMatch(e));

// ---------- date cards ----------
function buildDays() {
  const dated = EVENTS.filter(e => e.start);
  let html = "";
  for (let i = 0; i < DAYS_AHEAD; i++) {
    const d = dayAt(i), s = iso(d);
    const has = dated.some(e => e.start <= s && (e.end || e.start) >= s);
    const label = i === 0 ? "Today" : d.toLocaleDateString("en-GB", { weekday: "short" });
    html += `<button class="day ${has ? "has" : ""}" data-i="${i}"><span class="dw">${label}</span><span class="dn">${d.getDate()}</span>` +
      `<span class="dm">${d.toLocaleDateString("en-GB", { month: "short" })}</span><span class="dot"></span></button>`;
  }
  $("days").innerHTML = html;
}
function paintDays() {
  const a = state.a, b = state.b ?? state.a;
  $("days").querySelectorAll(".day").forEach(el => { const n = +el.dataset.i; el.classList.toggle("sel", a !== null && (n === a || n === b)); });
}
// Tap a day = that day. Tap a later day = range. Tap a selected day again = clear (all dates).
$("days").addEventListener("click", ev => {
  const el = ev.target.closest(".day"); if (!el) return;
  const n = +el.dataset.i;
  if (n === state.a || n === state.b) { state.a = state.b = null; }
  else if (state.a === null || state.b !== null || n < state.a) { state.a = n; state.b = null; }
  else state.b = n;
  render();
});

// ---------- categories menu ----------
function renderMenu() {
  const counts = {};
  EVENTS.filter(e => dateMatch(e) && textMatch(e)).forEach(e => counts[catOf(e)] = (counts[catOf(e)] || 0) + 1);
  const all = state.cats.size === KEYS.length;
  $("menu").innerHTML = `<div class="mh">Categories<button data-k="__all">${all ? "Clear" : "Select all"}</button></div>` +
    KEYS.map(k => `<button class="mi ${state.cats.has(k) ? "on" : ""}" data-k="${k}" ><span class="ci">${iconSvg(k, 12)}</span>${CATEGORIES[k].label}` +
      `${counts[k] ? ` <span class="n">${counts[k]}</span>` : ""}<span class="ck"></span></button>`).join("") +
    `<div class="sep"></div><button class="mi ${state.places ? "on" : ""}" data-k="__places" ><span class="ci sq">${iconSvg("other", 12)}</span>Ongoing places<span class="ck"></span></button>`;
  const on = KEYS.filter(k => state.cats.has(k));
  $("fabic").innerHTML = (on.length ? on : KEYS).slice(0, 4).map(k => `<i>${iconSvg(k, 11, "currentColor")}</i>`).join("");
  $("badge").textContent = state.cats.size;
}
$("menu").addEventListener("click", ev => {
  const b = ev.target.closest("[data-k]"); if (!b) return;
  const k = b.dataset.k;
  if (k === "__all") state.cats = new Set(state.cats.size === KEYS.length ? [] : KEYS);
  else if (k === "__places") state.places = !state.places;
  else state.cats.has(k) ? state.cats.delete(k) : state.cats.add(k);
  save(); render();
});
$("fab").addEventListener("click", ev => { ev.stopPropagation(); document.body.classList.toggle("catsopen"); });
document.addEventListener("click", ev => { if (!ev.target.closest("#menu, #fab")) document.body.classList.remove("catsopen"); });

// ---------- list ----------
let activeId = null;
function renderList(items) {
  let label = "all dates";
  if (state.a !== null) label = state.b === null ? fmt(iso(dayAt(state.a))) : `${fmt(iso(dayAt(state.a)))} – ${fmt(iso(dayAt(state.b)))}`;
  $("count").innerHTML = `<b>${items.length}</b> ${items.length === 1 ? "result" : "results"} · ${label}`;
  if (!items.length) {
    $("list").innerHTML = `<div class="empty">${EVENTS.length ? "Nothing matches. Try another date or more categories." : "No events yet. Tap + to add a link."}</div>`;
    return;
  }
  items.sort((x, y) => (x.start || "9999").localeCompare(y.start || "9999"));
  $("list").innerHTML = items.map(e => `<div class="card ${e.id === activeId ? "active" : ""}" data-id="${esc(e.id)}" tabindex="0">
    <span class="ci big">${iconSvg(catOf(e), 15)}</span><div>
      <div class="t">${esc(e.title)}</div>${e.title_he ? `<div class="he" dir="rtl">${esc(e.title_he)}</div>` : ""}
      <div class="meta"><span class="when">${esc(whenText(e))}</span><span>${esc(e.city || "")}</span></div>
    </div></div>`).join("");
}
function highlight(id) {
  activeId = id;
  document.querySelectorAll(".card").forEach(c => c.classList.toggle("active", c.dataset.id === id));
  const card = document.querySelector(`.card[data-id="${CSS.escape(id)}"]`);
  if (card) card.scrollIntoView({ block: "nearest", behavior: "smooth" });
}
function openCard(el) {
  const m = markers.get(el.dataset.id); if (!m) return;
  setSheet(false);
  map.flyTo(m.getLatLng(), Math.max(map.getZoom(), 13), { duration: 0.7 });
  map.once("moveend", () => openDetail(EVENTS.find(x => x.id === el.dataset.id)));
  highlight(el.dataset.id);
}
$("list").addEventListener("click", ev => { const c = ev.target.closest(".card"); if (c) openCard(c); });
$("list").addEventListener("keydown", ev => { const c = ev.target.closest(".card"); if (c && ev.key === "Enter") openCard(c); });

let sheetOpen = false, sheetShown = null;
function applySheet() {
  if (innerWidth >= 900) return;
  document.documentElement.style.setProperty("--sheet", !sheetShown ? "0px" : sheetOpen ? "70vh" : "190px");
  document.body.classList.toggle("nosheet", !sheetShown);
}
function setSheet(open) { sheetOpen = open; applySheet(); }
function setSheetMode(shown) { if (shown !== sheetShown) { sheetShown = shown; if (!shown) sheetOpen = false; applySheet(); } }
$("grab").addEventListener("click", () => setSheet(!sheetOpen));
$("q").addEventListener("input", ev => { state.q = ev.target.value.trim(); render(); });

// ---------- panels ----------
const openPanel = id => { document.body.classList.remove("catsopen"); $(id).classList.add("show"); };
const closePanel = id => $(id).classList.remove("show");
document.querySelectorAll(".panel").forEach(p => {
  p.addEventListener("click", ev => { if (ev.target === p || ev.target.closest("[data-close]")) closePanel(p.id); });
});

// ---------- GitHub API (the chat's message channel) ----------
const KEY = () => localStorage.getItem("ma-osim-key") || "";
const OWNER = REPO.split("/")[0];
async function gh(path, opts = {}) {
  const r = await fetch("https://api.github.com" + path, { cache: "no-store", ...opts,
    headers: { Accept: "application/vnd.github+json", Authorization: "Bearer " + KEY(), ...(opts.body ? { "Content-Type": "application/json" } : {}), ...(opts.headers || {}) } });
  if (!r.ok) throw new Error(r.status === 401 ? "The GitHub key is not valid. Check it in Settings." : r.status === 403 || r.status === 404 ? "The GitHub key has no access to ma-osim issues. Check its permissions in Settings." : "GitHub error " + r.status);
  return r;
}
async function chatIssue() {
  let n = +localStorage.getItem("ma-osim-issue") || 0;
  if (n) return n;
  const list = await (await gh(`/repos/${REPO}/issues?state=open&creator=${OWNER}&per_page=50`)).json();
  const found = list.find(i => i.title === "AI chat");
  n = found ? found.number : (await (await gh(`/repos/${REPO}/issues`, { method: "POST",
    body: JSON.stringify({ title: "AI chat", body: "Messages from the What's Next app. Claude on the home computer reads them and replies in the app." }) })).json()).number;
  localStorage.setItem("ma-osim-issue", n);
  return n;
}

// ---------- AI chat ----------
const chat = { comments: [], replies: [], pending: [], timer: null, error: "" };
const linkify = s => esc(s).replace(/https?:\/\/[^\s<]+/g, u => `<a href="${u}" target="_blank" rel="noopener">${u.length > 42 ? u.slice(0, 40) + "…" : u}</a>`);
const hhmm = t => new Date(t).toLocaleString("en-GB", { weekday: "short", hour: "2-digit", minute: "2-digit" });

function cardHtml(c) {
  const cat = CATEGORIES[c.category] || CATEGORIES.other;
  return `<div class="found"><span class="ci big">${iconSvg(CATEGORIES[c.category] ? c.category : "other", 15)}</span><div><div class="t">${esc(c.title)}</div>
    <div class="m">${esc([cat.label, c.city, c.when].filter(Boolean).join(" · "))}</div></div></div>`;
}
function renderChat() {
  const box = $("msgs");
  if (!KEY()) {
    box.innerHTML = `<div class="hello">Send a link, a link with a few words, or just text, like<br><i>"Jazz in Modi'in Thursday 8pm, free"</i>.<br><br>
      To start, add your GitHub key once in Settings.</div><div class="acts" style="justify-content:center"><button class="ok" id="gokey">Open Settings</button></div>`;
    $("gokey").onclick = () => { closePanel("chat"); openSettings(true); };
    return;
  }
  const byTo = {};
  chat.replies.forEach(r => (byTo[r.to] = byTo[r.to] || []).push(r));
  let html = chat.comments.length || chat.pending.length ? "" :
    `<div class="hello">Send a link, a link with a few words, or just text, like<br><i>"Jazz in Modi'in Thursday 8pm, free"</i>.<br>Claude reads it and puts it on the map.</div>`;
  let lastDay = "", waiting = false;
  chat.comments.forEach(c => {
    const day = new Date(c.created_at).toDateString();
    if (day !== lastDay) { html += `<div class="stamp">${hhmm(c.created_at)}</div>`; lastDay = day; }
    html += `<div class="me">${linkify(c.body)}</div>`;
    const rs = byTo[c.id] || [];
    if (!rs.length) waiting = true;
    rs.forEach(r => {
      html += `<div class="bot">${linkify(r.text || "")}${(r.cards || []).map(cardHtml).join("")}`;
      const btns = [...(r.cards || []).filter(k => typeof k.lat === "number").map((k, i) => `<button data-show="${r.to}:${i}">Show on map</button>`),
                    ...(r.cards || []).filter(k => k.start).map(k => `<a class="calbtn" href="${esc(gcalUrl(Object.assign({ title: k.title, city: k.city }, markers.has(k.id) ? EVENTS.find(x => x.id === k.id) : {}, k)))}" target="_blank" rel="noopener">${CAL_ICON} Add to Google Calendar</a>`),
                    ...(r.options || []).map(o => `<button class="ok" data-say="${esc(o)}">${esc(o)}</button>`)];
      if (btns.length) html += `<div class="acts">${btns.join("")}</div>`;
      html += `</div>`;
    });
  });
  chat.pending.forEach(p => { html += `<div class="me pending">${linkify(p)}</div>`; waiting = true; });
  if (chat.error) html += `<div class="typing" style="color:#b0600d">${esc(chat.error)}</div>`;
  else if (waiting) html += `<div class="typing"><i></i><i></i><i></i> Claude will reply in a few minutes (the home computer must be on)</div>`;
  box.innerHTML = html;
  const sc = $("chatscroll"); sc.scrollTop = sc.scrollHeight;
}
async function loadChat() {
  if (!KEY()) return renderChat();
  try {
    const n = await chatIssue();
    const since = new Date(Date.now() - 30 * 864e5).toISOString();
    const all = await (await gh(`/repos/${REPO}/issues/${n}/comments?per_page=100&since=${since}`)).json();
    chat.comments = all.filter(c => c.user && c.user.login.toLowerCase() === OWNER.toLowerCase());
    try {
      const raw = await (await gh(`/repos/${REPO}/contents/chat.json`, { headers: { Accept: "application/vnd.github.raw+json" } })).json();
      chat.replies = raw.replies || [];
    } catch (_) { chat.replies = []; }
    chat.error = "";
  } catch (e) { chat.error = e.message; }
  renderChat();
}
$("add").addEventListener("click", () => {
  openPanel("chat"); renderChat(); loadChat();
  clearInterval(chat.timer); chat.timer = setInterval(() => { if ($("chat").classList.contains("show")) loadChat(); else clearInterval(chat.timer); }, 15000);
  if (KEY()) setTimeout(() => $("say").focus(), 100);
});
async function sendText(text) {
  text = text.trim(); if (!text || !KEY()) return;
  chat.pending.push(text); renderChat();
  try {
    const n = await chatIssue();
    await gh(`/repos/${REPO}/issues/${n}/comments`, { method: "POST", body: JSON.stringify({ body: text }) });
    chat.pending = chat.pending.filter(p => p !== text);
    await loadChat();
  } catch (e) { chat.pending = chat.pending.filter(p => p !== text); chat.error = e.message; renderChat(); }
}
$("composer").addEventListener("submit", ev => { ev.preventDefault(); const t = $("say").value; $("say").value = ""; $("say").style.height = ""; sendText(t); });
$("say").addEventListener("keydown", ev => { if (ev.key === "Enter" && !ev.shiftKey && innerWidth >= 900) { ev.preventDefault(); $("composer").requestSubmit(); } });
$("say").addEventListener("input", ev => { const t = ev.target; t.style.height = ""; t.style.height = Math.min(t.scrollHeight, 120) + "px"; });
$("msgs").addEventListener("click", ev => {
  const s = ev.target.closest("[data-say]"); if (s) return sendText(s.dataset.say);
  const m = ev.target.closest("[data-show]"); if (!m) return;
  const [to, i] = m.dataset.show.split(":");
  const r = chat.replies.find(x => String(x.to) === to); const c = r && r.cards[+i]; if (!c) return;
  closePanel("chat");
  let mk = markers.get(c.id);
  if (!mk) {   // just added: the site may not have the new events.js yet
    const cat = CATEGORIES[c.category] || CATEGORIES.other;
    mk = L.marker([c.lat, c.lng], { icon: L.divIcon({ className: "", html: pinHtml(CATEGORIES[c.category] ? c.category : "other"), iconSize: [32, 32], iconAnchor: [16, 34], popupAnchor: [0, -32] }) })
      .on("click", () => openDetail(c)).addTo(map);
  }
  map.flyTo([c.lat, c.lng], 13, { duration: 0.7 });
  map.once("moveend", () => openDetail(EVENTS.find(x => x.id === c.id) || c));
});

// ---------- settings ----------
function openSettings(showKey) {
  openPanel("settings"); renderSettings();
  if (showKey) $("keybox").classList.add("show");
  checkUpdate();
}
$("gear").addEventListener("click", () => openSettings(false));
function renderSettings() {
  $("styles").innerHTML = Object.entries(MAP_STYLES).map(([k, p]) =>
    `<button class="sw ${state.style === k ? "on" : ""}" data-style="${k}"><div style="background:linear-gradient(135deg,${p.land} 38%,${p.wood} 39%,${p.wood} 50%,${p.land} 51%,${p.land} 56%,${p.mw} 57%,${p.mw} 62%,${p.water} 63%)"></div>${p.label}</button>`).join("");
  renderPinColors();
  document.querySelectorAll("[data-tog]").forEach(el => el.querySelector(".tog").classList.toggle("on", !!state[el.dataset.tog]));
  $("keysub").textContent = KEY() ? "Connected · stays on this phone" : "Needed for Add with AI";
  $("keytag").innerHTML = KEY() ? `<span class="tag">Connected</span>` : `<span class="tag warn">Not set</span>`;
  const latest = EVENTS.map(e => e.added).filter(Boolean).sort().pop();
  $("refsub").textContent = `${EVENTS.length} ${EVENTS.length === 1 ? "item" : "items"} on the map` + (latest ? ` · last added ${fmt(latest)}` : "");
  $("ver").textContent = `What's Next · ${APP_VERSION ? "app v" + APP_VERSION : "web version"}`;
}
function renderPinColors() {
  $("pincolors").innerHTML = Object.entries(PIN_COLORS).map(([k, p]) =>
    `<button class="sw ${state.pin === k ? "on" : ""}" data-pin="${k}"><div class="pinsw">${["food", "music", "nature"].map(i => `<span style="background:${p.color}">${iconSvg(i, 12)}</span>`).join("")}</div>${p.label}</button>`).join("");
}
$("pincolors").addEventListener("click", ev => {
  const b = ev.target.closest("[data-pin]"); if (!b) return;
  state.pin = b.dataset.pin; save(); applyPin(); renderPinColors();
});
$("styles").addEventListener("click", ev => {
  const b = ev.target.closest("[data-style]"); if (!b) return;
  state.style = b.dataset.style; save(); applyStyle(); renderSettings();
});
document.querySelectorAll("[data-tog]").forEach(el => el.addEventListener("click", () => {
  const k = el.dataset.tog; state[k] = !state[k]; save(); renderSettings(); render();
  if (k === "locate" && state.locate) locate();
}));
$("keyrow").addEventListener("click", () => $("keybox").classList.toggle("show"));
$("keysave").addEventListener("click", () => {
  const v = $("keyin").value.trim(); if (!v) return;
  localStorage.setItem("ma-osim-key", v); localStorage.removeItem("ma-osim-issue"); $("keyin").value = "";
  $("keybox").classList.remove("show"); renderSettings();
});
$("refrow").addEventListener("click", () => location.reload());

// ---------- family ----------
const APK_URL = new URL("ma-osim.apk", location.href.split("?")[0]).href;
$("invrow").addEventListener("click", async () => {
  const text = `What's Next: our map of things to do. Install the app: ${APK_URL}\nTo add events too: Settings → GitHub key, paste the key I'll send you.`;
  try { if (navigator.share) return await navigator.share({ title: "What's Next", text }); } catch (_) { return; }
  try { await navigator.clipboard.writeText(text); $("invrow").querySelector(".pill").textContent = "Copied"; } catch (_) { prompt("Copy and send:", text); }
});
$("copykey").addEventListener("click", async () => {
  if (!KEY()) { $("copytag").textContent = "No key yet"; return; }
  try { await navigator.clipboard.writeText(KEY()); $("copytag").textContent = "Copied"; } catch (_) { prompt("Copy the key:", KEY()); }
  setTimeout(() => $("copytag").textContent = "Copy", 2500);
});

let latestInfo = null;
async function checkUpdate() {
  try {
    latestInfo = await (await fetch("version.json?t=" + Date.now(), { cache: "no-store" })).json();
  } catch (_) { $("updsub").textContent = "Could not check right now"; $("updact").innerHTML = ""; return; }
  const latest = latestInfo.apk;
  if (!APP_VERSION) { $("updsub").textContent = `Latest app: v${latest} · download it to install`; $("updact").innerHTML = `<span class="pill">Download</span>`; }
  else if (APP_VERSION < latest) { $("updsub").textContent = `You have v${APP_VERSION} · v${latest} is available`; $("updact").innerHTML = `<span class="pill">Update</span>`; }
  else { $("updsub").textContent = `You have v${APP_VERSION}, the latest`; $("updact").innerHTML = `<span class="tag">Up to date</span>`; }
}
$("updrow").addEventListener("click", () => {
  if (!latestInfo) return checkUpdate();
  if (!APP_VERSION || APP_VERSION < latestInfo.apk) window.open(new URL(latestInfo.url, location.href).href + "?v=" + latestInfo.apk, "_blank");
  else location.reload();
});

function locate() {
  if (!navigator.geolocation) return;
  navigator.geolocation.getCurrentPosition(p => map.setView([p.coords.latitude, p.coords.longitude], 12), () => {}, { timeout: 8000 });
}
if (state.locate) locate();

// ---------- render ----------
// No date picked: all upcoming pins, no bottom panel. Date picked: pins for that date (and ongoing places)
// are highlighted, the rest fade, and the panel rises with the list.
function render() {
  const items = visible(), hit = new Set(items.map(e => e.id));
  const focus = state.a !== null || !!state.q;
  eventLayer.clearLayers();
  const shown = focus ? EVENTS.filter(e => state.cats.has(catOf(e)) && (hit.has(e.id) || !e.start || (e.end || e.start) >= todayIso || state.past)) : items;
  shown.forEach(e => {
    const m = markers.get(e.id), on = !focus || hit.has(e.id);
    eventLayer.addLayer(m);
    m.setZIndexOffset(on && focus ? 1000 : 0);
    const el = m.getElement();
    if (el) { el.classList.toggle("hit", focus && on); el.classList.toggle("dim", !on); }
  });
  paintDays(); renderMenu(); renderList(items);
  setSheetMode(focus);
}
buildDays();
render();
updateCityLabels();
