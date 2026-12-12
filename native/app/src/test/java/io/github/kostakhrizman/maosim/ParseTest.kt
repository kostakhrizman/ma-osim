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
