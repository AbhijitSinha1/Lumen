package com.lumen.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LumenShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),       // text fields, chips, menus
    medium = RoundedCornerShape(12.dp),     // tiles, small cards
    large = RoundedCornerShape(16.dp),      // cards, FAB, drawer edge (the renders now match this)
    extraLarge = RoundedCornerShape(28.dp), // dialogs, bottom sheets
)

/** Spacing and size scale (dp). */
object LumenSpace {
    val xs = 4.dp; val sm = 8.dp; val md = 12.dp; val lg = 16.dp; val xl = 24.dp; val xxl = 32.dp
    val gutter = 16.dp
    val touchTarget = 48.dp
    val buttonHeight = 48.dp
    val listMaxWidth = 720.dp
    /** Bottom padding for a scrolling list under a FAB / extended FAB (56 dp + 16 dp margin + 16 dp gap), so it never covers the last row. */
    val fabClearance = 88.dp
    /** Navigation sizes shared with web (lumen.css): rail is labelled, so 80 dp; persistent drawer 240 dp; modal drawer 300 dp. */
    val navRailWidth = 80.dp
    val navDrawerWidth = 240.dp
    val modalDrawerWidth = 300.dp
    /** Window breakpoints (dp/px): < medium → bottom nav; medium..large → rail; ≥ large → persistent drawer. */
    val breakpointMedium = 600.dp
    val breakpointExpanded = 840.dp
    val breakpointLarge = 1200.dp
}

/**
 * One surface per elevation level. Light theme separates with a shadow; dark theme with a lighter
 * surface colour. Every card also carries a 1 dp [LumenPalette.line] border, so cards read as
 * surfaces even where the shadow or step is subtle (2.0 fix: cards were 1.08–1.10:1 against the page).
 */
@Immutable
data class LumenSurface(val color: Color, val shadow: Dp, val border: BorderStroke?)

@Immutable
data class LumenElevation(
    /** Page. */
    val level0: LumenSurface,
    /** Cards, lists, top bar when scrolled, bottom nav. */
    val level1: LumenSurface,
    /** Menus, FAB, snackbar. */
    val level2: LumenSurface,
    /** Dialogs, sheets, drawer. */
    val level3: LumenSurface,
)

internal fun lumenElevation(p: LumenPalette, dark: Boolean) = LumenElevation(
    level0 = LumenSurface(p.surface, 0.dp, null),
    level1 = LumenSurface(p.surfaceRaised, if (dark) 0.dp else 1.dp, BorderStroke(1.dp, p.line)),
    level2 = LumenSurface(p.surfaceOverlay, if (dark) 0.dp else 3.dp, if (dark) BorderStroke(1.dp, p.line) else null),
    level3 = LumenSurface(p.surfaceOverlay, if (dark) 0.dp else 6.dp, null),
)

/** Convenience: the card border for the current theme. */
val cardBorder: BorderStroke
    @Composable @ReadOnlyComposable get() = BorderStroke(1.dp, LumenTheme.colors.line)
