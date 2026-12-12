package io.github.kostakhrizman.maosim

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

class MainActivity : ComponentActivity() {
    private var state: AppState? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = Prefs(this)
        Lang.he = prefs.he
        setContent {
            val st = remember { AppState(prefs, EventsRepo.cached(this)).also { state = it; shared(intent, it) } }
            MaterialTheme(colorScheme = lightColorScheme(primary = Ui.accent)) {
                CompositionLocalProvider(LocalLayoutDirection provides if (Lang.he) LayoutDirection.Rtl else LayoutDirection.Ltr) { androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalTextStyle provides androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (Lang.he) androidx.compose.ui.text.style.TextAlign.Right else androidx.compose.ui.text.style.TextAlign.Left)) { WhatsNextApp(st) } }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        state?.let { shared(intent, it) }
    }

    /** A link or text shared into the app from another app: the AI chat opens with it typed in. */
    private fun shared(i: Intent?, st: AppState) {
        if (i?.action != Intent.ACTION_SEND) return
        val text = listOfNotNull(i.getStringExtra(Intent.EXTRA_SUBJECT), i.getStringExtra(Intent.EXTRA_TEXT))
            .distinct().joinToString("\n").trim()
        if (text.isEmpty()) return
        st.draft = text; st.panel = "chat"
    }
}
