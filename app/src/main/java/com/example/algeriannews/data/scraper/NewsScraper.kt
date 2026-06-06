package com.example.algeriannews.data.scraper

import android.util.Log
import java.net.URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Comment
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

private const val TAG = "NewsScraper"

class NewsScraper(
    private val client: OkHttpClient = OkHttpClient()
) {
    suspend fun fetchHtml(url: String): String = withContext(Dispatchers.IO) {
        Log.d(TAG, "Fetching HTML: $url")

        val request = Request.Builder()
            .url(url)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "fr-FR,fr;q=0.9,en;q=0.8")
            .header(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36"
            )
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "Request failed with HTTP ${response.code}: $url")
                error("Request failed with HTTP ${response.code}: $url")
            }

            response.body?.string().orEmpty().also { html ->
                if (html.isBlank()) {
                    Log.w(TAG, "Empty HTML response: $url")
                }
            }
        }
    }

    fun cleanText(value: String): String {
        return Jsoup.parse(value)
            .text()
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun findHomepageArticles(source: NewsSource, homeHtml: String): List<ScrapedArticleLink> {
        if (homeHtml.isBlank()) {
            Log.w(TAG, "Skipping empty homepage for ${source.name}")
            return emptyList()
        }

        val document = Jsoup.parse(homeHtml, source.homeUrl)
        val elements = selectHomepageLinks(document, source)
        val seenLinks = mutableSetOf<String>()
        val articles = mutableListOf<ScrapedArticleLink>()

        elements.forEach { element ->
            val title = cleanText(element.text())
            if (title.isBlank()) {
                return@forEach
            }

            val articleUrl = normalizeArticleUrl(element.attr("abs:href"))
            if (
                articleUrl.isBlank() ||
                !sourceMatchesUrl(source, articleUrl) ||
                !seenLinks.add(articleUrl)
            ) {
                return@forEach
            }

            articles += ScrapedArticleLink(
                title = title,
                link = articleUrl
            )
        }

        Log.d(TAG, "Found ${articles.size} homepage articles for ${source.name}")
        return articles
    }

    fun findLatestArticle(source: NewsSource, homeHtml: String): ScrapedArticleLink? {
        return findHomepageArticles(source, homeHtml).firstOrNull()
    }

    fun extractArticleDetails(source: NewsSource, articleHtml: String): Pair<String, String> {
        if (articleHtml.isBlank()) {
            Log.w(TAG, "Skipping empty article page for ${source.name}")
            return "" to ""
        }

        val document = Jsoup.parse(articleHtml, source.homeUrl)
        removeUnwantedElements(document)

        val title = source.titleSelectors
            .firstNotNullOfOrNull { selector ->
                document.select(selector)
                    .firstNotNullOfOrNull { element -> cleanText(element.text()).takeIf { it.isNotBlank() } }
            }
            .orEmpty()

        val content = source.contentSelectors
            .firstNotNullOfOrNull { selector ->
                extractContent(document.select(selector)).takeIf { it.isNotBlank() }
            }
            .orEmpty()

        if (title.isBlank() || content.isBlank()) {
            Log.w(
                TAG,
                "Article extraction returned empty data for ${source.name}: titleBlank=${title.isBlank()}, contentBlank=${content.isBlank()}"
            )
        }

        return title to content
    }

    fun sourceMatchesUrl(source: NewsSource, url: String): Boolean {
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        val host = uri.host?.lowercase()?.removePrefix("www.") ?: return false
        val sourceHost = source.domain.lowercase().removePrefix("www.")

        if (!host.equals(sourceHost, ignoreCase = true)) {
            return false
        }

        val path = uri.path.takeUnless { it.isNullOrBlank() } ?: "/"
        val normalizedPath = if (path.endsWith("/")) path else "$path/"

        if (path in source.blockedPaths || normalizedPath in source.blockedPaths) {
            return false
        }

        return source.articlePathRegex.matches(path) ||
            source.articlePathRegex.matches(normalizedPath)
    }

    private fun selectHomepageLinks(document: Document, source: NewsSource): List<Element> {
        val selector = source.linkSelectors
            .takeIf { it.isNotEmpty() }
            ?.joinToString(separator = ",")
            .orEmpty()

        val sourceSpecificElements = if (selector.isBlank()) {
            emptyList()
        } else {
            runCatching { document.select(selector).toList() }
                .onFailure { error -> Log.w(TAG, "Invalid link selector for ${source.name}: $selector", error) }
                .getOrDefault(emptyList())
        }

        if (sourceSpecificElements.isNotEmpty()) {
            return sourceSpecificElements
        }

        Log.d(TAG, "Falling back to all links for ${source.name}")
        return document.select("a").toList()
    }

    private fun normalizeArticleUrl(url: String): String {
        if (url.isBlank()) {
            return ""
        }

        return runCatching {
            val uri = URI(url)
            URI(uri.scheme, uri.authority, uri.path.orEmpty(), uri.query, null).toString()
        }.getOrDefault(url)
    }

    private fun removeUnwantedElements(document: Document) {
        document.select(
            listOf(
                "script",
                "style",
                "iframe",
                "nav",
                "aside",
                "form",
                ".comments",
                "#comments",
                "[class*=comments]",
                "[id*=comments]",
                "[class*=related]",
                "[id*=related]",
                ".ads",
                ".ad",
                "#ads",
                "#ad",
                "[class*=ads]",
                "[id*=ads]",
                "[class*=advertisement]",
                "[id*=advertisement]",
                ".sharedaddy",
                "#sharedaddy",
                "[class*=sharedaddy]",
                "[id*=sharedaddy]",
                "component",
                ".component",
                "#component",
                "[class*=component]",
                "[id*=component]",
                ".code-block",
                "#code-block",
                "[class*=code-block]",
                "[id*=code-block]",
                ".a-lire-box",
                "#a-lire-box",
                "[class*=a-lire-box]",
                "[id*=a-lire-box]"
            ).joinToString(separator = ",")
        ).remove()

        document.select("*").forEach { element ->
            element.childNodes()
                .filterIsInstance<Comment>()
                .forEach { comment -> comment.remove() }
        }
    }

    private fun extractContent(elements: List<Element>): String {
        if (elements.isEmpty()) {
            return ""
        }

        val paragraphs = elements
            .flatMap { element -> element.select("p") }
            .mapNotNull { paragraph -> cleanText(paragraph.text()).takeIf { it.isNotBlank() } }

        if (paragraphs.isNotEmpty()) {
            return paragraphs.joinToString(separator = "\n\n")
        }

        return cleanText(elements.joinToString(separator = " ") { element -> element.text() })
    }
}
