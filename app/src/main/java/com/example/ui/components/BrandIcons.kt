package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ShortcutIconType
import com.example.ui.theme.GeminiEnd
import com.example.ui.theme.GeminiMid
import com.example.ui.theme.GeminiStart
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.YouTubeRed

@Composable
fun ShortcutBrandIcon(
    iconType: ShortcutIconType,
    fallbackTint: Color,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    when (iconType) {
        ShortcutIconType.YOUTUBE -> YouTubeVectorIcon(size = size, modifier = modifier)
        ShortcutIconType.GMAIL -> GmailVectorIcon(size = size, modifier = modifier)
        ShortcutIconType.GEMINI -> GeminiVectorIcon(size = size, modifier = modifier)
        ShortcutIconType.LENS -> GoogleLensVectorIcon(size = size, modifier = modifier)
        ShortcutIconType.GLOBE -> GlobeVectorIcon(tint = fallbackTint, size = size, modifier = modifier)
    }
}

@Composable
fun GoogleLensVectorIcon(size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.11f
        val inset = w * 0.15f
        val cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        val arcSize = Size(w * 0.36f, h * 0.36f)

        // Top-left Red corner
        drawPath(
            path = Path().apply {
                moveTo(inset, h * 0.40f)
                lineTo(inset, inset + cornerRadius.y)
                quadraticTo(inset, inset, inset + cornerRadius.x, inset)
                lineTo(w * 0.42f, inset)
            },
            color = GoogleRed,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Top-right Blue corner
        drawPath(
            path = Path().apply {
                moveTo(w * 0.58f, inset)
                lineTo(w - inset - cornerRadius.x, inset)
                quadraticTo(w - inset, inset, w - inset, inset + cornerRadius.y)
                lineTo(w - inset, h * 0.40f)
            },
            color = GoogleBlue,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Bottom-left Yellow corner
        drawPath(
            path = Path().apply {
                moveTo(inset, h * 0.60f)
                lineTo(inset, h - inset - cornerRadius.y)
                quadraticTo(inset, h - inset, inset + cornerRadius.x, h - inset)
                lineTo(w * 0.42f, h - inset)
            },
            color = GoogleYellow,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Bottom-right Green corner & dot
        drawPath(
            path = Path().apply {
                moveTo(w * 0.58f, h - inset)
                lineTo(w - inset - cornerRadius.x, h - inset)
                quadraticTo(w - inset, h - inset, w - inset, h - inset - cornerRadius.y)
                lineTo(w - inset, h * 0.60f)
            },
            color = GoogleGreen,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Center lens circle
        drawCircle(
            color = GoogleBlue,
            radius = arcSize.width * 0.45f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
    }
}

@Composable
fun GeminiVectorIcon(size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val starPath = Path().apply {
            moveTo(cx, h * 0.08f)
            quadraticTo(cx, cy, w * 0.92f, cy)
            quadraticTo(cx, cy, cx, h * 0.92f)
            quadraticTo(cx, cy, w * 0.08f, cy)
            quadraticTo(cx, cy, cx, h * 0.08f)
            close()
        }
        drawPath(
            path = starPath,
            brush = Brush.linearGradient(
                colors = listOf(GeminiStart, GeminiMid, GeminiEnd),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
    }
}

@Composable
fun YouTubeVectorIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = YouTubeRed,
            topLeft = Offset(w * 0.08f, h * 0.21f),
            size = Size(w * 0.84f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        val playTriangle = Path().apply {
            moveTo(w * 0.42f, h * 0.36f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.42f, h * 0.64f)
            close()
        }
        drawPath(path = playTriangle, color = Color.White)
    }
}

@Composable
fun GmailVectorIcon(size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.15f

        // Left Blue pillar
        drawLine(
            color = GoogleBlue,
            start = Offset(w * 0.17f, h * 0.77f),
            end = Offset(w * 0.17f, h * 0.30f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Right Green pillar
        drawLine(
            color = GoogleGreen,
            start = Offset(w * 0.83f, h * 0.77f),
            end = Offset(w * 0.83f, h * 0.30f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Left diagonal Red
        drawLine(
            color = GoogleRed,
            start = Offset(w * 0.17f, h * 0.30f),
            end = Offset(w * 0.50f, h * 0.54f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Right diagonal Yellow/Red
        drawLine(
            color = GoogleYellow,
            start = Offset(w * 0.83f, h * 0.30f),
            end = Offset(w * 0.50f, h * 0.54f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun GlobeVectorIcon(tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.08f
        drawCircle(
            color = tint,
            radius = w * 0.36f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = stroke)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.14f, h * 0.5f),
            end = Offset(w * 0.86f, h * 0.5f),
            strokeWidth = stroke
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.14f),
            end = Offset(w * 0.5f, h * 0.86f),
            strokeWidth = stroke
        )
    }
}
