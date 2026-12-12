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
    "id": "chinese-bao-buns-tel-aviv",
    "kind": "place",
    "category": "food",
    "title": "Chinese Bao Buns",
    "title_he": "דים סאם נווה שאנן (באו באנס)",
    "time": "Sun-Thu 11:30–21:00, Fri 10:00–21:00, Sat 07:00–21:00",
    "venue": "Chinese Bao Buns",
    "city": "Tel Aviv-Yafo",
    "phone": "054-2201586",
    "description": "Authentic, no-frills Chinese eatery tucked away in the Neve Sha'anan pedestrian mall, celebrated for classic handmade steamed bao buns, dumplings, and traditional homestyle dishes.",
    "lat": 32.058316,
    "lng": 34.780101,
    "added": "2026-12-12"
  },
  {
    "id": "kimiko-haifa",
    "kind": "place",
    "category": "food",
    "title": "Kimiko",
    "title_he": "קימיקו",
    "time": "Tue-Fri 19:00-22:30 (by reservation)",
    "venue": "Khatib 4",
    "city": "Haifa",
    "phone": "050-6852860",
    "url": "https://www.google.com/gasearch?hl=he-IL&cs=1&q=%D7%A7%D7%99%D7%9E%D7%A7%D7%95%20%D7%97%D7%99%D7%A4%D7%94&gs_ssp=eJwBTQCy_woNL2cvMTF5NHJkcGh6cTABOiUweDE1MWRiYjg3MTRmYWViNzE6MHg0MGM4OTU1ZWViOTFlMzE0ShPXp9eZ157Xp9eVINeX15nXpNeUgzgc6w&source=px.sh%2Fx%2Fgs%2Fm8%2F4#ebo=0",
    "description": "An intimate Japanese sushi bar by chef Kobi Shanan in downtown Haifa, focusing on high-end nigiri, sashimi, and temaki made with pristine fresh fish. Guests enjoy a minimalist design with bar seating directly overlooking the chef's precise preparation.",
    "lat": 32.81694,
    "lng": 34.99966,
    "added": "2026-12-12"
  },
  {
    "id": "asia-haketana-holon",
    "kind": "event",
    "category": "lecture",
    "title": "Asia HaKetana – Dumpling Workshops",
    "title_he": "אסיה הקטנה - סדנאות כיסונים",
    "time": "Every Tuesday 17:00–20:00 (some Thu & Fri too — see their calendar)",
    "venue": "Mikve Israel 32",
    "city": "Holon",
    "price": "315",
    "url": "https://asiahaktana.co.il/",
    "description": "Hands-on culinary workshops teaching the craft of Asian dumplings, dim sum, and gyoza led by pastry chef Roni Rivlin and Tal Philo. Hosted in an intimate home kitchen setting with step-by-step dough rolling, folding styles, and cooking methods.",
    "lat": 32.02766,
    "lng": 34.7807,
    "added": "2026-12-12",
    "phone": "058-5880047",
    "days": [
      "tue"
    ],
    "start_time": "17:00",
    "end_time": "20:00"
  },
  {
    "id": "mount-carmila",
    "kind": "place",
    "category": "nature",
    "title": "Mount Carmila",
    "title_he": "הר כרמילה",
    "venue": "Mount Carmila, Martyrs Forest",
    "city": "Beit Meir",
    "price": "0",
    "url": "https://he.wikipedia.org/wiki/%D7%94%D7%A8_%D7%9B%D7%A8%D7%9E%D7%99%D7%9C%D7%94",
    "description": "A scenic 599-meter peak situated in the western Jerusalem Mountains within the Martyrs Forest (Yaar HaKedoshim). The hiking trail ascends through Mediterranean woodland and pine groves, offering panoramic views over Nahal Kisalon and the coastal plain.",
    "lat": 31.7847,
    "lng": 35.0353,
    "added": "2026-12-12"
  }
];
