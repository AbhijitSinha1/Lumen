package com.lumen.theme.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs

/* ───────────── Fade-through: switching between unrelated screens (bottom-nav tabs) ───────────── */

/** Old content fades out, new content fades and scales in gently on a spatial spring. Cross-fade under Reduced. */
@Composable
fun <S> LumenFadeThrough(
    targetState: S,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    val tier = LocalLumenMotionTier.current
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            when (tier) {
                LumenMotionTier.Reduced -> fadeIn(tween(LumenMotion.Short)) togetherWith fadeOut(tween(LumenMotion.Short))
                LumenMotionTier.Focused -> fadeIn(tween(160, 40, LumenMotion.EmphasizedDecelerate)) togetherWith
                    fadeOut(tween(80, 0, LumenMotion.EmphasizedAccelerate))
                LumenMotionTier.Expressive -> (fadeIn(tween(210, 60, LumenMotion.EmphasizedDecelerate)) +
                    scaleIn(LumenMotion.spatialSpring(), initialScale = 0.94f)) togetherWith
                    fadeOut(tween(90, 0, LumenMotion.EmphasizedAccelerate))
            }
        },
        label = "fadeThrough",
        content = content,
    )
}

/* ───────────── Shared axis X: moving between ordered siblings (months, weeks, pages, steps) ───────────── */

/**
 * @param forward true when moving to a later item (content enters from the right).
 * Uses interruptible spatial springs in Expressive/Focused; cross-fades in Reduced.
 */
@Composable
fun <S> LumenSharedAxisX(
    targetState: S,
    forward: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    val reduced = LumenThemeMotion.reduced()
    val distance = with(LocalDensity.current) { 30.dp.roundToPx() }
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = { sharedAxisX(forward, reduced, distance) },
        label = "sharedAxisX",
        content = content,
    )
}

private fun sharedAxisX(forward: Boolean, reduced: Boolean, distance: Int): ContentTransform {
    if (reduced) return fadeIn(tween(LumenMotion.Short)) togetherWith fadeOut(tween(LumenMotion.Short))
    val d = if (forward) distance else -distance
    return (slideInHorizontally(LumenMotion.spatialSpring()) { d } +
        fadeIn(tween(LumenMotion.Medium / 2, LumenMotion.Short / 2))) togetherWith
        (slideOutHorizontally(LumenMotion.spatialSpring()) { -d } +
            fadeOut(tween(LumenMotion.Short)))
}

/* ───────────── Swipe between ordered items ───────────── */

/**
 * Horizontal swipe on a header or card to move to the previous/next item (month, week, day, photo,
 * onboarding step). Content follows the finger with resistance, commits past 25 % of
 * [commitDistancePx] or on a fling, and springs back otherwise — including towards an item that
 * doesn't exist (e.g. a future month). A haptic tick marks the commit point.
 * Pair with LumenSharedAxisX for the content change, and keep visible chevrons as the accessible fallback.
 */
fun Modifier.lumenSwipeBetween(
    canGoNext: Boolean,
    canGoPrevious: Boolean = true,
    commitDistancePx: Float = 600f,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
): Modifier = composed {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val threshold = commitDistancePx * 0.25f
    var crossed by remember { mutableStateOf(false) }
    val reduced = LumenThemeMotion.reduced()

    this
        .graphicsLayer {
            translationX = offset.value
            alpha = 1f - (abs(offset.value) / commitDistancePx).coerceIn(0f, 0.35f)
        }
        .draggable(
            orientation = Orientation.Horizontal,
            state = rememberDraggableState { delta ->
                val goingNext = offset.value + delta < 0
                val allowed = if (goingNext) canGoNext else canGoPrevious
                val resistance = if (allowed) 0.6f else 0.2f
                scope.launch { offset.snapTo(offset.value + delta * resistance) }
                val nowCrossed = allowed && abs(offset.value) > threshold
                if (nowCrossed && !crossed) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                crossed = nowCrossed
            },
            onDragStopped = { velocity ->
                val goingNext = offset.value < 0 || velocity < -1500f
                val allowed = if (goingNext) canGoNext else canGoPrevious
                val commit = allowed && (abs(offset.value) > threshold || abs(velocity) > 1500f)
                if (commit) { if (goingNext) onNext() else onPrevious() }
                crossed = false
                if (reduced) offset.snapTo(0f) else offset.animateTo(0f, LumenMotion.spatialSpring())
            },
        )
}

/* ───────────── List enter: fade + rise 8 dp, staggered over the first 8 items ───────────── */

/** Apply to each item of an initial list: Modifier.lumenEnter(index). Plays once per composition. */
fun Modifier.lumenEnter(index: Int): Modifier = composed {
    val reduced = LumenThemeMotion.reduced()
    val progress = remember(reduced) { Animatable(if (reduced) 1f else 0f) }
    val rise = with(LocalDensity.current) { 8.dp.toPx() }
    LaunchedEffect(Unit) {
        if (!reduced) progress.animateTo(1f, LumenMotion.enter(LumenMotion.Medium, LumenMotion.staggerDelay(index)))
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * rise
    }
}

/* ───────────── New-entry highlight: soft green wash that fades over 1.5 s ───────────── */

/** For items that just arrived (sync, push, another device): Modifier.lumenNewHighlight(isNew = item.isNew, color = LumenTheme.colors.successSoft). */
fun Modifier.lumenNewHighlight(isNew: Boolean, color: Color): Modifier = composed {
    val alpha = remember { Animatable(if (isNew) 1f else 0f) }
    LaunchedEffect(isNew) {
        if (isNew) { alpha.snapTo(1f); alpha.animateTo(0f, tween(LumenMotion.Highlight, 300, LumenMotion.Standard)) }
    }
    background(color.copy(alpha = color.alpha * alpha.value))
}

/* ───────────── Press feedback: interruptible snappy spring scale ───────────── */

fun Modifier.lumenPressScale(interactionSource: InteractionSource, pressedScale: Float = 0.98f): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val reduced = LumenThemeMotion.reduced()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) pressedScale else 1f,
        animationSpec = if (reduced) snap() else LumenMotion.snappySpring(),
        label = "pressScale",
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}

/** Internal accessor so motion helpers don't depend on the theme object directly. */
internal object LumenThemeMotion {
    @Composable fun reduced(): Boolean = LocalLumenReducedMotion.current || LocalLumenMotionTier.current == LumenMotionTier.Reduced
}
