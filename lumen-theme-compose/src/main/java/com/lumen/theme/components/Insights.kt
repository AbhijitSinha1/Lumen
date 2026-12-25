package com.lumen.theme.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion

/* ───────────────────────── Change indicator ───────────────────────── */

enum class LumenChangeDirection { Up, Down, Flat }

/** What a movement means, which decides its colour. The arrow and sign are always shown either way. */
enum class LumenChangeMeaning {
    /** A neutral quantity moved: a price the user pays, a count, a duration. change_up (warm) / change_down (blue). */
    Neutral,
    /** The user's own value moved: P&L, a balance, a score. gain (green) / loss (red), filled arrows ▲ ▼. */
    GainLoss,
}

/**
 * Shows how a value moved: "↑ +7.4%", "▼ −₹881.40", "→ 0%". The arrow and the sign carry the meaning;
 * colour supports it. Choose [meaning]: Neutral for quantities the user doesn't own (prices, counts),
 * GainLoss for the user's own money or score, where people read green/red before the sign.
 *
 * @param text the already-formatted magnitude without sign, e.g. "7.4%" or "₹881.40".
 */
@Composable
fun LumenChange(
    direction: LumenChangeDirection,
    text: String,
    modifier: Modifier = Modifier,
    meaning: LumenChangeMeaning = LumenChangeMeaning.Neutral,
    suffix: String? = null,
    style: TextStyle = LumenTheme.numeric.small,
    spoken: String? = null,
) {
    val c = LumenTheme.colors
    val gainLoss = meaning == LumenChangeMeaning.GainLoss
    val (arrow, sign, color) = when (direction) {
        LumenChangeDirection.Up -> Triple(if (gainLoss) "▲" else "↑", "+", if (gainLoss) c.gain else c.changeUp)
        LumenChangeDirection.Down -> Triple(if (gainLoss) "▼" else "↓", "−", if (gainLoss) c.loss else c.changeDown)
        LumenChangeDirection.Flat -> Triple("→", "", c.inkMuted)
    }
    val word = when (direction) {
        LumenChangeDirection.Up -> if (gainLoss) "gain" else "up"
        LumenChangeDirection.Down -> if (gainLoss) "loss" else "down"
        LumenChangeDirection.Flat -> "unchanged"
    }
    val desc = spoken ?: "$word $text" + (suffix?.let { " $it" } ?: "")
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = desc }, verticalAlignment = Alignment.CenterVertically) {
        Text("$arrow $sign$text", style = style, color = color)
        if (suffix != null) Text(" $suffix", style = style, color = c.inkMuted)
    }
}

/* ───────────────────────── Status chip ───────────────────────── */

/** A state or verdict level. Not a category: categories use LumenTone. */
enum class LumenStatusLevel { Neutral, Ok, Check, Action }

/**
 * A small chip for states and verdicts: "5 OK", "CHECK", "ACTION", "Online", "Degraded", "Offline".
 * Neutral → outlined/muted, Ok → success_strong, Check → attention with dark text, Action → danger.
 * The label always names the state; the dot and colour only support it.
 */
@Composable
fun LumenStatusChip(label: String, level: LumenStatusLevel, modifier: Modifier = Modifier) {
    val c = LumenTheme.colors
    val (bg, fg) = when (level) {
        LumenStatusLevel.Neutral -> c.surfaceSunken to c.inkMuted
        LumenStatusLevel.Ok -> c.successStrong to c.onSuccessStrong
        LumenStatusLevel.Check -> c.attention to c.onAttention
        LumenStatusLevel.Action -> c.danger to c.onDanger
    }
    Row(
        modifier.clip(RoundedCornerShape(8.dp)).background(bg)
            .then(if (level == LumenStatusLevel.Neutral) Modifier.border(1.dp, c.line, RoundedCornerShape(8.dp)) else Modifier)
            .height(24.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(fg.copy(alpha = 0.8f)))
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

/* ───────────────────────── Chart colours ───────────────────────── */

/**
 * Colours for charts drawn by any library. Series use the six tones in order; benchmarks are muted and
 * dashed; buy/sell or gain/loss markers use gain/loss AND a shape (▲ ▼) so they don't rely on colour.
 */
data class LumenChartColors(
    val series: List<Color>,
    val grid: Color,
    val axisText: Color,
    val benchmark: Color,
    val gainMarker: Color,
    val lossMarker: Color,
)

val lumenChartColors: LumenChartColors
    @Composable get() {
        val c = LumenTheme.colors
        return LumenChartColors(
            series = listOf(c.catJade, c.catIndigo, c.catPlum, c.catSky, c.catOlive, c.catSlate),
            grid = c.chartGrid, axisText = c.inkMuted, benchmark = c.inkMuted,
            gainMarker = c.gain, lossMarker = c.loss,
        )
    }

/* ───────────────────────── Sparkline ───────────────────────── */

/**
 * A small trend line for a series of values (oldest first), optionally with a dot per data point —
 * e.g. one dot per purchase, per workout, per reading. Draws once with a short reveal; static under
 * reduced motion. Decorative by default: give it [description] when it's the only place the trend appears.
 */
@Composable
fun LumenSparkline(
    values: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = LumenTheme.colors.primary,
    showDots: Boolean = false,
    height: Dp = 32.dp,
    description: String? = null,
) {
    if (values.size < 2) return
    val reduced = LumenTheme.reducedMotion
    val reveal = remember(reduced) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(values) { reveal.animateTo(1f, tween(LumenMotion.Long, 0, LumenMotion.EmphasizedDecelerate)) }
    val min = values.min(); val max = values.max()
    val span = (max - min).takeIf { it > 0f } ?: 1f
    Canvas(
        modifier.fillMaxWidth().height(height).then(
            if (description != null) Modifier.semantics { contentDescription = description } else Modifier,
        ),
    ) {
        val stepX = size.width / (values.size - 1)
        val pad = 3.dp.toPx()
        fun pt(i: Int) = Offset(i * stepX, pad + (1f - (values[i] - min) / span) * (size.height - 2 * pad))
        val last = ((values.size - 1) * reveal.value).toInt().coerceAtLeast(1)
        val path = Path().apply { moveTo(pt(0).x, pt(0).y); for (i in 1..last) lineTo(pt(i).x, pt(i).y) }
        drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (showDots) for (i in 0..last) drawCircle(color, 2.5.dp.toPx(), pt(i))
    }
}

/* ───────────────────────── Ranked bar row ───────────────────────── */

/**
 * One row of a ranked breakdown: label, value and a bar proportional to [fraction] (0..1) in a tone.
 * Stack several to show "what contributed most" for any total — spending by category, time by
 * project, contribution to a change.
 */
@Composable
fun LumenBarRow(
    label: String,
    value: String,
    fraction: Float,
    modifier: Modifier = Modifier,
    tone: LumenTone = LumenTone.Jade,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = LumenTheme.colors
    val (fg, bg) = c.tone(tone)
    Column(modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = c.ink, modifier = Modifier.weight(1f))
            trailing?.invoke()
            Text("  $value", style = LumenTheme.numeric.row.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize), color = c.ink)
        }
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(bg)) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(8.dp).clip(RoundedCornerShape(4.dp)).background(fg))
        }
    }
}
