// SurfacePaletteCompose.kt — adapter: SurfaceTokens -> Biki's existing theme system.
// Drop both files into ui/theme/ (package ...ui.theme.surfacepalette or flatten).
// Nothing here moves a button: it only supplies colours + material flags.

package com.mochyy.mochymusic.ui.theme.surfacepalette

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.mochyy.mochymusic.ui.theme.BikiThemeTokens
import com.mochyy.mochymusic.R

private fun Long.c() = Color(this)

fun SurfaceTokens.toColorScheme(): ColorScheme {
    return if (dark) darkColorScheme(
        primary = accent.c(), onPrimary = onAccent.c(),
        primaryContainer = float.c(), onPrimaryContainer = text.c(),
        secondary = accentText.c(), onSecondary = onAccent.c(),
        secondaryContainer = panelDark.c(), onSecondaryContainer = text.c(),
        background = bg.c(), onBackground = text.c(),
        surface = surface.c(), onSurface = text.c(),
        surfaceVariant = recessed.c(), onSurfaceVariant = textSecondary.c(),
        surfaceTint = bg.c(), outline = border.c(), outlineVariant = glassBorder.c(),
        surfaceContainerLowest = recessed.c(), surfaceContainerLow = panelDark.c(),
        surfaceContainer = surface.c(), surfaceContainerHigh = float.c(),
        surfaceContainerHighest = knob.c(),
        inverseSurface = text.c(), inverseOnSurface = bg.c(), scrim = Color.Black,
    ) else lightColorScheme(
        primary = accent.c(), onPrimary = onAccent.c(),
        primaryContainer = float.c(), onPrimaryContainer = text.c(),
        secondary = accentText.c(), onSecondary = onAccent.c(),
        secondaryContainer = panelDark.c(), onSecondaryContainer = text.c(),
        background = bg.c(), onBackground = text.c(),
        surface = surface.c(), onSurface = text.c(),
        surfaceVariant = recessed.c(), onSurfaceVariant = textSecondary.c(),
        surfaceTint = bg.c(), outline = border.c(), outlineVariant = glassBorder.c(),
        surfaceContainerLowest = recessed.c(), surfaceContainerLow = panelDark.c(),
        surfaceContainer = surface.c(), surfaceContainerHigh = float.c(),
        surfaceContainerHighest = knob.c(),
        inverseSurface = text.c(), inverseOnSurface = bg.c(), scrim = Color.Black,
    )
}

/** Reuse BikiThemeTokens so LocalBikiTheme/BikiPaper/BikiInk keep working. */
fun SurfaceTokens.toBikiThemeTokens(surface: SurfaceTheme, palette: ColorPalette): BikiThemeTokens =
    BikiThemeTokens(
        id = "${surface.id}:${palette.id}",
        nameRes = R.string.theme_fluid, // TODO strings: surface/palette names are data, not res
        descriptionRes = R.string.theme_fluid_desc,
        dark = dark,
        colorScheme = toColorScheme(),
        background = bg.c(), surface = this.surface.c(), card = card.c(),
        ink = text.c(), muted = textSecondary.c(), accent = accent.c(), line = border.c(),
    )

// Integration in Theme.kt (replace the appThemeId block, keep everything else):
//
//   val surface by rememberEnumPreference(SurfaceThemeKey, SurfaceTheme.DIVINE)
//   val paletteId by rememberPreference(ColorPaletteKey, "divine")
//   val mode by rememberEnumPreference(AppearanceModeKey, AppearanceMode.SYSTEM)
//   val tokens = remember(surface, paletteId, mode, isSystemInDarkTheme()) {
//       resolveSurfaceTokens(SurfacePaletteSettings(surface, paletteId, mode, ...),
//                            systemDark = isSystemInDarkTheme())
//   }
//   BikiPaletteState.light = !tokens.dark
//   BikiPaletteState.fluid = tokens.glassMaterial
//   FluidMotion.on = tokens.glassMaterial
//   val appTheme = tokens.toBikiThemeTokens(surface, colorPaletteById(paletteId))
//
// Legacy hardcoded colours: BikiInk/BikiPaper/bikiNeutral should read tokens
// (ink/bg/surface) instead of the light/fluid booleans once this lands —
// that is what makes all 49 palettes tint every screen, like Divine's CSS vars.
