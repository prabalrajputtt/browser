package com.example.model

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

enum class SearchEngine(
    val id: String,
    val displayName: String,
    val shortBadge: String,
    val searchUrlPrefix: String,
    val suggestUrlPrefix: String
) {
    GOOGLE(
        id = "google",
        displayName = "Google",
        shortBadge = "G",
        searchUrlPrefix = "https://www.google.com/search?q=",
        suggestUrlPrefix = "https://suggestqueries.google.com/complete/search?client=firefox&q="
    ),
    DUCKDUCKGO(
        id = "duckduckgo",
        displayName = "DuckDuckGo",
        shortBadge = "D",
        searchUrlPrefix = "https://duckduckgo.com/?q=",
        suggestUrlPrefix = "https://duckduckgo.com/ac/?type=list&q="
    ),
    BING(
        id = "bing",
        displayName = "Bing",
        shortBadge = "B",
        searchUrlPrefix = "https://www.bing.com/search?q=",
        suggestUrlPrefix = "https://api.bing.com/osjson.aspx?query="
    ),
    BRAVE(
        id = "brave",
        displayName = "Brave Search",
        shortBadge = "Br",
        searchUrlPrefix = "https://search.brave.com/search?q=",
        suggestUrlPrefix = "https://search.brave.com/api/suggest?q="
    );

    fun buildSearchUrl(query: String): String =
        searchUrlPrefix + encodeQuery(query)

    fun buildSuggestUrl(query: String): String =
        suggestUrlPrefix + encodeQuery(query)

    private fun encodeQuery(query: String): String =
        URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name()).replace("+", "%20")

    companion object {
        fun fromId(id: String?): SearchEngine =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GOOGLE
    }
}

object SearchUrlResolver {
    private val schemeRegex = Regex("^https?://", RegexOption.IGNORE_CASE)
    private val domainRegex = Regex(
        "^(?:[a-z0-9-]+\\.)+(?:com|in|org|net|io|co|edu|gov|dev|ai|app|me|info|biz|uk|us|de|fr|jp|ca|au|xyz|tech|online|site|store|blog)(?:[/?#:]\\S*)?$",
        RegexOption.IGNORE_CASE
    )
    private val whitespaceRegex = Regex("\\s")

    fun isUrlInput(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || whitespaceRegex.containsMatchIn(trimmed)) return false
        if (schemeRegex.containsMatchIn(trimmed)) return true
        return domainRegex.matches(trimmed)
    }

    fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        return if (schemeRegex.containsMatchIn(trimmed)) trimmed else "https://$trimmed"
    }

    fun resolveTargetUrl(raw: String, engine: SearchEngine): Pair<String, Boolean> {
        val trimmed = raw.trim()
        return if (isUrlInput(trimmed)) {
            normalizeUrl(trimmed) to true
        } else {
            engine.buildSearchUrl(trimmed) to false
        }
    }
}
