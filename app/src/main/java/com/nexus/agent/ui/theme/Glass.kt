package com.nexus.agent.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Premium dark palette: solid elevated surfaces on a deep navy base. (Glass* names kept as legacy aliases.) */
val GlassBase = Color(0xFF080B14)
val GlassFill = Color(0xFF141B2E)
val GlassFillStrong = Color(0xFF1A2338)
val GlassFillSoft = Color(0xFF232E4D)
val GlassStroke = Color(0xFF26304D)
val GlassStrokeBright = Color(0xFF3D4A6E)
val GlassHighlight = Color(0x14FFFFFF)
val GlassInk = Color(0xFFF4F6FF)
val GlassInkMuted = Color(0xFF9AA6C4)

val GlassCardShape = RoundedCornerShape(20.dp)
val GlassSmallShape = RoundedCornerShape(14.dp)
val GlassPillShape = RoundedCornerShape(999.dp)

/**
 * Frosted glass finish: a subtle top-to-bottom refraction gradient, a bright
 * upper specular rim, and a hairline border. Works on Android 8+ without
 * expensive backdrop capture.
 */
fun Modifier.glassFinish(
    shape: androidx.compose.ui.graphics.Shape = GlassCardShape,
    tint: Color = GlassFill,
    showHighlight: Boolean = true
): Modifier = this.drawBehind {
    val brush = Brush.verticalGradient(
        colors = listOf(tint, tint.copy(alpha = 0.92f))
    )
    val inset = 0.5.dp.toPx()
    androidx.compose.ui.graphics.Path().apply {
        when (val outline = shape.createOutline(size, layoutDirection, this@drawBehind)) {
            is androidx.compose.ui.graphics.Outline.Rectangle -> addRect(outline.rect)
            is androidx.compose.ui.graphics.Outline.Rounded -> addRoundRect(outline.roundRect)
            is androidx.compose.ui.graphics.Outline.Generic -> addPath(outline.path)
        }
    }.let { path ->
        drawPath(path = path, brush = brush)
        if (showHighlight) {
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        GlassStrokeBright,
                        Color.Transparent
                    )
                ),
                start = Offset(size.width * 0.12f, inset),
                end = Offset(size.width * 0.88f, inset),
                strokeWidth = 1.2.dp.toPx()
            )
        }
        drawPath(
            path = path,
            color = GlassStroke,
            style = Stroke(width = 0.8.dp.toPx())
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = GlassCardShape,
    tint: Color = GlassFill,
    borderColor: Color = GlassStroke,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(0.8.dp, borderColor),
        shadowElevation = 8.dp,
        modifier = modifier
            .glassFinish(shape = shape, tint = tint)
    ) {
        content()
    }
}

@Composable
fun GlassButtonColors() = ButtonDefaults.buttonColors(
    containerColor = NeonCyan,
    contentColor = Color.White
)

/** Convenience for small inset glass panels (pills, chips, badges). */
@Composable
fun GlassPill(
    modifier: Modifier = Modifier,
    tint: Color = GlassFillSoft,
    borderColor: Color = GlassStroke,
    contentPadding: Dp = 10.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(tint, GlassPillShape)
            .padding(contentPadding)
    ) {
        content()
    }
}
