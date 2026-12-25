package com.nexus.agent.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Dark liquid glass palette; legacy aliases kept so all screens share one source of truth.
val CyberVoid = GlassBase
val CyberPanel = GlassFill
val CyberPanelAlt = GlassFillStrong
val CyberGridLine = GlassStroke
val NeonCyan = Color(0xFF9D8CFF)
val NeonMatrix = Color(0xFF41D69B)
val NeonMagenta = Color(0xFFFF7A93)
val NeonAmber = Color(0xFFFFC25E)

val NexusBg = CyberVoid
val NexusSurface = CyberPanel
val NexusSurfaceVariant = CyberPanelAlt
val NexusCyan = NeonCyan
val NexusGreen = NeonMatrix
val NexusRed = NeonMagenta

val CyberCardShape = GlassCardShape
val CyberSmallShape = GlassSmallShape

private val GlassTypography = Typography(
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 11.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold)
)

private val GlassColors = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color.White,
    secondary = NeonMatrix,
    onSecondary = Color(0xFF05261C),
    tertiary = NeonAmber,
    background = CyberVoid,
    onBackground = GlassInk,
    surface = CyberPanel,
    onSurface = GlassInk,
    surfaceVariant = CyberPanelAlt,
    onSurfaceVariant = GlassInkMuted,
    outline = GlassStroke,
    error = NeonMagenta,
    onError = Color.White
)

@Composable
fun NexusAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlassColors,
        typography = GlassTypography,
        content = content
    )
}

/**
 * Liquid-glass backdrop: a deep near-black base with large, slowly drifting
 * aurora light pools (violet, blue, magenta, mint). The colours are strong
 * enough to glow through the translucent glass panels above them, which is
 * what makes the glass read as glass instead of flat dark cards.
 */
@Composable
fun CyberGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "aurora_drift")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_phase"
    )
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF070A16),
                        Color(0xFF05070E),
                        Color(0xFF0D091C)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
            val w = size.width
            val h = size.height
            val m = w.coerceAtMost(h)
            val glows = listOf(
                // Violet pool, top-left, drifting rightwards.
                Triple(
                    Offset(w * (0.14f + 0.10f * phase), h * 0.08f),
                    0.72f * m,
                    Color(0xFF7A5CFF).copy(alpha = 0.44f)
                ),
                // Blue pool, right edge, drifting downwards.
                Triple(
                    Offset(w * 0.96f, h * (0.24f + 0.12f * (1f - phase))),
                    0.62f * m,
                    Color(0xFF2E9BFF).copy(alpha = 0.36f)
                ),
                // Magenta pool, bottom-left.
                Triple(
                    Offset(w * (0.10f + 0.06f * (1f - phase)), h * 0.94f),
                    0.58f * m,
                    Color(0xFFFF5C8A).copy(alpha = 0.27f)
                ),
                // Mint pool, bottom-right.
                Triple(
                    Offset(w * 0.90f, h * (0.86f + 0.06f * phase)),
                    0.52f * m,
                    Color(0xFF2EE6A8).copy(alpha = 0.22f)
                )
            )
            glows.forEach { (center, radius, color) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, Color.Transparent),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }
        }
        content()
    }
}
