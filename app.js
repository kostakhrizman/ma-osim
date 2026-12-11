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
const state = { a: null, b: null, cats: new Set(KEYS), places: true, q: "" };
try {
  const s = JSON.parse(localStorage.getItem("ma-osim") || "null");
  if (s) { state.cats = new Set(s.cats.filter(k => CATEGORIES[k])); state.places = s.places !== false; if (!state.cats.size) state.cats = new Set(KEYS); }
} catch (_) {}
const save = () => { try { localStorage.setItem("ma-osim", JSON.stringify({ cats: [...state.cats], places: state.places })); } catch (_) {} };

// ---------- map ----------
const map = L.map("map", { zoomControl: false, attributionControl: true, minZoom: 7, maxZoom: 18, zoomSnap: 0.5,
  maxBounds: [[28.5, 32.5], [34.5, 37.5]], maxBoundsViscosity: 0.8 }).setView([31.86, 35.02], 10);
map.attributionControl.setPrefix(false).addAttribution('<a href="https://openfreemap.org" target="_blank">OpenFreeMap</a> © <a href="https://www.openstreetmap.org/copyright" target="_blank">OpenStreetMap</a>');

// Light street style; boundary, place-name and POI layers are never drawn.
const none = [];
const f = fill => ({ fill: true, fillColor: fill, fillOpacity: 1, stroke: false });
const styles = {
  water: f("#cfe3ec"),
  landcover: p => p.class === "wood" || p.class === "forest" ? f("#e3ecd9") : p.class === "grass" ? f("#ecf0e1") : p.class === "sand" ? f("#f3ecdc") : none,
  landuse: p => p.class === "residential" ? f("#f1ede6") : p.class === "industrial" || p.class === "commercial" ? f("#efebe4") : none,
  park: f("#e3ecd9"),
  building: f("#e9e3d9"),
  waterway: { color: "#b9d6e3", weight: 1 },
  transportation: (p, z) => {
    const c = p.class;
    if (c === "motorway") return { color: "#f0c987", weight: z >= 11 ? 3 : 2 };
    if (c === "trunk" || c === "primary") return { color: "#efd3a0", weight: z >= 11 ? 2.4 : 1.6 };
    if (c === "secondary" || c === "tertiary") return z >= 10 ? { color: "#e8e1d4", weight: 1.2 } : none;
    if (c === "minor" || c === "service") return z >= 13 ? { color: "#ffffff", weight: 1 } : none;
    if (c === "rail") return z >= 10 ? { color: "#d6d0c6", weight: 1, dashArray: "3 3" } : none;
    return none;
  },
  boundary: none, aeroway: none, aerodrome_label: none, place: none, poi: none, transportation_name: none,
  water_name: none, housenumber: none, mountain_peak: none, landuse_overlay: none, waterway_label: none
};
const FALLBACK_TILES = "https://tiles.openfreemap.org/planet/20261122_124456_pt/{z}/{x}/{y}.pbf";
fetch("https://tiles.openfreemap.org/planet").then(r => r.json()).then(j => j.tiles[0]).catch(() => FALLBACK_TILES).then(url =>
  L.vectorGrid.protobuf(url, { vectorTileLayerStyles: styles, maxNativeZoom: 14, maxZoom: 18, interactive: false }).addTo(map));

// Neighbouring countries in gray, above the tiles (Judea & Samaria stay part of the land).
map.createPane("mask"); map.getPane("mask").style.zIndex = 450; map.getPane("mask").style.pointerEvents = "none";
L.geoJSON({ type: "FeatureCollection", features: GEO.others.map(g => ({ type: "Feature", geometry: g, properties: {} })) },
  { pane: "mask", interactive: false, style: { fillColor: "#d8dadb", fillOpacity: 1, color: "#d8dadb", weight: 1 } }).addTo(map);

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

