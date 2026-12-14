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
    "start_time": "17:00",
    "end_time": "20:00",
    "venue": "Mikve Israel 32",
    "city": "Holon",
    "price": "315",
    "phone": "058-5880047",
    "url": "https://asiahaktana.co.il/",
    "description": "Hands-on culinary workshops teaching the craft of Asian dumplings, dim sum, and gyoza led by pastry chef Roni Rivlin and Tal Philo. Hosted in an intimate home kitchen setting with step-by-step dough rolling, folding styles, and cooking methods.",
    "lat": 32.02766,
    "lng": 34.7807,
    "added": "2026-12-12",
    "days": [
      "tue"
    ]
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
  },
  {
    "id": "cafe-nadi-jerusalem",
    "kind": "place",
    "category": "food",
    "title": "Cafe Nadi",
    "title_he": "קפה נאדי",
    "time": "א׳-ה׳ 07:00–23:00, ו׳ 07:00–14:00, שבת סגור",
    "venue": "קפה נאדי",
    "city": "Jerusalem",
    "phone": "02-625-1737",
    "url": "https://www.naadicafe.com/",
    "description": "מוסד ירושלמי ותיק ואהוב ברחוב הלל סמוך לכיכר החתולות, המציע ארוחות בוקר עשירות ומפנקות, קפה איכותי ואווירה שכונתית נעימה.",
    "lat": 31.77923,
    "lng": 35.220033,
    "added": "2026-12-13"
  },
  {
    "id": "koji-rosh-pina",
    "kind": "place",
    "category": "food",
    "title": "Koji",
    "title_he": "קוג'י",
    "time": "א'-ה' 12:00-23:00, מוצ\"ש 21:00-23:30, ו' סגור",
    "venue": "החלוצים 32",
    "city": "Rosh Pinna",
    "phone": "04-8707727",
    "url": "https://www.koji-sushi.co.il/",
    "description": "מסעדה יפנית כשרה וקצביית דגים במושבה ראש פינה, המתמחה בסושי איכותי מדגים מיושנים, ראמן ומנות יפניות מסורתיות.",
    "lat": 32.969333,
    "lng": 35.538103,
    "added": "2026-12-14"
  },
  {
    "id": "abu-zaid-haifa",
    "kind": "place",
    "category": "food",
    "title": "Abu Zaid Restaurant",
    "title_he": "מסעדת אבו זיד",
    "time": "א'-שבת 11:30-23:00",
    "venue": "העלייה השנייה 52",
    "city": "Haifa",
    "phone": "04-8523419",
    "url": "https://samak.co.il/",
    "description": "מסעדת דגים, פירות ים ובשרים ותיקה בשכונת בת גלים בחיפה, המציעה שולחן עמוס סלטים טריים ואווירה חמה ומשפחתית.",
    "lat": 32.832162,
    "lng": 34.978339,
    "added": "2026-12-14"
  },
  {
    "id": "givat-hamoreh-lookout",
    "kind": "place",
    "category": "nature",
    "title": "Givat HaMoreh Lookout & Accessible Trail",
    "title_he": "מצפה גבעת המורה והשביל הנגיש",
    "time": "פתוח תמיד",
    "venue": "מצפה גבעת המורה",
    "city": "Afula",
    "price": "חינם",
    "url": "https://www.kkl.org.il/",
    "description": "תצפית מרהיבה על עמק יזרעאל, עמק חרוד והר תבור, לצד שביל הליכה מעגלי ומונגש באורך כ-1.3 ק\"מ המתאים לעגלות ולילדים.",
    "lat": 32.616993,
    "lng": 35.348792,
    "added": "2026-12-14"
  },
  {
    "id": "koji-haifa",
    "kind": "place",
    "category": "food",
    "title": "Koji Haifa",
    "title_he": "קוג'י חיפה",
    "time": "א'–ה' 14:00–23:00, מוצ\"ש מ-20:00",
    "venue": "סירקין 32, שוק תלפיות",
    "city": "חיפה",
    "phone": "04-6666689",
    "url": "https://www.koji-sushi.co.il",
    "description": "מסעדה יפנית כשרה בשוק תלפיות מבית היוצר של קוג'י מראש פינה, המתמחה בדגים מיושנים, התססות יפניות מסורתיות, סושי מוקפד, ראמן ובאנים.",
    "lat": 32.808989,
    "lng": 35.001439,
    "added": "2026-12-14"
  }
];
