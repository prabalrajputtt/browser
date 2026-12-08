package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.DefaultShortcuts
import com.example.ui.theme.LocalBlankSlateGlass

@Composable
fun AmbientDepthBackground(modifier: Modifier = Modifier) {
    val glass = LocalBlankSlateGlass.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceColor)
    ) {
        // Hotlinked architectural ambient artwork from Blank_Home.html
        AsyncImage(
            model = DefaultShortcuts.AMBIENT_BACKGROUND_URL,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(1.06f)
                .alpha(glass.ambientImageAlpha)
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(24.dp)
                    } else {
                        Modifier
                    }
                )
        )

        // Atmospheric radial glow so the slate feels luminous even before image load
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = if (glass.isDark) 0.12f else 0.08f),
                        surfaceColor.copy(alpha = 0f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.36f),
                    radius = size.maxDimension * 0.55f
                )
            )
        }

        // Gradient scrim matching Blank_Home.html (from-surface/70 via-surface/55 to-surface/90)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to glass.ambientOverlayTop,
                        0.5f to glass.ambientOverlayMid,
                        1.0f to glass.ambientOverlayBottom
                    )
                )
        )
    }
}
