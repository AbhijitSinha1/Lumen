package com.lumen.theme.motion

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.lumen.theme.LumenTheme

/**
 * Ambient Lumen Light (2.4 Living Motion): paints a subtle dual radial wash (jade primary +
 * warm saffron accent at 4–8% opacity) behind a hero surface. Shifts light origin gently with
 * [scrollFraction] (0f..1f) during the draw phase with zero recompositions.
 *
 * Active strictly in [LumenMotionTier.Expressive]; renders a flat surface in [LumenMotionTier.Focused]
 * and [LumenMotionTier.Reduced]. All ambient tokens are verified for >= 4.5:1 WCAG AA text contrast.
 */
fun Modifier.lumenAmbientGlow(
    scrollFraction: () -> Float = { 0f },
): Modifier = composed {
    val tier = LumenTheme.motionTier
    if (tier != LumenMotionTier.Expressive) return@composed this
    val primaryGlow = LumenTheme.colors.ambientGlowPrimary
    val accentGlow = LumenTheme.colors.ambientGlowAccent

    drawBehind {
        val f = scrollFraction().coerceIn(0f, 1f)
        val w = size.width
        val h = size.height
        val radius = maxOf(w, h) * 0.85f
        if (radius <= 0f) return@drawBehind

        val primaryCenter = Offset(x = w * (0.18f + 0.18f * f), y = h * (0.12f - 0.10f * f))
        val accentCenter = Offset(x = w * (0.86f - 0.16f * f), y = h * (0.28f + 0.14f * f))

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(primaryGlow, Color.Transparent),
                center = primaryCenter,
                radius = radius,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(accentGlow, Color.Transparent),
                center = accentCenter,
                radius = radius * 0.8f,
            ),
        )
    }
}
