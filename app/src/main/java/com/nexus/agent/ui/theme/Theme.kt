package com.nexus.agent.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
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

/** Premium dark backdrop: deep navy base with soft violet and mint light pools. */
@Composable
fun CyberGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0F1E),
                        Color(0xFF080A14),
                        Color(0xFF0D0B1C)
                    )
                )
            )
            val w = size.width
            val h = size.height
            val glows = listOf(
                Triple(Offset(w * 0.18f, h * 0.10f), 0.55f * w.coerceAtMost(h), Color(0x1E9D8CFF)),
                Triple(Offset(w * 0.90f, h * 0.82f), 0.50f * w.coerceAtMost(h), Color(0x1441D69B)),
                Triple(Offset(w * 0.30f, h * 0.95f), 0.45f * w.coerceAtMost(h), Color(0x0F9D8CFF))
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
