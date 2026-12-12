# What's Next (formerly Ma Osim): Israel events map

App name shown to the user: "What's Next" (Android label uses the typographic apostrophe: What\u2019s Next in build.gradle).
Repo, URL and package id keep "ma-osim" / "maosim" so installed apps update in place.
Family: the owner's wife uses the same app and the same GitHub key (Settings → Family), so her chat messages arrive as kostakhrizman.

A phone-first web app showing events and places across Israel, including Judea and Samaria,
filtered by date (floating day cards) and category (round button, bottom left).
- Live: https://kostakhrizman.github.io/ma-osim/ (GitHub Pages, repo github.com/kostakhrizman/ma-osim, branch main, root)
- Local: open `index.html` through a local web server.

## Android app (APK)
- Trusted Web Activity wrapping the live site (package io.github.kostakhrizman.maosim), same toolchain as the grocery app.
- New events and site changes need NO new APK: the app loads the live site.
- Rebuild only if the app shell changes (name, icon, colors): bump the version in android/twa-manifest.json and
  android/app/build.gradle (versionCode, versionName AND launchUrl '/ma-osim/?app=N', which tells Settings the app version),
  run `bash android/build-apk.sh`, copy android/ma-osim.apk to ./ma-osim.apk, set "apk": N in version.json, push.
- Signing key: android/release.keystore + keystore.properties, local only (gitignored). Losing it means
  the phone must uninstall before installing a new build. Its SHA-256 is listed in
  kostakhrizman/kostakhrizman.github.io/.well-known/assetlinks.json (keep the grocery entry there too).

## Map rules (owner's requirements)
- Judea, Samaria and the Golan are part of the land. Never draw, add or enable a boundary, Green Line, or "Area A/B/C".
- Neighbouring countries (and Gaza) are filled gray by the mask from `geo.js` (GEO.others). No satellite imagery.
- Street tiles: OpenFreeMap vector tiles via Leaflet.VectorGrid; the boundary, place, POI and label layers are never drawn.
  City labels come from CITIES in `app.js`. Do not switch to MapLibre, CARTO or Esri tiles.
- Design (approved): white header with a gear (Settings), white date cards with gray-black text, selected days get only a
  blue (#1a6fe0) outline, no "Any date" card. Categories menu behind the round button bottom-left; blue "+" (AI chat)
  bottom-right. Default map style is "White" (owner's choice); Warm, Colorful and Dark are in Settings.
- Pins: ONE color for all categories (default Graphite #3d454b; Gray-red and Slate blue in Settings → Pin color), with a
  white icon per category from icons.js. Don't go back to a color per category.

## AI chat ("+" button)
- The app's chat posts the owner's messages as comments on the open issue titled "AI chat" (using a GitHub key the
  owner saved in the app's Settings; it lives only on the phone).
- `tools/inbox.js` runs every 2 minutes on the home PC (Windows Task Scheduler task "Ma Osim AI inbox", via
  tools/run-hidden.vbs). It reads the public comments, and only when an owner comment has no reply it runs
  `claude -p` here (file edits + web only, no shell), then validates and pushes events.js + chat.json. Log: inbox.log.
- Replies live in chat.json: { replies: [ { to: <comment id>, at, text, cards: [{id,title,category,city,when,lat,lng}], options: [] } ] }.
- Only comments by kostakhrizman are handled; anyone else's are ignored.
- Settings → "Update to the latest version" reads version.json. When a new APK is built, set "apk" there to the new versionCode.

## Adding events from links
1. Fetch each link and read it. Many Israeli sites (ontopo, eventer, tickchak, leaan, Facebook events) are in Hebrew.
2. Extract: title (English) + title_he, kind ("event" if it has specific dates, "place" if it is an ongoing venue/restaurant),
   category (one key from CATEGORIES in app.js), start/end (YYYY-MM-DD), time (free text), start_time/end_time ("HH:MM",
   when clear; used by the Google Calendar button), venue, city, price, phone, url,
   a 1–2 sentence description in your own words.
3. Geocode to the EXACT venue (its own site, Waze/Google Maps listing), not the town centre. The app offers Waze and
   Google Maps navigation to lat/lng, so a wrong point sends the owner to the wrong place.
4. Append an object to `window.EVENTS` in `events.js`. Unique kebab-case id. Set `added` to today's date.
   Use the clean URL (drop fbclid, utm_*).
5. Unknown field → null; ambiguous dates or hours → say so in `time` and tell the user.
6. Commit and `git push` (the site updates in about a minute).
7. Reply with a one-line summary per link: title, category, date, city.

Remove past events only when the user asks ("clean up old events").
