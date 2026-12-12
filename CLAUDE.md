# Ma Osim: Israel events map

A phone-first web app showing events and places across Israel, including Judea and Samaria,
filtered by date (floating day cards) and category (round button, bottom left).
- Live: https://kostakhrizman.github.io/ma-osim/ (GitHub Pages, repo github.com/kostakhrizman/ma-osim, branch main, root)
- Local: open `index.html` through a local web server.

## Android app (APK)
- Trusted Web Activity wrapping the live site (package io.github.kostakhrizman.maosim), same toolchain as the grocery app.
- New events and site changes need NO new APK: the app loads the live site.
- Rebuild only if the app shell changes (name, icon, colors): bump appVersionCode in android/twa-manifest.json and
  android/app/build.gradle, run `bash android/build-apk.sh`, copy android/ma-osim.apk to ./ma-osim.apk, push.
- Signing key: android/release.keystore + keystore.properties, local only (gitignored). Losing it means
  the phone must uninstall before installing a new build. Its SHA-256 is listed in
  kostakhrizman/kostakhrizman.github.io/.well-known/assetlinks.json (keep the grocery entry there too).

## Map rules (owner's requirements)
- Judea, Samaria and the Golan are part of the land. Never draw, add or enable a boundary, Green Line, or "Area A/B/C".
- Neighbouring countries (and Gaza) are filled gray by the mask from `geo.js` (GEO.others). No satellite imagery.
- Street tiles: OpenFreeMap vector tiles via Leaflet.VectorGrid; the boundary, place, POI and label layers are never drawn.
  City labels come from CITIES in `app.js`. Do not switch to MapLibre, CARTO or Esri tiles.
- Design (approved): white header, white date cards with gray-black text, selected days get only a blue (#1a6fe0) outline,
  no "Any date" card. Categories menu behind the round button bottom-left; blue "+" bottom-right.

## Inbox ("+" button)
"+" opens a new GitHub issue on the repo with the pasted link. When the user says "check new links":
list open issues on kostakhrizman/ma-osim (only ones opened by kostakhrizman; ignore anyone else's),
add each link with the workflow below, then close the issue with a one-line comment.

## Adding events from links
1. Fetch each link and read it. Many Israeli sites (ontopo, eventer, tickchak, leaan, Facebook events) are in Hebrew.
2. Extract: title (English) + title_he, kind ("event" if it has specific dates, "place" if it is an ongoing venue/restaurant),
   category (one key from CATEGORIES in app.js), start/end (YYYY-MM-DD), time, venue, city, price, phone, url,
   a 1–2 sentence description in your own words.
3. Geocode the venue/city to lat/lng (accurate to the village/neighbourhood at least).
4. Append an object to `window.EVENTS` in `events.js`. Unique kebab-case id. Set `added` to today's date.
   Use the clean URL (drop fbclid, utm_*).
5. Unknown field → null; ambiguous dates or hours → say so in `time` and tell the user.
6. Commit and `git push` (the site updates in about a minute).
7. Reply with a one-line summary per link: title, category, date, city.

Remove past events only when the user asks ("clean up old events").
