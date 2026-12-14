package com.allorder.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

/**
 * Resolves the REAL poster / book cover / show artwork for each title at runtime.
 *
 * Uses Wikipedia's single-call `generator=search` + `prop=pageimages` with
 * `pilicense=any` (required so fair-use movie posters & book covers are returned).
 * Results are cached in memory and persisted in SharedPreferences.
 */
object CoverResolver {

    const val USER_AGENT = "AllOrder/0.3 (Android; https://github.com/mjt28934/AllOrder)"
    private const val PREFS = "allorder_covers_v2"

    private val memoryCache = ConcurrentHashMap<String, String>()
    private val failedThisSession = ConcurrentHashMap.newKeySet<String>()
    private val concurrencyGate = Semaphore(4)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun cached(ctx: Context, entryId: String): String? {
        memoryCache[entryId]?.let { return it }
        val stored = prefs(ctx).getString(entryId, null)?.takeIf { it.isNotBlank() }
        if (stored != null) memoryCache[entryId] = stored
        return stored
    }

    private fun store(ctx: Context, entryId: String, url: String) {
        memoryCache[entryId] = url
        failedThisSession.remove(entryId)
        prefs(ctx).edit().putString(entryId, url).apply()
    }

    suspend fun resolve(ctx: Context, entry: Entry): String? {
        if (entry.coverUrl.isNotBlank()) return entry.coverUrl
        cached(ctx, entry.id)?.let { return it }
        if (entry.id in failedThisSession) return null

        return concurrencyGate.withPermit {
            cached(ctx, entry.id)?.let { return@withPermit it }
            repeat(2) { attempt ->
                val url = withContext(Dispatchers.IO) { fetchWikipediaPoster(entry) }
                if (!url.isNullOrBlank()) {
                    store(ctx, entry.id, url)
                    return@withPermit url
                }
                if (attempt == 0) kotlinx.coroutines.delay(900L)
            }
            failedThisSession.add(entry.id)
            null
        }
    }

    private fun httpGet(u: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(u).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 10000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    private fun cleanTitle(raw: String): String =
        raw.replace(Regex("\\s*\\((?:Book|Film|Series|Original Series|Netflix Series|Animated Series|Manga|Game|Live-Action|\\d{4}(?:\\s+(?:film|novel|Game))?)\\)\\s*$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("^LOTR:\\s*", RegexOption.IGNORE_CASE), "The Lord of the Rings: ")
            .replace(Regex("\\s*—.*$"), "")
            .trim()

    private fun searchQueries(entry: Entry): List<String> {
        val base = cleanTitle(entry.title)
        val typeHint = when (entry.type) {
            MediaType.MOVIE -> "${entry.year} film"
            MediaType.BOOK -> "novel"
            MediaType.COMIC -> "comic"
            MediaType.ANIMATION -> "animated film"
            MediaType.CARTOON -> "TV series"
            MediaType.SERIES -> "TV series"
            MediaType.GAME -> "video game"
        }
        val queries = mutableListOf(
            "$base $typeHint",
            base
        )
        // If title has a colon (e.g. "Episode IV: A New Hope"), also try the subtitle
        val afterColon = base.substringAfter(":", "").trim()
        if (afterColon.length >= 4 && afterColon != base) {
            queries.add("$afterColon $typeHint")
        }
        return queries.distinct()
    }

    private fun isUsablePoster(url: String): Boolean {
        if (url.isBlank()) return false
        val lower = url.lowercase()
        if (lower.endsWith(".svg") || lower.contains(".svg/")) return false
        val badTokens = listOf("no_image", "disambiguation", "question_book", "symbol_", "flag_of_", "commons-logo", "wiki_letter")
        return badTokens.none { it in lower }
    }

    private fun fetchWikipediaPoster(entry: Entry): String? {
        for (query in searchQueries(entry)) {
            val apiUrl = "https://en.wikipedia.org/w/api.php?action=query" +
                "&generator=search&gsrsearch=${enc(query)}&gsrlimit=4" +
                "&prop=pageimages&piprop=thumbnail&pilicense=any&pithumbsize=500&format=json"
            val json = httpGet(apiUrl) ?: continue
            val pagesObj = try {
                JSONObject(json).optJSONObject("query")?.optJSONObject("pages")
            } catch (_: Exception) {
                null
            } ?: continue

            // Sort returned pages by Wikipedia's relevance `index`
            val pages = mutableListOf<Pair<Int, String>>()
            val keys = pagesObj.keys()
            while (keys.hasNext()) {
                val page = pagesObj.optJSONObject(keys.next()) ?: continue
                val index = page.optInt("index", 999)
                val thumb = page.optJSONObject("thumbnail")?.optString("source").orEmpty()
                val cleanUrl = thumb.substringBefore("?")
                if (isUsablePoster(cleanUrl)) {
                    pages.add(index to cleanUrl)
                }
            }
            val best = pages.minByOrNull { it.first }?.second
            if (!best.isNullOrBlank()) return best
        }
        return null
    }
}
