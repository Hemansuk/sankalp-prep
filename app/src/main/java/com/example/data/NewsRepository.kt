package com.example.data

import android.util.Log
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.util.concurrent.TimeUnit

private const val TAG = "NewsRepository"

private data class FeedSpec(
    val source: String,
    val category: String,
    val url: String
)

private val INDIAN_NEWS_FEEDS = listOf(
    FeedSpec(
        source = "The Hindu",
        category = "National",
        url = "https://www.thehindu.com/news/national/feeder/default.rss"
    ),
    FeedSpec(
        source = "The Hindu",
        category = "Economy",
        url = "https://www.thehindu.com/business/Economy/feeder/default.rss"
    ),
    FeedSpec(
        source = "Indian Express",
        category = "National",
        url = "https://indianexpress.com/section/india/feed/"
    ),
    FeedSpec(
        source = "Livemint",
        category = "Policy",
        url = "https://www.livemint.com/rss/economy"
    )
)

private val GOVT_EXAM_FEEDS = listOf(
    FeedSpec(
        source = "PIB Official",
        category = "Govt Release",
        url = "https://pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3"
    ),
    FeedSpec(
        source = "Indian Express",
        category = "Govt Jobs",
        url = "https://indianexpress.com/section/jobs/feed/"
    ),
    FeedSpec(
        source = "Indian Express",
        category = "Education",
        url = "https://indianexpress.com/section/education/feed/"
    ),
    FeedSpec(
        source = "The Hindu",
        category = "Education",
        url = "https://www.thehindu.com/news/national/education/feeder/default.rss"
    ),
    FeedSpec(
        source = "The Hindu",
        category = "Careers",
        url = "https://www.thehindu.com/education/careers/feeder/default.rss"
    )
)

class NewsRepository {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchLiveIndianNews(maxPerFeed: Int = 10): Result<List<NewsArticle>> =
        withContext(Dispatchers.IO) {
            try {
                val results = coroutineScope {
                    INDIAN_NEWS_FEEDS.map { spec ->
                        async { fetchSingleFeed(spec, maxPerFeed) }
                    }.awaitAll()
                }
                val articles = results.flatten()
                    .distinctBy { it.title.trim().lowercase() }
                if (articles.isEmpty()) {
                    Result.failure(
                        IllegalStateException(
                            "Could not reach live Indian news feeds right now. Check connectivity or paste any headline below to generate AI exam questions."
                        )
                    )
                } else {
                    Result.success(articles)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed fetching live Indian news", e)
                Result.failure(e)
            }
        }

    suspend fun fetchLiveGovtUpdates(maxPerFeed: Int = 10): Result<List<NewsArticle>> =
        withContext(Dispatchers.IO) {
            try {
                val results = coroutineScope {
                    GOVT_EXAM_FEEDS.map { spec ->
                        async { fetchSingleFeed(spec, maxPerFeed) }
                    }.awaitAll()
                }
                val items = results.flatten()
                    .distinctBy { it.title.trim().lowercase() }
                if (items.isEmpty()) {
                    Result.failure(
                        IllegalStateException(
                            "Could not reach live government & recruitment feeds right now. Use the official apply links above or tap Retry."
                        )
                    )
                } else {
                    Result.success(items)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed fetching live govt updates", e)
                Result.failure(e)
            }
        }

    private fun fetchSingleFeed(spec: FeedSpec, maxItems: Int): List<NewsArticle> {
        return try {
            val request = Request.Builder()
                .url(spec.url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Android; SankalpPrep/1.0) AppleWebKit/537.36"
                )
                .header("Accept", "application/rss+xml, application/xml, text/xml")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "Feed ${spec.url} returned HTTP ${response.code}")
                    return emptyList()
                }
                val xml = response.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                parseRss(xml, spec, maxItems)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Skipping unreachable feed ${spec.source} (${spec.category}): ${e.message}")
            emptyList()
        }
    }

    private fun parseRss(xml: String, spec: FeedSpec, maxItems: Int): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()
        try {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(StringReader(xml))

            var eventType = parser.eventType
            var insideItem = false
            var title = ""
            var description = ""
            var link = ""
            var pubDate = ""
            var currentTag = ""

            while (eventType != XmlPullParser.END_DOCUMENT && articles.size < maxItems) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name.lowercase()
                        if (currentTag == "item" || currentTag == "entry") {
                            insideItem = true
                            title = ""
                            description = ""
                            link = ""
                            pubDate = ""
                        } else if (insideItem && currentTag == "link") {
                            val href = parser.getAttributeValue(null, "href")
                            if (!href.isNullOrBlank()) {
                                link = href
                            }
                        }
                    }

                    XmlPullParser.TEXT -> {
                        if (insideItem) {
                            val text = parser.text.orEmpty()
                            when (currentTag) {
                                "title" -> title += text
                                "description", "summary" -> description += text
                                "link" -> if (link.isBlank()) link += text
                                "pubdate", "updated", "published" -> pubDate += text
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        val endTag = parser.name.lowercase()
                        if (endTag == "item" || endTag == "entry") {
                            val cleanTitle = cleanText(title)
                            if (cleanTitle.isNotBlank()) {
                                val cleanDesc = cleanText(description)
                                    .ifBlank { "Tap to analyze this live ${spec.category.lowercase()} update and generate exam-style MCQs." }
                                val id = "news_${spec.source.hashCode()}_${cleanTitle.hashCode()}"
                                articles.add(
                                    NewsArticle(
                                        id = id,
                                        title = cleanTitle,
                                        summary = cleanDesc.take(280),
                                        source = spec.source,
                                        category = spec.category,
                                        publishedAt = formatPubDate(cleanText(pubDate)),
                                        link = cleanText(link)
                                    )
                                )
                            }
                            insideItem = false
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            Log.w(TAG, "RSS parse error for ${spec.url}: ${e.message}")
        }
        return articles
    }

    private fun cleanText(raw: String): String {
        val noCdata = raw.replace("<![CDATA[", "").replace("]]>", "")
        val noTags = noCdata.replace(Regex("<[^>]*>"), " ")
        return noTags
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun formatPubDate(raw: String): String {
        if (raw.isBlank()) return "Live Feed"
        val parts = raw.split(" ")
        return if (parts.size >= 4) {
            "${parts[1]} ${parts[2]} ${parts[3]}"
        } else {
            raw.take(18)
        }
    }
}
