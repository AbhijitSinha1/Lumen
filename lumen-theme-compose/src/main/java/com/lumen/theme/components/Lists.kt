@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package com.lumen.theme.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenPalette
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion
import com.lumen.theme.motion.lumenPressScale
import kotlin.math.abs

/* ───────────────────────── Tones: categories, tags, chart series ───────────────────────── */

/**
 * Six categorical tones plus neutral, tuned for both themes. They tell KINDS of things apart
 * (a category, a role, a tag, a chart series) — never state, and never saffron, which is reserved
 * for "needs attention". Always pair a tone with a label, icon or legend: colour is never the only signal.
 *
 * Assign tones by meaning, not by hashing: map each known category or role to one tone, and give
 * unknown or unlabelled items [Neutral]. Colour then tells the person something.
 */
enum class LumenTone { Jade, Indigo, Plum, Sky, Olive, Slate, Neutral;

    companion object {
        private val cycle = listOf(Jade, Indigo, Plum, Sky, Olive, Slate)
        /** Tone for the n-th chart series or the n-th entry of a fixed category list (stable order). */
        fun series(index: Int): LumenTone = cycle[index.mod(cycle.size)]
        /**
         * Stable tone from a key. Only for sets that are shown with a legend or label (e.g. tags), because
         * two unrelated items can share a tone. For people, payees or unlabelled items prefer [Neutral].
         */
        fun forKey(key: String): LumenTone = cycle[abs(key.lowercase().hashCode() % cycle.size)]
    }
}

/** Foreground (icons, monograms, chart marks) and soft background for a tone in the current theme. */
fun LumenPalette.tone(t: LumenTone): Pair<Color, Color> = when (t) {
    LumenTone.Jade -> catJade to catJadeSoft
    LumenTone.Indigo -> catIndigo to catIndigoSoft
    LumenTone.Plum -> catPlum to catPlumSoft
    LumenTone.Sky -> catSky to catSkySoft
    LumenTone.Olive -> catOlive to catOliveSoft
    LumenTone.Slate -> catSlate to catSlateSoft
    LumenTone.Neutral -> onNeutralSoft to neutralSoft
}

/**
 * Leading tile for a list row: an icon (for a category) or a monogram (for a person, merchant,
 * project). 40 dp, radius 12. Gives each row a shape and colour to scan by.
 */
@Composable
fun LumenTile(
    modifier: Modifier = Modifier,
    tone: LumenTone = LumenTone.Neutral,
    icon: ImageVector? = null,
    monogram: String? = null,
    selected: Boolean = false,
) {
    val c = LumenTheme.colors
    val (fg, bg) = if (selected) c.onPrimary to c.primary else c.tone(tone)
    Box(modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(bg), contentAlignment = Alignment.Center) {
        when {
            selected -> Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = fg, modifier = Modifier.size(20.dp))
            icon != null -> Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            monogram != null -> Text(monogram.take(2).uppercase(), style = MaterialTheme.typography.titleSmall, color = fg)
        }
    }
}

/** First letters of up to two words: "Green Leaf Market" → "GL". */
fun monogramOf(name: String): String =
    name.split(' ', '-', '_').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

/* ───────────────────────── Swipe actions ───────────────────────── */

enum class LumenSwipeKind { Destructive, Positive, Neutral }

data class LumenSwipeAction(
    val label: String,
    val icon: ImageVector,
    val kind: LumenSwipeKind = LumenSwipeKind.Neutral,
    /** Called once when the swipe commits. Pair destructive actions with LumenUndoSnackbar. */
    val onCommit: () -> Unit,
)

/* ───────────────────────── List row ───────────────────────── */

