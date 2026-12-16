package io.github.kostakhrizman.maosim
import org.junit.Assert.assertEquals
import org.junit.Test
class ParseTest {
    @Test fun messy() {
        val t = "Here:\n```json\n{\"reply\":\"Added!\",\"add\":[{\"title\":\"Cooking workshop\",\"title_he\":\"סדנת אוכל\",\"start\":\"2026-12-20\",\"price\":250,\"lat\":\"31.9\",\"lng\":34.8,\"description\":null,},],\"remove\":[],\"options\":[]}\n```"
        val a = Gemini.parse(t)!!
        assertEquals("Added!", a.reply); assertEquals("250", a.add[0].price); assertEquals(31.9, a.add[0].lat!!, 0.0)
        assert(a.add[0].id.startsWith("cooking-workshop-2026-12-20"))
    }
}
class WeeklyTest {
    @Test fun tuesdays() {
        val e = Event(id = "w", title = "W", days = listOf("tue"), lat = 32.0, lng = 34.8, category = "lecture")
        assert(e.weekly && !e.isPlace)
        assert(e.onDay(java.time.LocalDate.of(2026, 12, 15))); assert(!e.onDay(java.time.LocalDate.of(2026, 12, 16)))
        Lang.he = false; assertEquals("Every Tue", whenText(e))
        Lang.he = true; assertEquals("כל יום ג׳", whenText(e))
        val a = Gemini.parse("{\"reply\":\"ok\",\"add\":[{\"title\":\"X\",\"days\":\"tue, thu\",\"lat\":1,\"lng\":2}]}")!!
        assertEquals(listOf("tue", "thu"), a.add[0].days)
    }
}
