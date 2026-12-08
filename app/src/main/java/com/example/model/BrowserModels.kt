package com.example.model

enum class AppScreen {
    HOME,
    BROWSER,
    PROFILE,
    DASHBOARD,
    SETTINGS
}

enum class ShortcutIconType {
    YOUTUBE,
    GMAIL,
    GEMINI,
    LENS,
    GLOBE
}

data class QuickShortcut(
    val id: String,
    val title: String,
    val url: String,
    val iconType: ShortcutIconType = ShortcutIconType.GLOBE
)

data class HistoryEntry(
    val title: String,
    val url: String,
    val engineId: String,
    val timestampMillis: Long
)

data class SuggestionResult(
    val items: List<String> = emptyList(),
    val isDirectUrl: Boolean = false
)

object DefaultShortcuts {
    val items: List<QuickShortcut> = listOf(
        QuickShortcut(
            id = "youtube",
            title = "YouTube",
            url = "https://www.youtube.com/",
            iconType = ShortcutIconType.YOUTUBE
        ),
        QuickShortcut(
            id = "gmail",
            title = "Gmail",
            url = "https://mail.google.com/",
            iconType = ShortcutIconType.GMAIL
        ),
        QuickShortcut(
            id = "gemini",
            title = "Gemini",
            url = "https://gemini.google.com/",
            iconType = ShortcutIconType.GEMINI
        ),
        QuickShortcut(
            id = "lens",
            title = "Lens",
            url = "https://lens.google.com/",
            iconType = ShortcutIconType.LENS
        )
    )

    const val FAQ_URL = "https://support.google.com/chrome/"
    const val LENS_URL = "https://lens.google.com/"
    const val GEMINI_URL = "https://gemini.google.com/"
    const val AMBIENT_BACKGROUND_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrDx7tHPD9ebSv-BS6aun3a_FT-Q8dD9kHVsghLfLJH-UrUYq7j5UHhqZ_KyLmsZyenV75o9L5uBkJtr8zCOpEcc0dLSPFy_HA4qEiCgViXZ3dS706W251hsc_8yEqkRlD5BrlfwBc7MdM8fRWikAD_oMs-kCj_0ubkV6eQaxgRLppZCrsxH6p7631FRtv1d_O0pilyTAXSzvvlv53L5py01pxkLEnswlB1dbWswy_gYNJTOdNln0tXclzE"
}
