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

/** iOS-style liquid glass palette over a dark atmospheric backdrop. */
val GlassBase = Color(0xFF07090F)
val GlassFill = Color(0x991D2433)
val GlassFillStrong = Color(0xC21A2130)
val GlassFillSoft = Color(0x661E2636)
val GlassStroke = Color(0x3DFFFFFF)
val GlassStrokeBright = Color(0x66FFFFFF)
val GlassHighlight = Color(0x2EFFFFFF)
val GlassInk = Color(0xFFF2F6FF)
val GlassInkMuted = Color(0xFF9EADC7)

val GlassCardShape = RoundedCornerShape(24.dp)
val GlassSmallShape = RoundedCornerShape(16.dp)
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
        colors = listOf(
            tint.copy(alpha = (tint.alpha * 1.25f).coerceAtMost(1f)),
            tint.copy(alpha = (tint.alpha * 0.72f).coerceAtMost(1f))
        )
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
    containerColor = GlassFillStrong,
    contentColor = GlassInk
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