/**
 * The standard list row for every Lumen app: leading tile, headline, supporting line, trailing value.
 *
 * Motion built in:
 *  - press: scales to 0.98 with a ripple;
 *  - long press: haptic + slight lift while [lifted] is true (show quick actions, then set it false);
 *  - swipe: [startAction] (swipe right) / [endAction] (swipe left). The action colour reveals as the
 *    finger moves, a haptic tick marks the commit point, below the threshold it springs back. The row
 *    always springs back after commit — remove the item from your list and offer Undo.
 * Swipe actions are also exposed as TalkBack custom actions.
 *
 * Swipe guidance: keep both directions reversible (label, archive, mark, snooze). Put permanent
 * deletion in the item's details behind a confirm, so the most destructive action is never the
 * easiest gesture. Use [LumenSwipeKind.Destructive] only when Undo fully restores the item.
 *
 * Multi-select: pass [selected] (true/false) while a selection mode is active — the row tints and
 * its tile shows a check; long press typically enters the mode. Leave it null otherwise.
 *
 * Inside bottom sheets or custom surfaces, pass [containerColor] = Color.Transparent so rows sit
 * cleanly on the sheet surface without looking boxed. Pass [supportingMaxLines] > 1 when supporting
 * copy needs to wrap instead of ellipsizing.
 *
 * In a LazyColumn add Modifier.animateItem() so removals collapse and insertions slide in.
 */
@Composable
fun LumenListRow(
    headline: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    supportingTrailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    lifted: Boolean = false,
    startAction: LumenSwipeAction? = null,
    endAction: LumenSwipeAction? = null,
    headlineMuted: Boolean = false,
    selected: Boolean? = null,
    containerColor: Color = LumenTheme.colors.surfaceRaised,
    supportingMaxLines: Int = 1,
) {
    val c = LumenTheme.colors
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val lift by animateFloatAsState(if (lifted && !LumenTheme.reducedMotion) 1f else 0f, LumenMotion.standard(LumenMotion.Short), label = "lift")

    val rowContent: @Composable () -> Unit = {
        Row(
            Modifier
                .fillMaxWidth()
                .background(if (selected == true) c.primarySoft else containerColor)
                .semantics { if (selected != null) this.selected = selected }
                .then(
                    if (onClick != null || onLongClick != null) Modifier.combinedClickable(
                        interactionSource = interaction,
                        indication = androidx.compose.material3.ripple(),
                        onClick = { onClick?.invoke() },
                        onLongClick = onLongClick?.let { lc -> { haptics.performHapticFeedback(HapticFeedbackType.LongPress); lc() } },
                    ) else Modifier,
                )
                .heightIn(min = LumenTheme.density.rowMinHeight)
                .padding(horizontal = LumenTheme.density.rowPaddingX, vertical = LumenTheme.density.rowPaddingY),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Text(headline, style = MaterialTheme.typography.titleMedium, color = if (headlineMuted) c.inkMuted else c.ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (supporting != null || supportingTrailing != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = c.inkMuted,
                            maxLines = supportingMaxLines, overflow = TextOverflow.Ellipsis)
                        supportingTrailing?.invoke()
                    }
                }
            }
            trailing?.invoke()
        }
    }

    val a11y = Modifier.semantics {
        customActions = listOfNotNull(startAction, endAction).map { a -> CustomAccessibilityAction(a.label) { a.onCommit(); true } }
    }
    val outer = modifier
        .lumenPressScale(interaction)
        .graphicsLayer { scaleX = 1f + 0.01f * lift; scaleY = 1f + 0.01f * lift; shadowElevation = 8f * lift }
        .then(a11y)

    if (startAction == null && endAction == null) {
        Box(outer) { rowContent() }
        return
    }

    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> startAction?.onCommit?.invoke()
                SwipeToDismissBoxValue.EndToStart -> endAction?.onCommit?.invoke()
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false // always spring back; the list removes or updates the item
        },
        positionalThreshold = { total -> total * 0.35f },
    )
    // Haptic tick when the gesture crosses the commit threshold (either way).
    LaunchedEffect(state.targetValue) {
        if (state.targetValue != SwipeToDismissBoxValue.Settled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    SwipeToDismissBox(
        state = state,
        modifier = outer,
        enableDismissFromStartToEnd = startAction != null,
        enableDismissFromEndToStart = endAction != null,
        backgroundContent = {
            val dir = state.dismissDirection
            val action = if (dir == SwipeToDismissBoxValue.StartToEnd) startAction else endAction
            if (action != null && dir != SwipeToDismissBoxValue.Settled) {
                val (fg, bg) = when (action.kind) {
                    LumenSwipeKind.Destructive -> c.onDangerSoft to c.dangerSoft
                    LumenSwipeKind.Positive -> c.onSuccessSoft to c.successSoft
                    LumenSwipeKind.Neutral -> c.onSecondarySoft to c.secondarySoft
                }
                val tier = LumenTheme.motionTier
                val armed = state.targetValue != SwipeToDismissBoxValue.Settled
                val frac = (state.progress * 2.5f).coerceIn(0f, 1f)
                val targetScale = if (tier == com.lumen.theme.motion.LumenMotionTier.Reduced) 1f else if (armed) 1.15f else 0.85f + 0.2f * frac
                val iconScale by animateFloatAsState(targetScale, LumenMotion.snappySpring(), label = "swipeIconScale")
                val iconRot by animateFloatAsState(
                    if (tier == com.lumen.theme.motion.LumenMotionTier.Expressive && armed) {
                        if (dir == SwipeToDismissBoxValue.StartToEnd) 8f else -8f
                    } else 0f,
                    LumenMotion.snappySpring(),
                    label = "swipeIconRot",
                )
                val bloom by animateFloatAsState(
                    if (tier == com.lumen.theme.motion.LumenMotionTier.Expressive && armed) 1f else 0f,
                    LumenMotion.spatialSpring(),
                    label = "swipeBloom",
                )
                Box(Modifier.fillMaxSize()) {
                    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                        drawRect(bg.copy(alpha = frac * 0.72f))
                        if (bloom > 0.01f) {
                            val originX = if (dir == SwipeToDismissBoxValue.StartToEnd) 36.dp.toPx() else size.width - 36.dp.toPx()
                            drawCircle(
                                color = bg,
                                radius = size.width * bloom,
                                center = androidx.compose.ui.geometry.Offset(originX, size.height / 2f),
                            )
                        }
                    }
                    Row(
                        Modifier.fillMaxSize().padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (dir == SwipeToDismissBoxValue.StartToEnd) Arrangement.Start else Arrangement.End,
                    ) {
                        Icon(action.icon, contentDescription = null, tint = fg,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale; scaleY = iconScale; rotationZ = iconRot; alpha = frac
                            })
                        Text("  " + action.label, style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = frac))
                    }
                }
            }
        },
    ) { rowContent() }
}

