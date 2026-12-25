package com.lumen.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Material 3 slot mapping.
 * 2.0 changes: secondary has its own sage tone (tonal buttons, chips); tertiary = saffron "attention";
 * dark surfaces step up for separation (page #111413 → raised #222826 → overlay #2A302E).
 */
internal fun LumenPalette.toColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primarySoft, onPrimaryContainer = onPrimarySoft,
        inversePrimary = if (dark) LumenLightPalette.primary else LumenDarkPalette.primary,
        secondary = secondary, onSecondary = onSecondary,
        secondaryContainer = secondarySoft, onSecondaryContainer = onSecondarySoft,
        tertiary = attention, onTertiary = onAttention,
        tertiaryContainer = attention, onTertiaryContainer = onAttention,
        error = danger, onError = onDanger,
        errorContainer = dangerSoft, onErrorContainer = onDangerSoft,
        background = surface, onBackground = ink,
        surface = surface, onSurface = ink,
        surfaceVariant = surfaceSunken, onSurfaceVariant = inkMuted,
        surfaceTint = Color.Transparent, // Lumen steps surface colours explicitly; no M3 tint wash.
        surfaceBright = surfaceRaised,
        surfaceDim = surfaceSunken,
        surfaceContainerLowest = if (dark) surfaceSunken else surfaceRaised,
        surfaceContainerLow = surfaceRaised,
        surfaceContainer = surfaceRaised,
        surfaceContainerHigh = surfaceOverlay,
        surfaceContainerHighest = if (dark) surfaceOverlay else surfaceSunken,
        inverseSurface = if (dark) LumenLightPalette.surface else LumenDarkPalette.surfaceOverlay,
        inverseOnSurface = if (dark) LumenLightPalette.ink else LumenDarkPalette.ink,
        outline = outline, outlineVariant = line,
        scrim = scrim,
    )
}
