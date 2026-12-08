package com.example

import com.example.model.SearchEngine
import com.example.model.SearchUrlResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchUrlResolverTest {

    @Test
    fun `detects explicit http and https urls`() {
        assertTrue(SearchUrlResolver.isUrlInput("https://example.com"))
        assertTrue(SearchUrlResolver.isUrlInput("http://localhost:8080"))
    }

    @Test
    fun `detects bare domains and ignores search queries`() {
        assertTrue(SearchUrlResolver.isUrlInput("developer.android.com/compose"))
        assertTrue(SearchUrlResolver.isUrlInput("openai.com"))
        assertFalse(SearchUrlResolver.isUrlInput("jetpack compose material 3"))
        assertFalse(SearchUrlResolver.isUrlInput("weather"))
    }

    @Test
    fun `resolves urls and search engine queries accurately`() {
        val (urlTarget, isUrl) = SearchUrlResolver.resolveTargetUrl("example.org", SearchEngine.GOOGLE)
        assertTrue(isUrl)
        assertEquals("https://example.org", urlTarget)

        val (searchTarget, isSearchUrl) = SearchUrlResolver.resolveTargetUrl(
            "kotlin coroutines",
            SearchEngine.DUCKDUCKGO
        )
        assertFalse(isSearchUrl)
        assertTrue(searchTarget.startsWith("https://duckduckgo.com/?q="))
    }
}
