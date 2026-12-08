package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.HistoryEntry
import com.example.model.QuickShortcut
import com.example.model.SearchEngine
import com.example.model.ShortcutIconType
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "blank_slate_preferences"
)

data class UserPreferences(
    val selectedEngine: SearchEngine = SearchEngine.GOOGLE,
    val themePreference: ThemePreference = ThemePreference.DARK,
    val liveSuggestionsEnabled: Boolean = true,
    val javaScriptEnabled: Boolean = true,
    val saveHistoryEnabled: Boolean = true,
    val profileName: String = "Explorer",
    val profileBio: String = "Minimalist web navigator",
    val totalSearches: Int = 0,
    val history: List<HistoryEntry> = emptyList(),
    val customShortcuts: List<QuickShortcut> = emptyList()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_ENGINE = stringPreferencesKey("blank_slate_search_engine")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val LIVE_SUGGESTIONS = booleanPreferencesKey("live_suggestions_enabled")
        val JAVASCRIPT_ENABLED = booleanPreferencesKey("javascript_enabled")
        val SAVE_HISTORY = booleanPreferencesKey("save_history_enabled")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_BIO = stringPreferencesKey("profile_bio")
        val TOTAL_SEARCHES = intPreferencesKey("total_searches")
        val HISTORY_JSON = stringPreferencesKey("history_json")
        val CUSTOM_SHORTCUTS_JSON = stringPreferencesKey("custom_shortcuts_json")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            selectedEngine = SearchEngine.fromId(prefs[Keys.SELECTED_ENGINE]),
            themePreference = prefs[Keys.THEME_PREFERENCE]?.let { raw ->
                ThemePreference.entries.firstOrNull { it.name == raw }
            } ?: ThemePreference.DARK,
            liveSuggestionsEnabled = prefs[Keys.LIVE_SUGGESTIONS] ?: true,
            javaScriptEnabled = prefs[Keys.JAVASCRIPT_ENABLED] ?: true,
            saveHistoryEnabled = prefs[Keys.SAVE_HISTORY] ?: true,
            profileName = prefs[Keys.PROFILE_NAME]?.ifBlank { "Explorer" } ?: "Explorer",
            profileBio = prefs[Keys.PROFILE_BIO]?.ifBlank { "Minimalist web navigator" }
                ?: "Minimalist web navigator",
            totalSearches = prefs[Keys.TOTAL_SEARCHES] ?: 0,
            history = decodeHistory(prefs[Keys.HISTORY_JSON]),
            customShortcuts = decodeShortcuts(prefs[Keys.CUSTOM_SHORTCUTS_JSON])
        )
    }

    suspend fun setSearchEngine(engine: SearchEngine) {
        context.dataStore.edit { it[Keys.SELECTED_ENGINE] = engine.id }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME_PREFERENCE] = theme.name }
    }

    suspend fun setLiveSuggestionsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LIVE_SUGGESTIONS] = enabled }
    }

    suspend fun setJavaScriptEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.JAVASCRIPT_ENABLED] = enabled }
    }

    suspend fun setSaveHistoryEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SAVE_HISTORY] = enabled }
    }

    suspend fun updateProfile(name: String, bio: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_NAME] = name.trim().ifBlank { "Explorer" }
            prefs[Keys.PROFILE_BIO] = bio.trim().ifBlank { "Minimalist web navigator" }
        }
    }

    suspend fun recordVisit(entry: HistoryEntry, isSearch: Boolean) {
        context.dataStore.edit { prefs ->
            if (isSearch) {
                prefs[Keys.TOTAL_SEARCHES] = (prefs[Keys.TOTAL_SEARCHES] ?: 0) + 1
            }
            val saveHistory = prefs[Keys.SAVE_HISTORY] ?: true
            if (saveHistory) {
                val current = decodeHistory(prefs[Keys.HISTORY_JSON])
                val updated = buildList {
                    add(entry)
                    current.filterNot { it.url == entry.url }.take(24).forEach { add(it) }
                }
                prefs[Keys.HISTORY_JSON] = encodeHistory(updated)
            }
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.HISTORY_JSON)
        }
    }

    suspend fun addCustomShortcut(shortcut: QuickShortcut) {
        context.dataStore.edit { prefs ->
            val current = decodeShortcuts(prefs[Keys.CUSTOM_SHORTCUTS_JSON])
            val updated = (current.filterNot { it.url == shortcut.url } + shortcut).take(8)
            prefs[Keys.CUSTOM_SHORTCUTS_JSON] = encodeShortcuts(updated)
        }
    }

    suspend fun removeCustomShortcut(id: String) {
        context.dataStore.edit { prefs ->
            val current = decodeShortcuts(prefs[Keys.CUSTOM_SHORTCUTS_JSON])
            prefs[Keys.CUSTOM_SHORTCUTS_JSON] = encodeShortcuts(current.filterNot { it.id == id })
        }
    }

    private fun encodeHistory(list: List<HistoryEntry>): String {
        val arr = JSONArray()
        list.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("title", entry.title)
                    put("url", entry.url)
                    put("engineId", entry.engineId)
                    put("ts", entry.timestampMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeHistory(raw: String?): List<HistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val url = obj.optString("url")
                    if (url.isNotBlank()) {
                        add(
                            HistoryEntry(
                                title = obj.optString("title", url),
                                url = url,
                                engineId = obj.optString("engineId", SearchEngine.GOOGLE.id),
                                timestampMillis = obj.optLong("ts", 0L)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeShortcuts(list: List<QuickShortcut>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeShortcuts(raw: String?): List<QuickShortcut> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    if (id.isNotBlank() && title.isNotBlank() && url.isNotBlank()) {
                        add(
                            QuickShortcut(
                                id = id,
                                title = title,
                                url = url,
                                iconType = ShortcutIconType.GLOBE
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}
