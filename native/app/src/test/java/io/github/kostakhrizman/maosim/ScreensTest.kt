package io.github.kostakhrizman.maosim

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pictures of the screens on the PC (the map itself is MapLibre's native view and is left out here; it's checked on
 * the phone). Made-up sample events. ./gradlew.bat recordRoborazziDebug -> app/build/outputs/roborazzi
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-xxhdpi")
class ScreensTest {
    @get:Rule val compose = createComposeRule()
    private val out = "build/outputs/roborazzi"

    private fun sample(): List<Event> {
        val d = today()
        return listOf(
            Event("a", "event", "music", "Jazz evening at the cultural center", start = d.plusDays(2).toString(), startTime = "20:00", city = "Modi'in", venue = "Cultural center", price = "Free", lat = 31.9, lng = 35.0, description = "An evening of jazz standards with a local trio."),
            Event("b", "event", "festival", "Wine festival", start = d.plusDays(2).toString(), end = d.plusDays(4).toString(), city = "Gush Etzion", lat = 31.65, lng = 35.12),
            Event("c", "place", "food", "Logos restaurant", city = "Yad HaShmona", phone = "050-000-0000", lat = 31.8, lng = 35.09, time = "Thu 09:00–12:00"),
            Event("d", "event", "nature", "Spring flowers hike", start = d.plusDays(5).toString(), city = "Shiloh", lat = 32.05, lng = 35.29),
        )
    }
    private fun state(): AppState {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        return AppState(Prefs(ctx), sample())
    }
    private fun shot(name: String, st: AppState) {
        compose.setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Ui.accent)) { androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides if (Lang.he) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr) { androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalTextStyle provides androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (Lang.he) androidx.compose.ui.text.style.TextAlign.Right else androidx.compose.ui.text.style.TextAlign.Left)) { WhatsNextApp(st, showMap = false) } } } }
        compose.mainClock.advanceTimeBy(1000)
        compose.onRoot().captureRoboImage("$out/$name.png")
    }

    @Test fun main() = shot("1-main", state())
    @Test fun datePicked() = shot("2-date", state().apply { a = 2 })
    @Test fun detail() = shot("3-detail", state().apply { a = 2; detail = events[0]; panel = "detail" })
    @Test fun settings() = shot("4-settings", state().apply { panel = "settings" })
    @Test fun categories() = shot("5-categories", state().apply { panel = "menu" })
    @Test fun chat() = shot("6-chat", state().apply { panel = "chat" })
    @Test fun nearPanel() = shot("7-near", state().apply { near = Near("Modiin-Maccabim-Reut, Israel", 31.9, 35.0); panel = "near" })
    @Test fun nearOn() = shot("8-near-on", state().apply { near = Near("Modiin-Maccabim-Reut, Israel", 31.9, 35.0) })
}
