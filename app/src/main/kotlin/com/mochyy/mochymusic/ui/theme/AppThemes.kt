// AppThemes.kt
// Biki whole-app themes (Settings > Theme): a theme is one token palette that
// re-skins the entire app; switching never touches music, library or data.
// For now only Default ships (the current look). The next theme (bright) is
// added as another entry in BikiThemes with its own tokens and dark=false.

package com.mochyy.mochymusic.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.R

/** Whole-app look tokens. Screens read these (via [LocalBikiTheme] / MaterialTheme) instead of hardcoding colours. */
data class BikiThemeTokens(
    val id: String,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
    /** false for a bright/light theme */
    val dark: Boolean,
    val colorScheme: ColorScheme,
    val background: Color,
    val surface: Color,
    val card: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val line: Color,
)

val DefaultBikiTheme = BikiThemeTokens(
    id = "default",
    nameRes = R.string.theme_default,
    descriptionRes = R.string.theme_default_desc,
    dark = true,
    colorScheme = darkColorScheme(
        primary = Color(0xFFE0E0E0),
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF333333),
        onPrimaryContainer = Color.White,
        secondary = Color(0xFFB0B0B0),
        onSecondary = Color.Black,
        secondaryContainer = Color(0xFF2C2C2C),
        onSecondaryContainer = Color.White,
        background = Color.Black,
        onBackground = Color.White,
        surface = Color.Black,
        onSurface = Color.White,
        surfaceVariant = Color(0xFF1A1A1A),
        onSurfaceVariant = Color.White,
        surfaceTint = Color.Black,
    ),
    background = Color.Black,
    surface = Color.Black,
    card = Color(0xFF171718),
    ink = Color.White,
    muted = Color(0xFFAEAEB2),
    accent = Color.White,
    line = Color(0xFF2B2B2F),
)


val LightBikiTheme = BikiThemeTokens(
    id = "light",
    nameRes = R.string.theme_light,
    descriptionRes = R.string.theme_light_desc,
    dark = false,
    colorScheme = lightColorScheme(
        primary = Color(0xFF111318),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE8E9EC),
        onPrimaryContainer = Color(0xFF111318),
        secondary = Color(0xFF5A5F68),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFECEEF1),
        onSecondaryContainer = Color(0xFF111318),
        background = Color(0xFFFAFAFB),
        onBackground = Color(0xFF111318),
        surface = Color(0xFFFAFAFB),
        onSurface = Color(0xFF111318),
        surfaceVariant = Color(0xFFF0F1F3),
        onSurfaceVariant = Color(0xFF5A5F68),
        surfaceTint = Color(0xFFFAFAFB),
        outline = Color(0xFFD8DADE),
        outlineVariant = Color(0xFFECEEF1),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF4F5F7),
        surfaceContainer = Color(0xFFEFF0F2),
        surfaceContainerHigh = Color(0xFFE8E9EC),
        surfaceContainerHighest = Color(0xFFE0E1E5),
        inverseSurface = Color(0xFF111318),
        inverseOnSurface = Color.White,
        scrim = Color.Black,
    ),
    background = Color(0xFFFAFAFB),
    surface = Color.White,
    card = Color(0xFFF0F1F3),
    ink = Color(0xFF111318),
    muted = Color(0xFF6E737C),
    accent = Color(0xFF111318),
    line = Color(0xFFECEEF1),
)

/** Readymade themes shown in Settings > Theme, in display order. */
val BikiThemes: List<BikiThemeTokens> = listOf(DefaultBikiTheme, LightBikiTheme)

fun bikiThemeById(id: String?): BikiThemeTokens =
    BikiThemes.firstOrNull { it.id == id } ?: DefaultBikiTheme

/** The active whole-app theme tokens for the current composition. */
val LocalBikiTheme = staticCompositionLocalOf { DefaultBikiTheme }

/**
 * Snapshot state mirroring the active theme's brightness. Legacy screens
 * hardcode monochrome colours; reading these helpers in composition makes
 * them re-skin instantly when the theme switches, with no layout change.
 * Default values reproduce the original dark look exactly.
 */
object BikiPaletteState {
    var light by mutableStateOf(false)
}

/** White in Default, near-black ink in Light (text/icons/controls). */
val BikiInk: Color get() = if (BikiPaletteState.light) Color(0xFF111318) else Color.White

/** Black in Default, near-white paper in Light (backgrounds/scrims). */
val BikiPaper: Color get() = if (BikiPaletteState.light) Color(0xFFFAFAFB) else Color.Black

/** A neutral colour and its Light-theme counterpart. */
fun bikiNeutral(dark: Color, light: Color): Color = if (BikiPaletteState.light) light else dark

/** Dark artwork colour in Default, soft pastel version in Light. */
/** Minimal premium soft shadow, Light only; Default look untouched. Cheap: one dropShadow, no blur pass. */
fun Modifier.bikiSoftShadow(shape: Shape, radius: Dp = 14.dp, alpha: Float = 0.10f): Modifier =
    if (!BikiPaletteState.light) this
    else dropShadow(shape, Shadow(radius = radius, color = Color.Black.copy(alpha = alpha), offset = DpOffset(0.dp, 4.dp)))

fun bikiTint(dark: Color): Color {
    if (!BikiPaletteState.light) return dark
    fun mix(c: Float) = c + (1f - c) * 0.72f
    return Color(mix(dark.red), mix(dark.green), mix(dark.blue), dark.alpha)
}
