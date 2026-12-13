package com.allorder.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Resolves the REAL poster / cover image for a title at runtime.
 *
 * Order:
 *  1. A hardcoded coverUrl on the entry (TMDB), if present.
 *  2. Cache on disk (SharedPreferences) from a previous successful lookup.
 *  3. Live lookup on Wikipedia: search for the title, then fetch that
 *     article's page image (the official poster / book cover).
 *
 * Everything fails soft to null -> the UI shows a styled placeholder,
 * so the app still works fully offline or on blocked networks.
 */
object CoverResolver {

    private const val PREFS = "allorder_covers"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun cached(ctx: Context, entryId: String): String? =
        prefs(ctx).getString(entryId, null)?.takeIf { it.isNotBlank() }

    private fun store(ctx: Context, entryId: String, url: String) {
        prefs(ctx).edit().putString(entryId, url).apply()
    }

    suspend fun resolve(ctx: Context, entry: Entry): String? {
        if (entry.coverUrl.isNotBlank()) return entry.coverUrl
        cached(ctx, entry.id)?.let { return it }
        // A few patient attempts — slow/blocked networks often succeed on a retry.
        repeat(3) { attempt ->
            val url = withContext(Dispatchers.IO) { fetchWikipediaImage(entry) }
            if (!url.isNullOrBlank()) {
                store(ctx, entry.id, url)
                return url
            }
            if (attempt < 2) kotlinx.coroutines.delay(1500L * (attempt + 1))
        }
        return null
    }

    private fun httpGet(u: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(u).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12000
                readTimeout = 12000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "AllOrder/1.0 (Android)")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) conn.inputStream.bufferedReader().use { it.readText() }
            else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    // Try a few title variants likely to hit the right Wikipedia article.
    private fun titleVariants(entry: Entry): List<String> {
        val t = entry.title
        val suffix = when (entry.type) {
            MediaType.MOVIE -> listOf("film")
            MediaType.BOOK -> listOf("novel", "book")
            MediaType.SERIES, MediaType.CARTOON, MediaType.ANIMATION -> listOf("TV series")
            MediaType.COMIC -> listOf("comic")
        }
        val out = mutableListOf(t)
        // Strip a leading "Episode I:" / "Star Wars: " style prefix for a cleaner search
        val short = t.substringAfter(":").trim()
        if (short.isNotBlank() && short != t) out.add(short)
        suffix.forEach { out.add("$t ($it)") }
        return out.distinct()
    }

    private fun fetchWikipediaImage(entry: Entry): String? {
        for (variant in titleVariants(entry)) {
            // 1) Search Wikipedia for the best-matching article
            val searchUrl = "https://en.wikipedia.org/w/api.php?action=query&list=search" +
                "&srsearch=${enc(variant)}&srlimit=3&format=json"
            val searchJson = httpGet(searchUrl) ?: continue
            val hits = try {
                JSONObject(searchJson).getJSONObject("query").getJSONArray("search")
            } catch (_: Exception) { continue }

            for (i in 0 until hits.length()) {
                val pageId = hits.optJSONObject(i)?.optInt("pageid", -1) ?: -1
                if (pageId <= 0) continue
                // 2) Fetch that article's lead image (real poster / cover)
                val imgUrl = "https://en.wikipedia.org/w/api.php?action=query" +
                    "&prop=pageimages&piprop=thumbnail&pithumbsize=500" +
                    "&pageids=$pageId&format=json"
                val imgJson = httpGet(imgUrl) ?: continue
                val pages = try {
                    JSONObject(imgJson).getJSONObject("query").getJSONObject("pages")
                } catch (_: Exception) { continue }
                val page = pages.optJSONObject(pageId.toString()) ?: continue
                val thumb = page.optJSONObject("thumbnail")?.optString("source").orEmpty()
                // Skip generic placeholder images Wikipedia sometimes returns
                if (thumb.isNotBlank() && !thumb.contains("No_image", true) &&
                    !thumb.contains("disambiguation", true)
                ) return thumb
            }
        }
        return null
    }
}
