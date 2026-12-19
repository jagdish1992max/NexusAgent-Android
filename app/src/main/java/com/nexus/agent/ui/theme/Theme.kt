package com.nexus.agent.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val CyberVoid = Color(0xFF04070D)
val CyberPanel = Color(0xFF09121F)
val CyberPanelAlt = Color(0xFF0E1B2E)
val CyberGridLine = Color(0xFF132942)
val NeonCyan = Color(0xFF00F0FF)
val NeonMatrix = Color(0xFF00FF9D)
val NeonMagenta = Color(0xFFFF2A85)
val NeonAmber = Color(0xFFFFC83D)

// Legacy aliases kept for smooth component usage
val NexusBg = CyberVoid
val NexusSurface = CyberPanel
val NexusSurfaceVariant = CyberPanelAlt
val NexusCyan = NeonCyan
val NexusGreen = NeonMatrix
val NexusRed = NeonMagenta

val CyberCardShape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 3.dp, bottomStart = 3.dp)
val CyberSmallShape = CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp, topEnd = 2.dp, bottomStart = 2.dp)

private val CyberpunkColors = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF001A1F),
    secondary = NeonMatrix,
    onSecondary = Color(0xFF002112),
    tertiary = NeonAmber,
    background = CyberVoid,
    onBackground = Color(0xFFE4F4FF),
    surface = CyberPanel,
    onSurface = Color(0xFFE4F4FF),
    surfaceVariant = CyberPanelAlt,
    onSurfaceVariant = Color(0xFF8FB3CE),
    outline = CyberGridLine,
    error = NeonMagenta,
    onError = Color.White
)

@Composable
fun NexusAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CyberpunkColors,
        content = content
    )
}

@Composable
fun CyberGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = CyberVoid)
            val step = 36.dp.toPx()
            var x = 0f
            while (x <= size.width) {
                drawLine(
                    color = CyberGridLine.copy(alpha = 0.36f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(
                    color = CyberGridLine.copy(alpha = 0.36f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }
        content()
    }
}
