/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynamicisland.R

internal object AppDesignTokens {
    // 1.0.9: M3 Expressive — larger, softer corners and airier grouping
    // 1.0.19 "Calm UI": one corner language, more air BETWEEN groups, less noise INSIDE them
    val CardCornerRadius = 20.dp
    val InnerCornerRadius = 14.dp
    val PillCornerRadius = 14.dp
    val SearchCornerRadius = 28.dp
    val CardPadding = 16.dp
    val GroupSpacing = 12.dp
    val SectionSpacing = 20.dp
}

internal val SmartIslandTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 23.sp,
        lineHeight = 29.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.12.sp
    ),
    bodySmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.18.sp
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp
    )
)

/**
 * v1.0.23 — Persian typography. Vazirmatn (SIL Open Font License 1.1) is bundled
 * so Persian text keeps proper glyph shapes, kerning and baseline in both themes.
 * Persian glyphs are taller than Latin ones, so every lineHeight is >= 1.5x fontSize.
 * See THIRD_PARTY_FONTS.md for attribution.
 */
internal val VazirmatnFontFamily = FontFamily(Font(R.font.vazirmatn))

internal val PersianTypography = Typography(
    headlineLarge = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 30.sp, lineHeight = 46.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 28.sp, lineHeight = 43.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 23.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 20.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 16.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 14.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 16.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 14.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 13.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 14.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 12.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = VazirmatnFontFamily, fontSize = 11.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
)

@Immutable
internal data class AppSemanticColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color
)

internal val LocalAppSemanticColors = staticCompositionLocalOf {
    appSemanticColors(dark = false, liquidGlass = false)
}

internal val MaterialTheme.semanticColors: AppSemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppSemanticColors.current

internal fun appSemanticColors(dark: Boolean, liquidGlass: Boolean): AppSemanticColors {
    val containerAlpha = if (liquidGlass) 0.78f else 1f
    return if (dark) {
        AppSemanticColors(
            success = Color(0xFF4ADE80),
            onSuccess = Color(0xFF003919),
            successContainer = Color(0xFF0A4725).copy(alpha = containerAlpha),
            onSuccessContainer = Color(0xFFA7F3D0),
            warning = Color(0xFFFBBF24),
            onWarning = Color(0xFF422C00),
            warningContainer = Color(0xFF563A00).copy(alpha = containerAlpha),
            onWarningContainer = Color(0xFFFDE68A),
            info = Color(0xFF60A5FA),
            onInfo = Color(0xFF002F65),
            infoContainer = Color(0xFF163D6E).copy(alpha = containerAlpha),
            onInfoContainer = Color(0xFFDBEAFE)
        )
    } else {
        AppSemanticColors(
            success = Color(0xFF15803D),
            onSuccess = Color(0xFFFFFFFF),
            successContainer = Color(0xFFDCFCE7).copy(alpha = containerAlpha),
            onSuccessContainer = Color(0xFF14532D),
            warning = Color(0xFFB45309),
            onWarning = Color(0xFFFFFFFF),
            warningContainer = Color(0xFFFEF3C7).copy(alpha = containerAlpha),
            onWarningContainer = Color(0xFF78350F),
            info = Color(0xFF1D4ED8),
            onInfo = Color(0xFFFFFFFF),
            infoContainer = Color(0xFFDBEAFE).copy(alpha = containerAlpha),
            onInfoContainer = Color(0xFF1E3A8A)
        )
    }
}
