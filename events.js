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
    "time": "ה׳ 09:00–12:00 (השעות באתר סותרות, כדאי לבדוק לפני)",
    "venue": "מלון לוגוס",
    "city": "Yad HaShmona",
    "phone": "050-995-4040",
    "url": "https://ontopo.com/he/il/page/53664487",
    "description": "מרכז קולינרי בהובלת השף נדב מלין, במלון עשוי עץ אורן בסגנון סקנדינבי בגובה כ-700 מ׳ בהרי יהודה. בישול מקומי ובר-קיימא. הזמנה דרך אונטופו.",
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
    "time": "א׳-ה׳ 11:30–21:00, ו׳ 10:00–21:00, שבת 07:00–21:00",
    "venue": "Chinese Bao Buns",
    "city": "Tel Aviv-Yafo",
    "phone": "054-2201586",
    "description": "מסעדה סינית אותנטית ופשוטה במדרחוב נווה שאנן, מפורסמת בבאו באנס מאודים בעבודת יד, כיסונים ומנות סיניות ביתיות.",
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
    "time": "ג׳-ו׳ 19:00–22:30 (בהזמנה מראש)",
    "venue": "חטיב 4",
    "city": "Haifa",
    "phone": "050-6852860",
    "url": "https://www.google.com/gasearch?hl=he-IL&cs=1&q=%D7%A7%D7%99%D7%9E%D7%A7%D7%95%20%D7%97%D7%99%D7%A4%D7%94&gs_ssp=eJwBTQCy_woNL2cvMTF5NHJkcGh6cTABOiUweDE1MWRiYjg3MTRmYWViNzE6MHg0MGM4OTU1ZWViOTFlMzE0ShPXp9eZ157Xp9eVINeX15nXpNeUgzgc6w&source=px.sh%2Fx%2Fgs%2Fm8%2F4#ebo=0",
    "description": "בר סושי יפני אינטימי של השף קובי שנן במרכז חיפה: ניגירי, סשימי וטמאקי מדגים טריים. עיצוב מינימליסטי וישיבה על הבר מול השף.",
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
    "time": "כל יום ג׳ 17:00–20:00 (לפעמים גם ה׳ ו-ו׳ — ראו את לוח הסדנאות שלהם)",
    "start_time": "17:00",
    "end_time": "20:00",
    "venue": "מקווה ישראל 32",
    "city": "Holon",
    "price": "315",
    "phone": "058-5880047",
    "url": "https://asiahaktana.co.il/",
    "description": "סדנאות בישול מעשיות להכנת כיסונים אסייתיים, דים סאם וגיוזה, בהנחיית קונדיטורית השף רוני ריבלין וטל פילו, במטבח ביתי אינטימי: רידוד בצק, שיטות קיפול ובישול.",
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
    "venue": "הר כרמילה, יער הקדושים",
    "city": "Beit Meir",
    "price": "0",
    "url": "https://he.wikipedia.org/wiki/%D7%94%D7%A8_%D7%9B%D7%A8%D7%9E%D7%99%D7%9C%D7%94",
    "description": "פסגה בגובה 599 מ׳ בהרי ירושלים המערביים, בתוך יער הקדושים. השביל עולה בין חורש ים-תיכוני ואורנים, עם תצפית רחבה על נחל כסלון ועל מישור החוף.",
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
    "city": "Haifa",
    "phone": "04-6666689",
    "url": "https://www.koji-sushi.co.il",
    "description": "מסעדה יפנית כשרה בשוק תלפיות מבית היוצר של קוג'י מראש פינה, המתמחה בדגים מיושנים, התססות יפניות מסורתיות, סושי מוקפד, ראמן ובאנים.",
    "lat": 32.808989,
    "lng": 35.001439,
    "added": "2026-12-14"
  }
];
