@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.lumen.theme.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.lumen.theme.LumenTheme

val LocalLumenSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalLumenAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * Wraps a screen root in Compose [SharedTransitionLayout] so child cards, tiles, and headline
 * figures tagged with [Modifier.lumenSharedBounds] morph seamlessly into detail surfaces via
 * [LumenMotion.spatialSpring] and collapse cleanly on predictive back.
 */
@Composable
fun LumenSharedContainer(
    modifier: Modifier = Modifier,
    content: @Composable SharedTransitionScope.() -> Unit,
) {
    SharedTransitionLayout(modifier = modifier) {
        CompositionLocalProvider(LocalLumenSharedTransitionScope provides this) {
            content()
        }
    }
}

/**
 * Switches between a master view and detail view inside [LumenSharedContainer], automatically
 * supplying [LocalLumenAnimatedVisibilityScope] so [Modifier.lumenSharedBounds] works cleanly.
 */
@Composable
fun <S> LumenSharedContent(
    targetState: S,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    val reduced = LumenTheme.motionTier == LumenMotionTier.Reduced
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            val dur = if (reduced) LumenMotion.Short else LumenMotion.Medium
            fadeIn(tween(dur)) togetherWith fadeOut(tween(dur / 2))
        },
        label = "lumenSharedContent",
    ) { state ->
        CompositionLocalProvider(LocalLumenAnimatedVisibilityScope provides this) {
            content(state)
        }
    }
}

/**
 * Marks a card, row, tile, or figure for shared-element bounds morphing inside [LumenSharedContainer].
 * Automatically degrades to a no-op (standard sheet or fade transition) when no shared scope is
 * present or when [LumenTheme.motionTier] is [LumenMotionTier.Reduced].
 */
fun Modifier.lumenSharedBounds(key: Any): Modifier = composed {
    val tier = LumenTheme.motionTier
    val sharedScope = LocalLumenSharedTransitionScope.current
    val visibilityScope = LocalLumenAnimatedVisibilityScope.current
    if (tier == LumenMotionTier.Reduced || sharedScope == null || visibilityScope == null) {
        return@composed this
    }
    val transform = BoundsTransform { _, _ -> LumenMotion.spatialSpring() }
    with(sharedScope) {
        this@composed.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
            boundsTransform = transform,
        )
    }
}
