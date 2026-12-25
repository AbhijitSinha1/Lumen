package com.lumen.theme.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion
import com.lumen.theme.motion.LumenMotionTier
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sunrise Milestone Burst (2.4 Living Motion): a brand-native 900 ms geometric sunrise ray burst in
 * jade ([LumenTheme.colors.primary]) and saffron ([LumenTheme.colors.attention]) paired with a subtle
 * double-tap haptic rhythm for queue-zero or milestone completions.
 *
 * Active in [LumenMotionTier.Expressive] only. Suppressed in [LumenMotionTier.Focused] and
 * [LumenMotionTier.Reduced], where [onFinished] is invoked immediately so caller flows never stall.
 */
@Composable
fun LumenCelebration(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    val tier = LumenTheme.motionTier
    val c = LumenTheme.colors
    val haptics = LocalHapticFeedback.current

    if (tier != LumenMotionTier.Expressive) {
        LaunchedEffect(visible) { onFinished() }
        return
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        progress.snapTo(0f)
        launch {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(110L)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(LumenMotion.CelebrationBurstMs, easing = LumenMotion.EmphasizedDecelerate),
        )
        onFinished()
    }

    Canvas(modifier.fillMaxSize()) { // decorative celebration overlay
        val t = progress.value
        val alpha = (if (t < 0.2f) t / 0.2f else 1f - ((t - 0.2f) / 0.8f)).coerceIn(0f, 1f)
        if (alpha <= 0.01f) return@Canvas

        val center = Offset(size.width / 2f, size.height * 0.42f)
        val maxRadius = size.minDimension * 0.42f
        val innerR = maxRadius * (0.18f + 0.48f * t)
        val outerR = maxRadius * (0.34f + 0.66f * t)
        val rayCount = 12

        // Expanding soft sunrise halo
        drawCircle(
            color = c.attention.copy(alpha = 0.16f * alpha),
            radius = maxRadius * (0.28f + 0.45f * t),
            center = center,
        )

        // Geometric alternating jade & saffron rays
        for (i in 0 until rayCount) {
            val angle = (-PI + (i.toDouble() / (rayCount - 1)) * PI).toFloat()
            val dir = Offset(cos(angle), sin(angle))
            val rayColor = if (i % 2 == 0) c.attention else c.primary
            val stroke = if (i % 2 == 0) 3.dp.toPx() else 2.dp.toPx()
            drawLine(
                color = rayColor.copy(alpha = alpha),
                start = center + dir * innerR,
                end = center + dir * outerR,
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            // Small geometric spark dot at the tip
            drawCircle(
                color = rayColor.copy(alpha = alpha * 0.85f),
                radius = 2.5.dp.toPx() * (1f - 0.4f * t),
                center = center + dir * (outerR + 8.dp.toPx() * t),
            )
        }
    }
}
