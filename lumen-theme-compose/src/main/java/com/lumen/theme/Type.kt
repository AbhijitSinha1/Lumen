package com.lumen.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lumen.tokens.R

/*
 * Fonts are bundled in lumen-tokens/res/font (SIL OFL 1.1, licences in /licenses):
 *  - Display: DM Sans 600/700 (2.0 replaces Plus Jakarta Sans, which wasn't bundled in 1.x).
 *  - Body and all figures: Inter 400/500/600/700 (tabular figures; covers ₹, €, £, $ and other currency signs).
 * Both are Latin subsets. Text in other scripts (Devanagari, Kannada, …) falls back to the system font.
 */
val LumenDisplay = FontFamily(
    Font(R.font.dm_sans_semibold, FontWeight.SemiBold),
    Font(R.font.dm_sans_bold, FontWeight.Bold),
)
val LumenBody = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private fun display(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) =
    TextStyle(fontFamily = LumenDisplay, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp)

private fun body(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) =
    TextStyle(fontFamily = LumenBody, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp)

val LumenTypography = Typography(
    displayLarge = display(57, 64, FontWeight.Bold, -0.25),
    displayMedium = display(45, 52, FontWeight.Bold),
    displaySmall = display(36, 44, FontWeight.Bold, -0.5),
    headlineLarge = display(32, 40, FontWeight.Bold),
    headlineMedium = display(28, 36, FontWeight.Bold),
    headlineSmall = display(24, 32, FontWeight.SemiBold),
    titleLarge = display(22, 28, FontWeight.SemiBold),
    titleMedium = body(16, 24, FontWeight.SemiBold, 0.15),
    titleSmall = body(14, 20, FontWeight.SemiBold, 0.1),
    bodyLarge = body(16, 24, FontWeight.Normal, 0.15),
    bodyMedium = body(14, 20, FontWeight.Normal, 0.25),
    bodySmall = body(12, 16, FontWeight.Normal, 0.4),
    labelLarge = body(14, 20, FontWeight.SemiBold, 0.1),
    labelMedium = body(12, 16, FontWeight.SemiBold, 0.4),
    labelSmall = body(11, 16, FontWeight.Medium, 0.5),
)

/**
 * Numeric styles for any app that shows figures people compare: totals, counts, durations, scores,
 * prices. Inter with tabular figures ("tnum") so digits line up down a column and don't jiggle while
 * a value animates. [fractionScale] sizes a de-emphasised fractional part (decimals, paise, seconds).
 */
@Immutable
data class LumenNumericStyles(
    /** The one headline figure on a screen (a total, a streak, a score). */
    val hero: TextStyle,
    /** Right-aligned value in a list row. */
    val row: TextStyle,
    /** Section totals, chips, secondary figures. */
    val small: TextStyle,
    val fractionScale: Float = 0.72f,
)

private const val TABULAR = "tnum"

val LumenNumeric = LumenNumericStyles(
    hero = TextStyle(fontFamily = LumenBody, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 40.sp,
        letterSpacing = (-0.5).sp, fontFeatureSettings = TABULAR),
    row = TextStyle(fontFamily = LumenBody, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp,
        fontFeatureSettings = TABULAR),
    small = TextStyle(fontFamily = LumenBody, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp,
        letterSpacing = 0.2.sp, fontFeatureSettings = TABULAR),
)

internal val LocalLumenNumeric = staticCompositionLocalOf { LumenNumeric }
