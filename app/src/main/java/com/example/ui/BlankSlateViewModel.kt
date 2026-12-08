package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.data.SearchSuggestionService
import com.example.data.UserPreferences
import com.example.model.AppScreen
import com.example.model.HistoryEntry
import com.example.model.QuickShortcut
import com.example.model.SearchEngine
import com.example.model.SearchUrlResolver
import com.example.model.SuggestionResult
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrowserSessionState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val searchQuery: String = "",
    val suggestions: SuggestionResult = SuggestionResult(),
    val isEngineMenuOpen: Boolean = false,
    val activeBrowserUrl: String = "",
    val activeBrowserTitle: String = "",
    val loadingProgress: Int = 0,
    val isPageLoading: Boolean = false,
    val canWebViewGoBack: Boolean = false,
    val webViewReloadTrigger: Int = 0
)

data class BlankSlateUiState(
    val preferences: UserPreferences = UserPreferences(),
    val session: BrowserSessionState = BrowserSessionState()
)

class BlankSlateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application.applicationContext)
    private val suggestionService = SearchSuggestionService()

    private val sessionState = MutableStateFlow(BrowserSessionState())
    private var suggestJob: Job? = null

    val uiState: StateFlow<BlankSlateUiState> = combine(
        repository.preferencesFlow,
        sessionState
    ) { prefs, session ->
        BlankSlateUiState(preferences = prefs, session = session)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BlankSlateUiState()
    )

    fun navigateTo(screen: AppScreen) {
        sessionState.update {
            it.copy(
                currentScreen = screen,
                isEngineMenuOpen = false,
                suggestions = SuggestionResult()
            )
        }
    }

    fun toggleEngineMenu(forceOpen: Boolean? = null) {
        sessionState.update { state ->
            val next = forceOpen ?: !state.isEngineMenuOpen
            state.copy(
                isEngineMenuOpen = next,
                suggestions = if (next) SuggestionResult() else state.suggestions
            )
        }
    }

    fun selectSearchEngine(engine: SearchEngine) {
        viewModelScope.launch {
            repository.setSearchEngine(engine)
        }
        val query = sessionState.value.searchQuery.trim()
        sessionState.update { it.copy(isEngineMenuOpen = false) }
        if (query.isNotEmpty() && uiState.value.preferences.liveSuggestionsEnabled) {
            triggerSuggestions(query, engine)
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        sessionState.update {
            it.copy(
                searchQuery = newQuery,
                isEngineMenuOpen = false
            )
        }

        suggestJob?.cancel()
        val trimmed = newQuery.trim()
        if (trimmed.isEmpty() || !uiState.value.preferences.liveSuggestionsEnabled) {
            sessionState.update { it.copy(suggestions = SuggestionResult()) }
            return
        }

        val currentEngine = uiState.value.preferences.selectedEngine
        suggestJob = viewModelScope.launch {
            delay(180)
            val result = suggestionService.fetchSuggestions(trimmed, currentEngine)
            sessionState.update { it.copy(suggestions = result) }
        }
    }

    private fun triggerSuggestions(query: String, engine: SearchEngine) {
        suggestJob?.cancel()
        suggestJob = viewModelScope.launch {
            val result = suggestionService.fetchSuggestions(query, engine)
            sessionState.update { it.copy(suggestions = result) }
        }
    }

    fun dismissOverlays() {
        sessionState.update {
            it.copy(
                isEngineMenuOpen = false,
                suggestions = SuggestionResult()
            )
        }
    }

    fun executeQuery(rawQuery: String = sessionState.value.searchQuery) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return

        val engine = uiState.value.preferences.selectedEngine
        val (targetUrl, isDirectUrl) = SearchUrlResolver.resolveTargetUrl(trimmed, engine)

        openUrlInBrowser(
            url = targetUrl,
            label = if (isDirectUrl) targetUrl else trimmed,
            isSearch = !isDirectUrl
        )
    }

    fun openUrlInBrowser(url: String, label: String = url, isSearch: Boolean = false) {
        val normalized = SearchUrlResolver.normalizeUrl(url)
        val engine = uiState.value.preferences.selectedEngine
        suggestJob?.cancel()

        sessionState.update {
            it.copy(
                currentScreen = AppScreen.BROWSER,
                isEngineMenuOpen = false,
                suggestions = SuggestionResult(),
                activeBrowserUrl = normalized,
                activeBrowserTitle = label,
                loadingProgress = 10,
                isPageLoading = true
            )
        }

        viewModelScope.launch {
            repository.recordVisit(
                entry = HistoryEntry(
                    title = label,
                    url = normalized,
                    engineId = engine.id,
                    timestampMillis = System.currentTimeMillis()
                ),
                isSearch = isSearch
            )
        }
    }

    fun onBrowserUrlChanged(url: String, title: String?) {
        sessionState.update {
            it.copy(
                activeBrowserUrl = url,
                activeBrowserTitle = title?.takeIf { t -> t.isNotBlank() } ?: it.activeBrowserTitle
            )
        }
    }

    fun onBrowserProgressChanged(progress: Int) {
        sessionState.update {
            it.copy(
                loadingProgress = progress,
                isPageLoading = progress in 1..99
            )
        }
    }

    fun onBrowserBackStateChanged(canGoBack: Boolean) {
        sessionState.update { it.copy(canWebViewGoBack = canGoBack) }
    }

    fun reloadBrowser() {
        sessionState.update { it.copy(webViewReloadTrigger = it.webViewReloadTrigger + 1) }
    }

    fun closeBrowserToHome() {
        sessionState.update {
            it.copy(
                currentScreen = AppScreen.HOME,
                activeBrowserUrl = "",
                activeBrowserTitle = "",
                loadingProgress = 0,
                isPageLoading = false,
                canWebViewGoBack = false
            )
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { repository.setThemePreference(theme) }
    }

    fun setLiveSuggestionsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setLiveSuggestionsEnabled(enabled) }
        if (!enabled) {
            sessionState.update { it.copy(suggestions = SuggestionResult()) }
        }
    }

    fun setJavaScriptEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setJavaScriptEnabled(enabled) }
    }

    fun setSaveHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSaveHistoryEnabled(enabled) }
    }

    fun updateProfile(name: String, bio: String) {
        viewModelScope.launch { repository.updateProfile(name, bio) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun addCustomShortcut(title: String, rawUrl: String) {
        val cleanTitle = title.trim()
        val cleanUrl = rawUrl.trim()
        if (cleanTitle.isEmpty() || cleanUrl.isEmpty()) return
        val normalized = SearchUrlResolver.normalizeUrl(cleanUrl)
        viewModelScope.launch {
            repository.addCustomShortcut(
                QuickShortcut(
                    id = "custom_${System.currentTimeMillis()}",
                    title = cleanTitle,
                    url = normalized
                )
            )
        }
    }

    fun removeCustomShortcut(id: String) {
        viewModelScope.launch { repository.removeCustomShortcut(id) }
    }
}