/* ───────────────────────── Grouping ───────────────────────── */

/**
 * Section header with an optional trailing figure, e.g. "Tue, 22 Dec" … "₹711".
 * Use inside LazyColumn's stickyHeader { } so it stays pinned while its rows scroll; it paints the
 * page colour so rows slide under it cleanly.
 */
@Composable
fun LumenSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    val c = LumenTheme.colors
    Row(
        modifier.fillMaxWidth().background(c.surface).padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = c.ink, modifier = Modifier.weight(1f).semantics { heading() })
        if (trailing != null) Text(trailing, style = LumenTheme.numeric.small, color = c.inkMuted)
    }
}

/** A bordered card that groups rows (radius 16, 1 dp line border, level-1 surface), with hairlines between rows. */
@Composable
fun LumenListGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val e = LumenTheme.elevation.level1
    Column(
        modifier
            .padding(horizontal = 16.dp)
            .graphicsLayer { shadowElevation = e.shadow.toPx(); shape = RoundedCornerShape(16.dp); clip = true }
            .then(if (e.border != null) Modifier.border(e.border, RoundedCornerShape(16.dp)) else Modifier)
            .background(e.color),
        content = content,
    )
}

/** Hairline between rows inside a LumenListGroup, inset past the leading tile. */
@Composable
fun LumenRowDivider(inset: Boolean = true) {
    HorizontalDivider(Modifier.padding(start = if (inset) 68.dp else 0.dp), color = LumenTheme.colors.line)
}