// ---------- events ----------
const EVENTS = (window.EVENTS || []).filter(e => typeof e.lat === "number" && typeof e.lng === "number");
const eventLayer = L.layerGroup().addTo(map);
const markers = new Map();
EVENTS.forEach(e => {
  const c = CATEGORIES[catOf(e)];
  const icon = L.divIcon({ className: "", html: `<div class="pin ${e.kind === "place" ? "place" : ""}" style="--c:${c.color}"></div>`,
    iconSize: [26, 26], iconAnchor: [13, 26], popupAnchor: [0, -26] });
  const rows = [["When", whenText(e) + (e.time ? ` · ${e.time}` : "")], ["Where", [e.venue, e.city].filter(Boolean).join(", ")],
    ["Price", e.price], ["Phone", e.phone]].filter(r => r[1]);
  const html = `<div class="pop" style="--c:${c.color}"><div class="pop-cat">${esc(c.label)}</div>
    <div class="pop-t">${esc(e.title)}</div>${e.title_he ? `<div class="pop-he" dir="rtl">${esc(e.title_he)}</div>` : ""}
    ${rows.map(([k, v]) => `<div class="pop-row"><span>${k}:</span> ${esc(v)}</div>`).join("")}
    ${e.description ? `<div class="pop-row">${esc(e.description)}</div>` : ""}
    ${e.url ? `<div class="pop-row"><a href="${esc(e.url)}" target="_blank" rel="noopener">Open original page ↗</a></div>` : ""}</div>`;
  const m = L.marker([e.lat, e.lng], { icon, title: e.title }).bindPopup(html, { maxWidth: 290, autoPanPaddingTopLeft: [10, 200], autoPanPaddingBottomRight: [10, 220] });
  m.on("click", () => highlight(e.id));
  markers.set(e.id, m);
});

// ---------- filtering ----------
function dateMatch(e) {
  if (!e.start) return state.places;
  const end = e.end || e.start;
  if (state.a === null) return end >= todayIso;   // no date picked = all upcoming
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
    KEYS.map(k => `<button class="mi ${state.cats.has(k) ? "on" : ""}" data-k="${k}" style="--c:${CATEGORIES[k].color}"><i></i>${CATEGORIES[k].label}` +
      `${counts[k] ? ` <span class="n">${counts[k]}</span>` : ""}<span class="ck"></span></button>`).join("") +
    `<div class="sep"></div><button class="mi ${state.places ? "on" : ""}" data-k="__places" style="--c:#2b3135"><i></i>Ongoing places<span class="ck"></span></button>`;
  const on = KEYS.filter(k => state.cats.has(k));
  $("fabic").innerHTML = (on.length ? on : KEYS).slice(0, 4).map(k => `<i style="background:${CATEGORIES[k].color}"></i>`).join("");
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
  $("list").innerHTML = items.map(e => `<div class="card ${e.id === activeId ? "active" : ""}" data-id="${esc(e.id)}" tabindex="0" style="--c:${CATEGORIES[catOf(e)].color}">
    <div class="stripe"></div><div>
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
  map.once("moveend", () => m.openPopup());
  highlight(el.dataset.id);
}
$("list").addEventListener("click", ev => { const c = ev.target.closest(".card"); if (c) openCard(c); });
$("list").addEventListener("keydown", ev => { const c = ev.target.closest(".card"); if (c && ev.key === "Enter") openCard(c); });

let sheetOpen = false;
function setSheet(open) {
  if (innerWidth >= 900) return;
  sheetOpen = open;
  document.documentElement.style.setProperty("--sheet", open ? "70vh" : "190px");
}
$("grab").addEventListener("click", () => setSheet(!sheetOpen));
$("q").addEventListener("input", ev => { state.q = ev.target.value.trim(); render(); });

// ---------- "+" : save a link to the inbox (a GitHub issue on the repo) ----------
$("add").addEventListener("click", () => { $("dlg").classList.add("show"); setTimeout(() => $("link").focus(), 50); });
$("cancel").addEventListener("click", () => $("dlg").classList.remove("show"));
$("dlg").addEventListener("click", ev => { if (ev.target === $("dlg")) $("dlg").classList.remove("show"); });
$("addform").addEventListener("submit", ev => {
  ev.preventDefault();
  const link = $("link").value.trim(), note = $("note").value.trim();
  let host = link; try { host = new URL(link).hostname.replace(/^www\./, ""); } catch (_) {}
  const url = `https://github.com/${REPO}/issues/new?title=${encodeURIComponent("Add: " + host)}&body=${encodeURIComponent(link + (note ? "\n\n" + note : ""))}`;
  window.open(url, "_blank");
  $("dlg").classList.remove("show"); $("addform").reset();
});

// ---------- render ----------
function render() {
  const items = visible();
  eventLayer.clearLayers();
  items.forEach(e => eventLayer.addLayer(markers.get(e.id)));
  paintDays(); renderMenu(); renderList(items);
}
buildDays();
render();
updateCityLabels();
