package io.github.kostakhrizman.maosim

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.remember

class MainActivity : ComponentActivity() {
    private var state: AppState? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = Prefs(this)
        setContent {
            val st = remember { AppState(prefs, EventsRepo.cached(this)).also { state = it; shared(intent, it) } }
            MaterialTheme(colorScheme = lightColorScheme(primary = Ui.accent)) { WhatsNextApp(st) }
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
