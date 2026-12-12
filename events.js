// Event & place data for the Israel Events map.
// Claude appends entries here when you give it links (see CLAUDE.md).
// Fields:
//   id        unique slug
//   kind      "event" (has dates) | "place" (ongoing venue, no dates)
//   title     display name (English)       title_he  Hebrew name (optional)
//   category  one of the keys in CATEGORIES (app.js)
//   start/end ISO dates "YYYY-MM-DD" (events only; end optional for one-day events)
//   time      free text, e.g. "20:30" or "Thu 09:00-12:00"
//   start_time/end_time  "HH:MM" when a clear start (and end) time is known; used for Google Calendar
//   venue, city, lat, lng
//   price, phone, url, description, added (date Claude added it)
window.EVENTS = [
  {
    "id": "logos-luiza-yad-hashmona",
    "kind": "place",
    "category": "food",
    "title": "Luiza Culinary Center – Logos Hotel",
    "title_he": "מרכז קולינרי לואיזה – מלון לוגוס יד השמונה",
    "time": "Thu 09:00–12:00 (hours on the page conflict, check before going)",
    "venue": "Logos Hotel",
    "city": "Yad HaShmona",
    "phone": "050-995-4040",
    "url": "https://ontopo.com/he/il/page/53664487",
    "description": "Chef-led culinary center (chef Nadav Melin) in a Scandinavian-style pine-wood hotel at about 700 m in the Judean Mountains. Focus on local, sustainable cooking. Book through Ontopo.",
    "lat": 31.8096,
    "lng": 35.0898,
    "added": "2026-12-11"
  },
  {
    "id": "hani-restaurant-abu-ghosh",
    "kind": "place",
    "category": "food",
    "title": "Hani Restaurant – Abu Ghosh",
    "title_he": "מסעדת האני – אבו גוש",
    "time": "Daily about 10:00–23:00 (from a directory listing, check before going)",
    "venue": "Hani Restaurant, Derech HaShalom",
    "city": "Abu Ghosh",
    "phone": "052-619-9669",
    "url": "https://www.facebook.com/HaniRestaurantAbuGosh/",
    "description": "Meat restaurant on the main road of Abu Ghosh, known for veal shawarma, kebab, falafel and hummus with plenty of salads. A branch of a Nazareth family business. Not kosher.",
    "lat": 31.8107,
    "lng": 35.1069,
    "added": "2026-12-12"
  },
  {
    "id": "cafe-yehoshua-jerusalem",
    "kind": "place",
    "category": "food",
    "title": "Cafe Yehoshua",
    "title_he": "קפה יהושע",
    "time": "Sun-Thu 08:00–00:00, Fri 08:00–15:00, Sat 18:30–00:00",
    "venue": "Derech Azza 17",
    "city": "Jerusalem",
    "phone": "02-5632898",
    "url": "https://www.cafeyehoshua.com",
    "description": "A beloved neighborhood cafe-bistro in Rehavia offering Israeli and American classics. It serves everything from hearty breakfasts and lunch deals to lively nighttime drinks and bar bites.",
    "lat": 31.772947,
    "lng": 35.214845,
    "added": "2026-12-12"
  }
];
