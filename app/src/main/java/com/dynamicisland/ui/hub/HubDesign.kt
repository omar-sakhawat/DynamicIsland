/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.hub

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils

/**
 * 1.0.21 "Hub": ONE information architecture, two selectable visual worlds.
 *  - Light: One UI 8.5-like soft blue-grey canvas, white panels, pastel blue accent.
 *  - Dark: Linear/Nothing-like near-black canvas, hairline edges, violet accent.
 * The existing System / Light / Dark theme setting is the selector — no new setting needed.
 */
@Immutable
internal data class HubPalette(
    val dark: Boolean,
    val canvas: Color,
    val panel: Color,
    val panelRaised: Color,
    val hairline: Color,
    val accent: Color,
    val onPanel: Color,
    val muted: Color,
    val labelSpacing: TextUnit,
    val corner: Dp
)

internal val LocalHubPalette = staticCompositionLocalOf { hubPalette(false, Color(0xFF6B8CFF)) }

internal fun hubPalette(dark: Boolean, accent: Color): HubPalette =
    if (dark) HubPalette(
        dark = true,
        canvas = Color(0xFF0A0A0C),
        panel = Color(0xFF111115),
        panelRaised = Color(0xFF191920),
        hairline = Color(0xFF292930),
        accent = accent,
        onPanel = Color(0xFFF2F2F6),
        muted = Color(0xFF8B8B98),
        labelSpacing = 1.2.sp,
        corner = 16.dp
    ) else HubPalette(
        dark = false,
        canvas = Color(0xFFF3F6FC),
        panel = Color(0xFFFFFFFF),
        panelRaised = Color(0xFFEDF2FB),
        hairline = Color(0xFFDDE5F2),
        accent = accent,
        onPanel = Color(0xFF121A2B),
        muted = Color(0xFF64718A),
        labelSpacing = 0.15.sp,
        corner = 20.dp
    )

/** Accent grown from the user's chosen colour, tuned for each world's contrast. */
internal fun hubAccent(seed: Color, dark: Boolean): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hsl)
    // dark hubs read best with a soft violet-blue; light hubs with a deeper blue
    // 1.0.22: the dark world tilts the user's hue toward violet (the Linear/Nothing
    // signature) instead of merely lightening it; light keeps the exact chosen hue.
    val delta = ((265f - hsl[0] + 540f) % 360f) - 180f
    val hue = if (dark) (hsl[0] + delta * 0.55f + 360f) % 360f else hsl[0]
    return Color(
        ColorUtils.HSLToColor(
            floatArrayOf(hue, if (dark) 0.72f else 0.62f, if (dark) 0.74f else 0.52f)
        )
    )
}

/** Override the tonal roles of a normal Material scheme with the Hub worlds. */
internal fun ColorScheme.asHub(seed: Color, dark: Boolean): ColorScheme {
    val accent = hubAccent(seed, dark)
    return if (dark) copy(
        background = Color(0xFF0A0A0C),
        onBackground = Color(0xFFF2F2F6),
        surface = Color(0xFF111115),
        onSurface = Color(0xFFF2F2F6),
        surfaceVariant = Color(0xFF191920),
        onSurfaceVariant = Color(0xFF8B8B98),
        surfaceTint = accent,
        surfaceContainerLowest = Color(0xFF08080A),
        surfaceContainerLow = Color(0xFF121216),
        surfaceContainer = Color(0xFF151519),
        surfaceContainerHigh = Color(0xFF1C1C23),
        surfaceContainerHighest = Color(0xFF24242D),
        primary = accent,
        onPrimary = Color(0xFF16101F),
        primaryContainer = Color(0xFF2A2240),
        onPrimaryContainer = Color(0xFFE6DDFF),
        secondaryContainer = Color(0xFF1C1C23),
        onSecondaryContainer = Color(0xFFD8D8E2),
        outline = Color(0xFF34343C),
        outlineVariant = Color(0xFF26262D)
    ) else copy(
        background = Color(0xFFF3F6FC),
        onBackground = Color(0xFF121A2B),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF121A2B),
        surfaceVariant = Color(0xFFEDF2FB),
        onSurfaceVariant = Color(0xFF64718A),
        surfaceTint = accent,
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFF8FAFE),
        surfaceContainerHigh = Color(0xFFEDF2FB),
        surfaceContainerHighest = Color(0xFFE3EBF8),
        primary = accent,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE1ECFF),
        onPrimaryContainer = Color(0xFF142C55),
        secondaryContainer = Color(0xFFEDF2FB),
        onSecondaryContainer = Color(0xFF30415E),
        outline = Color(0xFFC8D3E6),
        outlineVariant = Color(0xFFE2EAF6)
    )
}
