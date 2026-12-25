@file:OptIn(ExperimentalMaterial3Api::class)

package com.lumen.theme.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumen.theme.LumenTheme
import com.lumen.theme.motion.LumenMotion
import com.lumen.theme.motion.LumenMotionTier

/* ───────────────────────── Bottom sheet ───────────────────────── */

/**
 * Details, pickers and quick answers open in a sheet rather than a dialog: drag handle, two snap
 * points (half and full height), drag down to close, scrim tap and predictive back close it too.
 *
 * Open it from the tapped row; for a full container transform from row to sheet, wrap the list and
 * the sheet in SharedTransitionLayout and give the row and the sheet header the same sharedBounds key.
 */
@Composable
fun LumenBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    state: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LumenTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = state,
        containerColor = c.surfaceOverlay,
        scrimColor = c.scrim,
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = androidx.compose.foundation.shape.CornerSize(0.dp),
            bottomEnd = androidx.compose.foundation.shape.CornerSize(0.dp)),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp).navigationBarsPadding()) {
            if (title != null) Text(title, style = MaterialTheme.typography.headlineSmall, color = c.ink,
                modifier = Modifier.padding(bottom = 16.dp))
            content()
        }
    }
}

/* ───────────────────────── Snackbar with Undo ───────────────────────── */

/** Host that draws Lumen snackbars (inverse surface, jade action). Put it in Scaffold(snackbarHost = …). */
@Composable
fun LumenSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(state, modifier) { data ->
        Snackbar(
            data,
            shape = MaterialTheme.shapes.small,
            containerColor = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            actionColor = MaterialTheme.colorScheme.inversePrimary,
        )
    }
}

/**
 * After a destructive or hard-to-reverse action: show "Removed · Undo" for about 5 s.
 * Returns true if the person tapped Undo, so the caller can restore.
 *   scope.launch { if (snackbar.showUndo("Entry removed")) restore(item) }
 */
suspend fun SnackbarHostState.showUndo(message: String, actionLabel: String = "Undo"): Boolean =
    showSnackbar(message, actionLabel, withDismissAction = false, duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed

/* ───────────────────────── Extended FAB ───────────────────────── */

/**
 * The screen's main create action, so it doesn't compete with the headline figure.
 * Shrinks to an icon while the list scrolls down ([expanded] = false), grows back on scroll up:
 *   val expanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
 * Uses the soft primary container (jade fills stay small in dark theme).
 */
@Composable
fun LumenExtendedFab(text: String, icon: ImageVector, onClick: () -> Unit, expanded: Boolean, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        text = { Text(text, style = MaterialTheme.typography.labelLarge) },
        icon = { Icon(icon, contentDescription = null) },
        onClick = onClick,
        expanded = expanded,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = MaterialTheme.shapes.large,
    )
}

/* ───────────────────────── Refresh and background progress ───────────────────────── */

/**
 * Pull to refresh with the Lumen Pull-to-Raise-Sun indicator (2.4 Living Motion).
 * In [LumenMotionTier.Expressive], dragging down lifts the sunrise mark and spreads its rays
 * directly with [PullToRefreshState.distanceFraction]. Long-running work after the pull reports
 * through [LumenProgressBanner] under the top bar, not a block of text.
 */
@Composable
fun LumenPullToRefresh(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val tier = LumenTheme.motionTier
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            if (tier == LumenMotionTier.Expressive) {
                val frac = state.distanceFraction
                if (refreshing || frac > 0.02f) {
                    val pulse = if (refreshing) {
                        val t = rememberInfiniteTransition(label = "sunRefresh")
                        t.animateFloat(
                            0.94f, 1.06f,
                            infiniteRepeatable(tween(700), RepeatMode.Reverse),
                            label = "sunScale",
                        ).value
                    } else 1f
                    val visibleFrac = if (refreshing) 1f else frac.coerceIn(0f, 1.25f)
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                            .graphicsLayer {
                                translationY = (visibleFrac.coerceAtMost(1.2f) * 28.dp.toPx()) - 20.dp.toPx()
                                scaleX = (0.75f + 0.25f * visibleFrac.coerceAtMost(1f)) * pulse
                                scaleY = (0.75f + 0.25f * visibleFrac.coerceAtMost(1f)) * pulse
                                alpha = (visibleFrac * 1.4f).coerceIn(0f, 1f)
                                shadowElevation = 6.dp.toPx()
                                shape = CircleShape
                                clip = true
                            }
                            .size(44.dp)
                            .background(LumenTheme.colors.surfaceOverlay, CircleShape)
                            .padding(6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        LumenSunrise(Modifier.size(32.dp), progress = visibleFrac)
                    }
                }
            } else {
                PullToRefreshDefaults.Indicator(
                    state = state,
                    isRefreshing = refreshing,
                    modifier = Modifier.align(Alignment.TopCenter),
                    containerColor = LumenTheme.colors.surfaceOverlay,
                    color = LumenTheme.colors.primary,
                )
            }
        },
        content = content,
    )
}

