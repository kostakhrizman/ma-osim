package io.github.kostakhrizman.maosim

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Settings → "Update to the latest version": the site has a small JSON beside the APK ({built, size}, written by
 * tools/publish-apk.sh). When its build time is newer than this copy's, the APK is downloaded into the cache and
 * Android's own install screen opens (the user confirms there). The beta app (".beta") reads the beta files.
 */
object Updater {
    private fun name(c: Context) = if (c.packageName.endsWith(".beta")) "whats-next-beta" else "whats-next"

    class Info(val built: Long, val size: Long)

    suspend fun published(c: Context): Info? = withContext(Dispatchers.IO) {
        try {
            val h = URL(SITE + name(c) + ".json?t=" + System.currentTimeMillis()).openConnection() as HttpURLConnection
            h.connectTimeout = 10000; h.readTimeout = 15000; h.useCaches = false
            try { JSONObject(h.inputStream.bufferedReader().readText()).let { Info(it.optLong("built"), it.optLong("size")) } }
            finally { h.disconnect() }
        } catch (e: Exception) { null }
    }

    val built get() = BuildConfig.BUILT

    suspend fun download(c: Context, progress: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(c.cacheDir, "update").apply { mkdirs() }
        val f = File(dir, "app.apk"); val tmp = File(dir, "app.part")
        val h = URL(SITE + name(c) + ".apk?t=" + System.currentTimeMillis()).openConnection() as HttpURLConnection
        h.connectTimeout = 15000; h.readTimeout = 60000; h.useCaches = false
        h.setRequestProperty("Accept-Encoding", "identity")
        try {
            if (h.responseCode != 200) throw java.io.IOException("site answered " + h.responseCode)
            val total = h.contentLengthLong.takeIf { it > 0 }
            h.inputStream.use { input -> tmp.outputStream().use { out ->
                val buf = ByteArray(64 * 1024); var got = 0L; var shown = -1
                while (true) {
                    val n = input.read(buf); if (n < 0) break
                    out.write(buf, 0, n); got += n
                    if (total != null) { val pc = (got * 100 / total).toInt(); if (pc != shown) { shown = pc; progress(pc / 100f) } }
                }
            } }
        } finally { h.disconnect() }
        f.delete(); if (!tmp.renameTo(f)) throw java.io.IOException("couldn't save the file"); f
    }

    fun mayInstall(c: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || c.packageManager.canRequestPackageInstalls()) return true
        c.startActivity(Intent(AndroidSettings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + c.packageName))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return false
    }

    fun install(c: Context, apk: File) {
        val uri = FileProvider.getUriForFile(c, c.packageName + ".files", apk)
        c.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
