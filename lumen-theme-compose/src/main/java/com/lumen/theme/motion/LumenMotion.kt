package com.lumen.theme.motion

import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Motion expression tier across Lumen apps.
 *  - [Expressive]: consumer mobile workflows (liquid nav pills, ambient hero light, swipe blooms, sunrise bursts).
 *  - [Focused]: dense desktop / compact workflows (crisp springs, live pulses, no ambient drift or celebrations).
 *  - [Reduced]: instant updates or gentle 120 ms opacity cross-fades; forced automatically by OS "Remove animations".
 */
enum class LumenMotionTier { Expressive, Focused, Reduced }

val LocalLumenMotionTier = staticCompositionLocalOf { LumenMotionTier.Expressive }

/**
 * Lumen motion tokens. Spring constants and cycle durations are generated from tokens/lumen.tokens.json
 * into [LumenMotionTokens] and mirrored in lumen-tokens res/values/lumen_motion.xml.
 *
 * Guardrails (enforced by the components in this module):
 *  - Respect "Remove animations" / animator duration scale: OS reduced-motion unconditionally forces [LumenMotionTier.Reduced].
 *  - Animate GPU-only properties (position, scale, opacity, clipPath, lightweight gradients); never layout size on scrolling lists.
 *  - Haptics only at commits or magnetic chart vertex snaps, never continuously while scrolling.
 *  - Nothing loops except loading states, active live-connection pulses, and subtle ambient hero light in Expressive mode.
 */
object LumenMotion {
    // Durations (ms)
    const val Short = 120      // press feedback, selection, small fades
    const val Medium = 280     // cards expanding, sheets, tab changes
    const val Long = 450       // full-screen and container transitions
    const val NumberRoll = 400
    const val Highlight = 1500 // new-entry highlight fade
    const val Shimmer = 1200
    const val Splash = 600
    const val AmbientBreathMs: Int = LumenMotionTokens.AmbientBreathMs
    const val CelebrationBurstMs: Int = LumenMotionTokens.CelebrationBurstMs

    // Stagger: 27 ms per item, first 8 items only
    const val StaggerStep = 27
    const val StaggerMaxItems = 8
    fun staggerDelay(index: Int): Int = index.coerceIn(0, StaggerMaxItems) * StaggerStep

    // Easing (legacy curves retained for compatibility)
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f) // enter
    val EmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f) // exit
    val Standard: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    // 2.4 Living Motion physics presets (generated from tokens/lumen.tokens.json)
    /** Fast, crisp spring for toggles, chips, press scale, and multi-stage CTA morphs. */
    fun <T> snappySpring(): SpringSpec<T> = spring(
        dampingRatio = LumenMotionTokens.SnappyDamping,
        stiffness = LumenMotionTokens.SnappyStiffness,
    )

    /** Smooth spatial spring for shared bounds, FLIP list placement, and axis shifts. */
    fun <T> spatialSpring(): SpringSpec<T> = spring(
        dampingRatio = LumenMotionTokens.SpatialDamping,
        stiffness = LumenMotionTokens.SpatialStiffness,
    )

    /** Elastic spring with gentle overshoot for expressive hero and milestone moments. */
    fun <T> expressiveSpring(): SpringSpec<T> = spring(
        dampingRatio = LumenMotionTokens.ExpressiveDamping,
        stiffness = LumenMotionTokens.ExpressiveStiffness,
    )

    /** Anything the finger drags and releases. */
    fun <T> gestureSpring(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)

    /** Badge pops, success ticks. Use sparingly. */
    fun <T> playfulSpring(): SpringSpec<T> = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)

    fun <T> enter(duration: Int = Medium, delay: Int = 0): FiniteAnimationSpec<T> =
        tween(duration, delay, EmphasizedDecelerate)

    fun <T> exit(duration: Int = Short): FiniteAnimationSpec<T> = tween(duration, 0, EmphasizedAccelerate)

    fun <T> standard(duration: Int = Short): FiniteAnimationSpec<T> = tween(duration, 0, Standard)
}

/** True when the user has turned animations off or scaled them to zero. */
internal val LocalLumenReducedMotion = staticCompositionLocalOf { false }

@Composable
internal fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
        scale == 0f
    }
}

/** Use for movement: returns [spec] normally, or an instant snap when motion is reduced. */
@Composable
@ReadOnlyComposable
fun <T> motionOrSnap(spec: AnimationSpec<T>): AnimationSpec<T> =
    if (LocalLumenReducedMotion.current || LocalLumenMotionTier.current == LumenMotionTier.Reduced) snap() else spec
