// Writes events.json (from events.js) and others.geojson (gray neighbours, from geo.js) for the native Android app.
// Run after events.js changes: node tools/export-json.js   (tools/inbox.js runs it automatically)
const fs = require("fs"), path = require("path"), vm = require("vm");
const ROOT = path.resolve(__dirname, "..");
const load = (file, key) => { const ctx = { window: {} }; vm.runInNewContext(fs.readFileSync(path.join(ROOT, file), "utf8"), ctx); return ctx.window[key]; };

const events = load("events.js", "EVENTS");
if (!Array.isArray(events)) throw new Error("events.js has no window.EVENTS array");
fs.writeFileSync(path.join(ROOT, "events.json"), JSON.stringify({ updated: new Date().toISOString(), events }, null, 1) + "\n");

if (process.argv.includes("--geo")) {
  const geo = load("geo.js", "GEO");
  // drop empty pieces (islands clipped away): one empty shape stops the whole gray layer from drawing
  const clean = g => g.type !== "MultiPolygon" ? g : { type: "MultiPolygon", coordinates: g.coordinates.filter(p => p.length && p[0].length >= 4) };
  const fc = { type: "FeatureCollection", features: geo.others.map(clean).filter(g => g.coordinates.length)
    .map(g => ({ type: "Feature", properties: {}, geometry: g })) };
  const out = path.join(ROOT, "native", "app", "src", "main", "assets");
  fs.mkdirSync(out, { recursive: true });
  fs.writeFileSync(path.join(out, "others.geojson"), JSON.stringify(fc));
}
console.log("events.json:", events.length, "events");
