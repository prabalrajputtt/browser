package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemePreference(val label: String) {
    DARK("Dark (Obsidian)"),
    LIGHT("Light (Slate)"),
    SYSTEM("Follow System")
}

@Immutable
data class BlankSlateGlassTokens(
    val isDark: Boolean,
    val headerContainer: Color,
    val glassPillFill: Color,
    val glassPillBorder: Color,
    val glassControlFill: Color,
    val glassControlBorder: Color,
    val glassHighlight: Color,
    val glassDropdownFill: Color,
    val urlBarInnerFill: Color,
    val ambientOverlayTop: Color,
    val ambientOverlayMid: Color,
    val ambientOverlayBottom: Color,
    val ambientImageAlpha: Float
)

val LocalBlankSlateGlass = staticCompositionLocalOf {
    BlankSlateGlassTokens(
        isDark = true,
        headerContainer = DarkPrimaryContainer.copy(alpha = 0.90f),
        glassPillFill = DarkSurfaceContainerLow.copy(alpha = 0.65f),
        glassPillBorder = GlassWhiteTint.copy(alpha = 0.20f),
        glassControlFill = GlassWhiteTint.copy(alpha = 0.14f),
        glassControlBorder = GlassWhiteTint.copy(alpha = 0.24f),
        glassHighlight = GlassWhiteTint.copy(alpha = 0.28f),
        glassDropdownFill = DarkSurfaceContainerLow.copy(alpha = 0.94f),
        urlBarInnerFill = GlassBlackScrim.copy(alpha = 0.25f),
        ambientOverlayTop = DarkSurface.copy(alpha = 0.70f),
        ambientOverlayMid = DarkSurface.copy(alpha = 0.55f),
        ambientOverlayBottom = DarkSurface.copy(alpha = 0.90f),
        ambientImageAlpha = 0.22f
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    error = DarkError,
    onError = DarkOnError,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    error = LightError,
    onError = LightOnError,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

private val BlankSlateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BlankSlateTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    val glassTokens = if (isDark) {
        BlankSlateGlassTokens(
            isDark = true,
            headerContainer = DarkPrimaryContainer.copy(alpha = 0.90f),
            glassPillFill = DarkSurfaceContainerLow.copy(alpha = 0.65f),
            glassPillBorder = GlassWhiteTint.copy(alpha = 0.20f),
            glassControlFill = GlassWhiteTint.copy(alpha = 0.14f),
            glassControlBorder = GlassWhiteTint.copy(alpha = 0.24f),
            glassHighlight = GlassWhiteTint.copy(alpha = 0.28f),
            glassDropdownFill = DarkSurfaceContainerLow.copy(alpha = 0.95f),
            urlBarInnerFill = GlassBlackScrim.copy(alpha = 0.28f),
            ambientOverlayTop = DarkSurface.copy(alpha = 0.70f),
            ambientOverlayMid = DarkSurface.copy(alpha = 0.55f),
            ambientOverlayBottom = DarkSurface.copy(alpha = 0.92f),
            ambientImageAlpha = 0.22f
        )
    } else {
        BlankSlateGlassTokens(
            isDark = false,
            headerContainer = LightPrimaryContainer.copy(alpha = 0.96f),
            glassPillFill = LightSurfaceContainerLow.copy(alpha = 0.88f),
            glassPillBorder = LightOutlineVariant.copy(alpha = 0.75f),
            glassControlFill = LightSurfaceContainer.copy(alpha = 0.70f),
            glassControlBorder = LightOutlineVariant.copy(alpha = 0.85f),
            glassHighlight = GlassWhiteTint.copy(alpha = 0.65f),
            glassDropdownFill = LightSurfaceContainerLowest.copy(alpha = 0.97f),
            urlBarInnerFill = LightSurfaceContainer.copy(alpha = 0.75f),
            ambientOverlayTop = LightSurface.copy(alpha = 0.86f),
            ambientOverlayMid = LightSurface.copy(alpha = 0.78f),
            ambientOverlayBottom = LightSurface.copy(alpha = 0.95f),
            ambientImageAlpha = 0.10f
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                // Header is always burnt orange (#C2410C) with white icons, so light status bar icons look crisp
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalBlankSlateGlass provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BlankSlateTypography,
            shapes = BlankSlateShapes,
            content = content
        )
    }
}
