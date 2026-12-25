package com.nexus.agent.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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

/**
 * Dark Liquid Glass palette (iOS-style translucent materials over a vibrant
 * aurora backdrop). Fills are deliberately translucent dark tints so the
 * coloured background glows show through every panel; strokes/highlights are
 * translucent whites that form the bright specular rim of real glass.
 * (Glass* names are kept as legacy aliases so all screens share one source
 * of truth.)
 */
val GlassBase = Color(0xFF05070E)
val GlassFill = Color(0x66141B2E)
val GlassFillStrong = Color(0x801A2338)
val GlassFillSoft = Color(0x70232E4D)
val GlassStroke = Color(0x4DFFFFFF)
val GlassStrokeBright = Color(0x99FFFFFF)
val GlassHighlight = Color(0x33FFFFFF)
val GlassInk = Color(0xFFF4F6FF)
val GlassInkMuted = Color(0xFFB9C4DE)

val GlassCardShape = RoundedCornerShape(26.dp)
val GlassSmallShape = RoundedCornerShape(18.dp)
val GlassPillShape = RoundedCornerShape(999.dp)

/**
 * Liquid-glass finish drawn behind the content of a transparent surface:
 * a diagonal tint gradient (denser at the top), a soft white refraction
 * sheen band running diagonally across the panel, a bright specular line
 * along the top edge, and a gradient rim stroke (bright at the top, fading
 * around the sides) — the light behaviour of thick glass. Works on
 * Android 8+ without expensive backdrop capture; translucency of [tint]
 * lets the aurora backdrop show through.
 */
fun Modifier.glassFinish(
    shape: androidx.compose.ui.graphics.Shape = GlassCardShape,
    tint: Color = GlassFill,
    showHighlight: Boolean = true
): Modifier = this.drawBehind {
    val path = androidx.compose.ui.graphics.Path().apply {
        when (val outline = shape.createOutline(size, layoutDirection, this@drawBehind)) {
            is androidx.compose.ui.graphics.Outline.Rectangle -> addRect(outline.rect)
            is androidx.compose.ui.graphics.Outline.Rounded -> addRoundRect(outline.roundRect)
            is androidx.compose.ui.graphics.Outline.Generic -> addPath(outline.path)
        }
    }
    // Base glass tint: denser at the top, clearer towards the bottom.
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(
                tint.copy(alpha = (tint.alpha * 1.18f).coerceAtMost(0.92f)),
                tint.copy(alpha = (tint.alpha * 0.72f).coerceAtMost(1f))
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    )
    // Refraction sheen: a diagonal band of light across the glass.
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.04f),
                Color.Transparent,
                Color.White.copy(alpha = 0.07f)
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    )
    if (showHighlight) {
        // Specular highlight along the top edge.
        val inset = 0.7.dp.toPx()
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    GlassStrokeBright,
                    Color.Transparent
                ),
                startX = size.width * 0.10f,
                endX = size.width * 0.90f
            ),
            start = Offset(size.width * 0.10f, inset),
            end = Offset(size.width * 0.90f, inset),
            strokeWidth = 1.3.dp.toPx()
        )
    }
    // Specular rim: bright at the top-left, fading around the edge.
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(
                GlassStrokeBright,
                GlassStroke,
                GlassHighlight
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        ),
        style = Stroke(width = 1.dp.toPx())
    )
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
        shadowElevation = 12.dp,
        modifier = modifier
            .glassFinish(shape = shape, tint = tint)
    ) {
        content()
    }
}

@Composable
fun GlassButtonColors() = ButtonDefaults.buttonColors(
    containerColor = NeonCyan.copy(alpha = 0.88f),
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
            .border(0.8.dp, borderColor, GlassPillShape)
            .padding(contentPadding)
    ) {
        content()
    }
}
