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
    id: "logos-luiza-yad-hashmona",
    kind: "place",
    title: "Luiza Culinary Center – Logos Hotel",
    title_he: "מרכז קולינרי לואיזה – מלון לוגוס יד השמונה",
    category: "food",
    start: null,
    end: null,
    time: "Thu 09:00–12:00 (hours on the page conflict, check before going)",
    venue: "Logos Hotel",
    city: "Yad HaShmona",
    lat: 31.8096,
    lng: 35.0898,
    price: null,
    phone: "050-995-4040",
    url: "https://ontopo.com/he/il/page/53664487",
    description: "Chef-led culinary center (chef Nadav Melin) in a Scandinavian-style pine-wood hotel at about 700 m in the Judean Mountains. Focus on local, sustainable cooking. Book through Ontopo.",
    added: "2026-12-11"
  },
  {
    id: "hani-restaurant-abu-ghosh",
    kind: "place",
    title: "Hani Restaurant – Abu Ghosh",
    title_he: "מסעדת האני – אבו גוש",
    category: "food",
    start: null,
    end: null,
    time: "Daily about 10:00–23:00 (from a directory listing, check before going)",
    venue: "Hani Restaurant, Derech HaShalom",
    city: "Abu Ghosh",
    lat: 31.8107,
    lng: 35.1069,
    price: null,
    phone: "052-619-9669",
    url: "https://www.facebook.com/HaniRestaurantAbuGosh/",
    description: "Meat restaurant on the main road of Abu Ghosh, known for veal shawarma, kebab, falafel and hummus with plenty of salads. A branch of a Nazareth family business. Not kosher.",
    added: "2026-12-12"
  }
];