/**
 * Thin progress strip with one line of status, e.g. "Syncing mail · 40 of 215", "Uploading 3 photos".
 * Slides in under the top bar while [visible]; progress = null is indeterminate. Announced politely.
 */
@Composable
fun LumenProgressBanner(visible: Boolean, text: String, progress: Float?, modifier: Modifier = Modifier) {
    val c = LumenTheme.colors
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically(tween(LumenMotion.Medium, 0, LumenMotion.EmphasizedDecelerate)) + fadeIn(tween(LumenMotion.Short)),
        exit = shrinkVertically(tween(LumenMotion.Short, 0, LumenMotion.EmphasizedAccelerate)) + fadeOut(tween(LumenMotion.Short)),
    ) {
        Column(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
            LumenLinearProgress(progress, Modifier.fillMaxWidth())
            Text(text, style = MaterialTheme.typography.bodySmall, color = c.inkMuted,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
        }
    }
}

/**
 * Quiet freshness line, always visible under a header: "Synced 2:32 PM", "Updated just now".
 * Set [stale] when data is older than the app's threshold: the line switches to attention ink and
 * gains a dot, so out-of-date data never looks current.
 */
@Composable
fun LumenStatusLine(text: String, modifier: Modifier = Modifier, stale: Boolean = false) {
    val c = LumenTheme.colors
    androidx.compose.foundation.layout.Row(modifier.semantics { liveRegion = LiveRegionMode.Polite }, verticalAlignment = Alignment.CenterVertically) {
        if (stale) androidx.compose.foundation.layout.Box(
            Modifier.padding(end = 6.dp).size(6.dp).background(c.attentionInk, androidx.compose.foundation.shape.CircleShape),
        )
        Text(text, style = MaterialTheme.typography.bodySmall, color = if (stale) c.attentionInk else c.inkMuted)
    }
}

/**
 * A specific problem with one fix: "Mail stopped at 40 of 215 · Retry", "Permission removed · Open settings".
 * Sits under the top bar (danger-soft surface, danger icon), never a dialog. One action only.
 */
@Composable
fun LumenErrorBanner(
    visible: Boolean,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val c = LumenTheme.colors
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically(tween(LumenMotion.Medium, 0, LumenMotion.EmphasizedDecelerate)) + fadeIn(tween(LumenMotion.Short)),
        exit = shrinkVertically(tween(LumenMotion.Short, 0, LumenMotion.EmphasizedAccelerate)) + fadeOut(tween(LumenMotion.Short)),
    ) {
        androidx.compose.foundation.layout.Row(
            Modifier.fillMaxWidth().background(c.dangerSoft).padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                .semantics { liveRegion = LiveRegionMode.Assertive },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) Icon(icon, contentDescription = null, tint = c.onDangerSoft, modifier = Modifier.padding(end = 12.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = c.onDangerSoft, modifier = Modifier.weight(1f))
            androidx.compose.material3.TextButton(onAction) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = c.onDangerSoft)
            }
        }
    }
}

/* ───────────────────────── Width cap for large screens ───────────────────────── */

/** Centres content and caps it at 720 dp so lists don't stretch across tablets and landscape. */
@Composable
fun LumenMaxWidth(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = 720.dp).fillMaxWidth(), content = content)
    }
}
