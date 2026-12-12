package io.github.kostakhrizman.maosim

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

/**
 * The AI chat, same channel as the web app: messages are comments on the open issue "AI chat" in the repo
 * (posted with the user's GitHub key, kept only on the phone). Claude on the home computer reads them and writes
 * its replies into chat.json in the repo; they are read back here.
 */
@Serializable
data class ChatReply(val to: Long, val at: String? = null, val text: String = "", val cards: List<Event> = emptyList(), val options: List<String> = emptyList())

@Serializable
data class ChatFile(val replies: List<ChatReply> = emptyList())

data class Comment(val id: Long, val body: String, val at: Instant)

class GitHubError(msg: String) : Exception(msg)

class ChatApi(private val key: () -> String, private val issueGet: () -> Int, private val issueSet: (Int) -> Unit) {

    private fun call(path: String, method: String = "GET", body: String? = null, accept: String = "application/vnd.github+json"): String {
        val h = URL("https://api.github.com$path").openConnection() as HttpURLConnection
        h.requestMethod = method; h.connectTimeout = 10000; h.readTimeout = 20000; h.useCaches = false
        h.setRequestProperty("Accept", accept)
        h.setRequestProperty("Authorization", "Bearer " + key())
        h.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        h.setRequestProperty("User-Agent", "whats-next-app")
        if (body != null) {
            h.doOutput = true; h.setRequestProperty("Content-Type", "application/json")
            h.outputStream.use { it.write(body.toByteArray()) }
        }
        try {
            val code = h.responseCode
            if (code !in 200..299) {
                val why = runCatching { json.parseToJsonElement(h.errorStream.bufferedReader().readText()).jsonObject["message"]?.jsonPrimitive?.content }.getOrNull() ?: ""
                throw GitHubError(when (code) {
                    401 -> "The GitHub key is not valid (maybe expired). Paste it again in Settings."
                    403, 404 -> "GitHub refused ($code: $why). The key needs ma-osim with Issues: Read and write."
                    else -> "GitHub error $code $why"
                })
            }
            return h.inputStream.bufferedReader().readText()
        } catch (e: java.io.IOException) {
            throw GitHubError("No connection. Try again in a moment.")
        } finally { h.disconnect() }
    }

    private fun issue(): Int {
        issueGet().takeIf { it > 0 }?.let { return it }
        val list = json.parseToJsonElement(call("/repos/$REPO/issues?state=open&creator=$OWNER&per_page=50")).jsonArray
        val found = list.firstOrNull { it.jsonObject["title"]?.jsonPrimitive?.content == "AI chat" }
        val n = found?.jsonObject?.get("number")?.jsonPrimitive?.content?.toInt()
            ?: json.parseToJsonElement(call("/repos/$REPO/issues", "POST", JsonObject(mapOf(
                "title" to JsonPrimitive("AI chat"),
                "body" to JsonPrimitive("Messages from the What's Next app. Claude on the home computer reads them and replies in the app."),
            )).toString())).jsonObject["number"]!!.jsonPrimitive.content.toInt()
        issueSet(n)
        return n
    }

    /** My messages of the last 30 days and Claude's replies. */
    suspend fun load(): Pair<List<Comment>, List<ChatReply>> = withContext(Dispatchers.IO) {
        val n = issue()
        val since = Instant.now().minusSeconds(30L * 86400).toString()
        val all = json.parseToJsonElement(call("/repos/$REPO/issues/$n/comments?per_page=100&since=$since")).jsonArray
        val mine = all.mapNotNull { el ->
            val o = el.jsonObject
            val login = (o["user"] as? JsonObject)?.get("login")?.jsonPrimitive?.content ?: return@mapNotNull null
            if (!login.equals(OWNER, ignoreCase = true)) return@mapNotNull null
            Comment(o["id"]!!.jsonPrimitive.longOrNull ?: 0, o["body"]?.jsonPrimitive?.content ?: "",
                runCatching { Instant.parse(o["created_at"]!!.jsonPrimitive.content) }.getOrDefault(Instant.now()))
        }
        val replies = runCatching {
            json.decodeFromString<ChatFile>(call("/repos/$REPO/contents/chat.json", accept = "application/vnd.github.raw+json")).replies
        }.getOrDefault(emptyList())
        mine to replies
    }

    suspend fun send(text: String) = withContext(Dispatchers.IO) {
        val n = issue()
        call("/repos/$REPO/issues/$n/comments", "POST", JsonObject(mapOf("body" to JsonPrimitive(text))).toString())
        Unit
    }
}

