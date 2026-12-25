package com.lumen.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.lumen.theme.motion.LocalLumenMotionTier
import com.lumen.theme.motion.LocalLumenReducedMotion
import com.lumen.theme.motion.LumenMotionTier
import com.lumen.theme.motion.rememberSystemReducedMotion

private val LocalLumenElevation = staticCompositionLocalOf { lumenElevation(LumenLightPalette, false) }
private val LocalLumenDark = staticCompositionLocalOf { false }
internal val LocalLumenDensity = staticCompositionLocalOf { LumenDensity.Comfortable }

/**
 * Layout density. Comfortable (default) is for touch. Compact (40 dp rows, 12 dp padding) is ONLY for
 * screens used with a fine pointer — desktop, ChromeOS with a mouse, large-screen tables — never for
 * touch-first phones; touch targets stay 48 dp either way.
 */
enum class LumenDensity(val rowMinHeight: Dp, val rowPaddingY: Dp, val rowPaddingX: Dp, val controlHeight: Dp) {
    Comfortable(64.dp, 12.dp, 16.dp, 48.dp),
    Compact(40.dp, 6.dp, 12.dp, 36.dp),
}

/**
 * Wrap every app's content in LumenTheme { ... }.
 * @param darkTheme follows the system by default.
 * @param reducedMotion follows the system "Remove animations" setting by default; when true,
 *   [motionTier] is unconditionally forced to [LumenMotionTier.Reduced].
 * @param density layout density (Comfortable for touch, Compact for fine-pointer desktop views).
 * @param motionTier motion expression level ([LumenMotionTier.Expressive] by default on Android).
 */
@Composable
fun LumenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reducedMotion: Boolean = rememberSystemReducedMotion(),
    density: LumenDensity = LumenDensity.Comfortable,
    motionTier: LumenMotionTier = LumenMotionTier.Expressive,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) LumenDarkPalette else LumenLightPalette
    val effectiveTier = if (reducedMotion) LumenMotionTier.Reduced else motionTier
    val effectiveReduced = effectiveTier == LumenMotionTier.Reduced

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            // 2.0 fix: unwrap ContextWrappers (Hilt, AppCompat, dialogs) instead of a bare cast.
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalLumenPalette provides palette,
        LocalLumenElevation provides lumenElevation(palette, darkTheme),
        LocalLumenNumeric provides LumenNumeric,
        LocalLumenReducedMotion provides effectiveReduced,
        LocalLumenMotionTier provides effectiveTier,
        LocalLumenDark provides darkTheme,
        LocalLumenDensity provides density,
    ) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(darkTheme),
            typography = LumenTypography,
            shapes = LumenShapes,
            content = content,
        )
    }
}

object LumenTheme {
    /** Every Lumen colour, including success, attention, category and soft tones Material has no slot for. */
    val colors: LumenPalette
        @Composable @ReadOnlyComposable get() = LocalLumenPalette.current

    /** Tabular figure styles: hero, row, small. */
    val numeric: LumenNumericStyles
        @Composable @ReadOnlyComposable get() = LocalLumenNumeric.current

    val elevation: LumenElevation
        @Composable @ReadOnlyComposable get() = LocalLumenElevation.current

    val reducedMotion: Boolean
        @Composable @ReadOnlyComposable get() = LocalLumenReducedMotion.current

    val motionTier: LumenMotionTier
        @Composable @ReadOnlyComposable get() = LocalLumenMotionTier.current

    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalLumenDark.current

    val density: LumenDensity
        @Composable @ReadOnlyComposable get() = LocalLumenDensity.current
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
