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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Dark liquid glass palette; legacy aliases kept so all screens share one source of truth.
val CyberVoid = GlassBase
val CyberPanel = GlassFill
val CyberPanelAlt = GlassFillStrong
val CyberGridLine = GlassStroke
val NeonCyan = Color(0xFF6FE9FF)
val NeonMatrix = Color(0xFF72F2C6)
val NeonMagenta = Color(0xFFFF79B8)
val NeonAmber = Color(0xFFFFD479)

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
    onPrimary = Color(0xFF04222B),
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

/** Soft liquid-glass atmosphere: deep dark base with diffused cyan/indigo/magenta light pools. */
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
                        Color(0xFF0A0F1A),
                        Color(0xFF070910),
                        Color(0xFF0C0A16)
                    )
                )
            )
            val w = size.width
            val h = size.height
            val glows = listOf(
                Triple(Offset(w * 0.16f, h * 0.12f), 0.44f * w.coerceAtMost(h), Color(0x334CB8FF)),
                Triple(Offset(w * 0.88f, h * 0.30f), 0.38f * w.coerceAtMost(h), Color(0x2E8B5CFF)),
                Triple(Offset(w * 0.35f, h * 0.86f), 0.50f * w.coerceAtMost(h), Color(0x2458D6FF))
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
            // delicate ambient rings echoing refracted glass
            drawCircle(
                color = Color(0x10FFFFFF),
                radius = 0.62f * w.coerceAtMost(h),
                center = Offset(w * 0.5f, h * 0.42f),
                style = Stroke(width = 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 10f)))
            )
        }
        content()
    }
}
