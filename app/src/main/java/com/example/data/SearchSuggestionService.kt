package com.example.data

import com.example.model.SearchEngine
import com.example.model.SearchUrlResolver
import com.example.model.SuggestionResult
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray

class SearchSuggestionService {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(1200, TimeUnit.MILLISECONDS)
        .readTimeout(1200, TimeUnit.MILLISECONDS)
        .callTimeout(1500, TimeUnit.MILLISECONDS)
        .build()

    suspend fun fetchSuggestions(query: String, engine: SearchEngine): SuggestionResult {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return SuggestionResult()

        if (SearchUrlResolver.isUrlInput(trimmed)) {
            return SuggestionResult(
                items = listOf(SearchUrlResolver.normalizeUrl(trimmed)),
                isDirectUrl = true
            )
        }

        val remoteItems = withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url(engine.buildSuggestUrl(trimmed))
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) BlankSlate/1.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use emptyList()
                    val body = response.body?.string().orEmpty()
                    parseOpenSearchJson(body)
                }
            }.getOrDefault(emptyList())
        }

        val finalItems = if (remoteItems.isNotEmpty()) {
            remoteItems.take(5)
        } else {
            fallbackSuggestions(trimmed)
        }
        return SuggestionResult(items = finalItems, isDirectUrl = false)
    }

    private fun parseOpenSearchJson(body: String): List<String> {
        if (body.isBlank()) return emptyList()
        val root = JSONArray(body)
        if (root.length() < 2) return emptyList()
        val suggestionsArray = root.optJSONArray(1) ?: return emptyList()
        return buildList {
            for (i in 0 until suggestionsArray.length()) {
                val value = suggestionsArray.optString(i).trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }

    private fun fallbackSuggestions(query: String): List<String> = listOf(
        query,
        "$query official site",
        "$query news",
        "$query guide"
    )
}
