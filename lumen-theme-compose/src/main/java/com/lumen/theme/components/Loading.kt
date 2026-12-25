package com.lumen.theme.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion

/* ───────────────────────── Skeletons ───────────────────────── */

/** Slow shimmer (1.2 s cycle) for placeholder shapes; static under reduced motion. The only looping motion in Lumen. */
fun Modifier.lumenShimmer(): Modifier = composed {
    val c = LumenTheme.colors
    val base = c.surfaceSunken
    val highlight = if (LumenTheme.isDark) c.surfaceOverlay else c.surfaceRaised
    if (LumenTheme.reducedMotion) return@composed background(base)
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(-1f, 2f, infiniteRepeatable(tween(LumenMotion.Shimmer, easing = LinearEasing), RepeatMode.Restart), label = "x")
    background(
        Brush.linearGradient(
            listOf(base, highlight, base),
            start = Offset(x * 600f, 0f),
            end = Offset(x * 600f + 400f, 0f),
        ),
    )
}

@Composable
private fun Bone(width: Dp, height: Dp, modifier: Modifier = Modifier) =
    Box(modifier.width(width).height(height).clip(RoundedCornerShape(6.dp)).lumenShimmer())

/** Placeholder row matching LumenListRow's layout, so nothing jumps when content arrives. */
@Composable
fun LumenSkeletonRow(modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).lumenShimmer())
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Bone(140.dp, 14.dp)
            Bone(90.dp, 10.dp)
        }
        Bone(56.dp, 14.dp)
    }
}

/** N skeleton rows, announced once as "Loading". */
@Composable
fun LumenSkeletonList(rows: Int = 6, modifier: Modifier = Modifier) {
    Column(modifier.semantics { contentDescription = "Loading" }) { repeat(rows) { LumenSkeletonRow() } }
}

/* ───────────────────────── Empty state ───────────────────────── */

/**
 * Empty screen with the Lumen sunrise: the sun rises once over the horizon (600 ms), then rests.
 * One line of title, one of guidance, and an optional action.
 */
@Composable
fun LumenEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val c = LumenTheme.colors
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LumenSunrise(Modifier.size(96.dp))
        Spacer(Modifier.height(24.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = c.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.inkMuted, textAlign = TextAlign.Center)
        if (action != null) { Spacer(Modifier.height(24.dp)); action() }
    }
}

/** The brand mark as a drawing: soft tile, saffron sun rising once, two horizon lines. */
@Composable
fun LumenSunrise(modifier: Modifier = Modifier, sun: Color = LumenTheme.colors.attention) {
    val c = LumenTheme.colors
    val reduced = LumenTheme.reducedMotion
    val rise = remember(reduced) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(Unit) { rise.animateTo(1f, tween(LumenMotion.Splash, 150, LumenMotion.EmphasizedDecelerate)) }
    Canvas(modifier) { // decorative
        val u = size.minDimension / 96f
        drawRoundRect(c.primarySoft, cornerRadius = CornerRadius(16 * u))
        val horizonY = 54 * u
        clipRect(bottom = horizonY) {
            val cy = horizonY + (1f - rise.value) * 22 * u
            drawCircle(sun, radius = 20 * u, center = Offset(48 * u, cy))
        }
        drawRoundRect(c.onPrimarySoft, topLeft = Offset(20 * u, 58 * u), size = Size(56 * u, 5 * u), cornerRadius = CornerRadius(2.5f * u))
        drawRoundRect(c.onPrimarySoft, topLeft = Offset(32 * u, 68 * u), size = Size(32 * u, 5 * u), cornerRadius = CornerRadius(2.5f * u))
    }
}
