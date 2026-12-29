// Theme.kt

package com.mochyy.mochymusic.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score
import com.mochyy.mochymusic.modules.skin.ActiveSkin
import com.mochyy.mochymusic.modules.skin.ActiveTheme
import com.mochyy.mochymusic.constants.AppThemeKey
import com.mochyy.mochymusic.constants.MaterialAccentKey
import com.mochyy.mochymusic.constants.MaterialDarkKey
import com.mochyy.mochymusic.constants.PopThemeKey
import com.mochyy.mochymusic.ui.theme.surfacepalette.SurfacePaletteSettings
import com.mochyy.mochymusic.ui.theme.surfacepalette.SurfaceTheme
import com.mochyy.mochymusic.ui.theme.surfacepalette.resolveSurfaceTokens
import com.mochyy.mochymusic.ui.theme.surfacepalette.toBikiThemeTokens
import com.mochyy.mochymusic.ui.component.FlickerTap
import com.mochyy.mochymusic.utils.rememberPreference

val DefaultThemeColor = Color(0xFF8E8E8E)

// mochy renders dark only, the light palette was never finished since large parts of the ui hardcode white text and dark glass so on a light mode phone the app looked broken rather than light, pinned here as one switch instead of being decided at every call site
const val ForceDarkTheme = true

// hoisted base palettes keep color scheme reference stability across recompositions
private val DarkBaseColorScheme = darkColorScheme(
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
)

private val LightBaseColorScheme = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E0E0),
    onPrimaryContainer = Color.Black,
    secondary = Color(0xFF333333),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCCCCC),
    onSecondaryContainer = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Color.Black,
    surfaceTint = Color.White,
)

@Composable
fun MochyTheme(
    darkTheme: Boolean = ForceDarkTheme,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Biki whole-app theme (Settings > Theme): Default keeps today's exact
    // look; a future theme (bright) supplies its own tokens/scheme here and
    // re-skins the whole app without touching any data.
    val (appThemeId) = rememberPreference(AppThemeKey, defaultValue = "default")
    val (materialAccentId) = rememberPreference(MaterialAccentKey, defaultValue = "violet")
    val (materialDark) = rememberPreference(MaterialDarkKey, defaultValue = true)
    val (popThemeId) = rememberPreference(PopThemeKey, defaultValue = "lemon")
    // Material 3 Expressive has ONE colour source: the attached generated
    // palettes. The existing saved materialAccent id is already the palette
    // name (green/blue/.../limegreen/rust/cocoa), so selection persists and
    // recomposes instantly with no saved-setting migration. materialDark is
    // still read above so the saved setting is untouched; the generated
    // schemes are dark schemes.
    val m3Scheme = if (appThemeId == "material")
        m3ExpressiveColorScheme(materialAccentId) else null
    // Pop keeps its existing palette resolver exactly as before.
    val paletteTokens = when (appThemeId) {
        "pop" -> if (popThemeId == "lemon") null
            else resolveSurfaceTokens(
                SurfacePaletteSettings(SurfaceTheme.POP, popThemeId = popThemeId),
                systemDark = false)
        else -> null
    }
    val appTheme = if (m3Scheme != null) {
        // Legacy tokens derive from the same scheme, never fixed violet.
        MaterialBikiTheme.copy(
            dark = true,
            colorScheme = m3Scheme,
            background = m3Scheme.surface,
            surface = m3Scheme.surface,
            card = m3Scheme.surfaceContainerHigh,
            ink = m3Scheme.onSurface,
            muted = m3Scheme.onSurfaceVariant,
            accent = m3Scheme.primary,
            line = m3Scheme.outlineVariant,
        )
    } else paletteTokens?.toBikiThemeTokens(
            SurfaceTheme.POP,
            com.mochyy.mochymusic.ui.theme.surfacepalette.ColorPalette(appThemeId, appThemeId, 0))
        ?.copy(id = appThemeId,
            nameRes = com.mochyy.mochymusic.R.string.theme_pop,
            descriptionRes = com.mochyy.mochymusic.R.string.theme_pop_desc)
        ?: bikiThemeById(appThemeId)
    val paletteActive = appThemeId == "material" || appThemeId == "pop"
    BikiPaletteState.light = !appTheme.dark
    BikiPaletteState.fluid = appTheme.id == "fluid"
    BikiPaletteState.surfaceInk = if (paletteActive) appTheme.ink else null
    BikiPaletteState.surfacePaper = if (paletteActive) appTheme.background else null
    BikiPaletteState.surfaceCard = if (paletteActive) appTheme.card else null
    BikiPaletteState.material = appThemeId == "material"
    BikiPaletteState.pop = appThemeId == "pop"
    BikiPaletteState.accent = appTheme.accent
    BikiPaletteState.cardAlt = appTheme.colorScheme.secondaryContainer
    BikiPaletteState.m3Scheme = m3Scheme
    FluidMotion.on = BikiPaletteState.fluid
    val baseColorScheme = if (appTheme.id == DefaultBikiTheme.id) {
        if (darkTheme) DarkBaseColorScheme else LightBaseColorScheme
    } else {
        appTheme.colorScheme
    }

    val look = ActiveSkin.theme
    val colorScheme = remember(baseColorScheme, pureBlack, darkTheme, look, appTheme) {
        // Material: the generated scheme is the only colour source, so no
        // pure-black or look overlay may repaint it. Other themes unchanged.
        if (m3Scheme != null) m3Scheme
        else if (appTheme.dark && darkTheme && pureBlack) {
            baseColorScheme.pureBlack(true)
        } else {
            baseColorScheme
        }.let { if (m3Scheme == null && appTheme.dark) it.withLook(look) else it }
    }

    val resolvedFonts = AppFonts.resolvedFonts()
    val typography = remember(resolvedFonts) { appTypography(resolvedFonts) }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = if (LookShapes.square) SquareShapes else DefaultShapes,
    ) {
      CompositionLocalProvider(LocalBikiTheme provides appTheme) {
        // material put its ripple here; a theme that flickers taps puts its flash on every plain tap instead
        if (look?.flickerPress == true) {
            CompositionLocalProvider(LocalIndication provides FlickerTap) {
                ProvideTextStyle(value = typography.bodyLarge, content = content)
            }
        } else {
            ProvideTextStyle(
                value = typography.bodyLarge,
                content = content
            )
        }
      }
    }
}

fun Bitmap.extractThemeColor(): Color {
    val colorsToPopulation = Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .swatches
        .associate { it.rgb to it.population }
    val rankedColors = Score.score(colorsToPopulation)
    return Color(rankedColors.first())
}

fun Bitmap.extractGradientColors(): List<Color> {
    val extractedColors = Palette.from(this)
        .maximumColorCount(64)
        .generate()
        .swatches
        .associate { it.rgb to it.population }

    val orderedColors = Score.score(extractedColors, 2, 0xff4285f4.toInt(), true)
        .sortedByDescending { Color(it).luminance() }

    return if (orderedColors.size >= 2)
        listOf(Color(orderedColors[0]), Color(orderedColors[1]))
    else
        listOf(Color(0xFF595959), Color(0xFF0D0D0D))
}

private val DefaultShapes = Shapes()

// material's own cards, sheets, fields and dialogs under a theme that squares every corner
private val SquareShapes = Shapes(
    extraSmall = RoundedCornerShape(0),
    small = RoundedCornerShape(0),
    medium = RoundedCornerShape(0),
    large = RoundedCornerShape(0),
    extraLarge = RoundedCornerShape(0),
)

// a look's theme colours laid over mochy's dark scheme, each one it leaves out stays mochy's
private fun ColorScheme.withLook(look: ActiveTheme?): ColorScheme {
    look ?: return this
    // the locals are named apart from the theme's colours, or the lambdas below would read a local instead of the theme
    val paper = look.color { background } ?: background
    val sheet = look.color { surface } ?: look.color { background } ?: surface
    val text = look.color { ink } ?: onSurface
    val soft = look.color { muted } ?: onSurfaceVariant
    val lit = look.color { accent } ?: primary
    val edge = look.color { line } ?: outline
    // containers stay pure surface when pure outline is on (no grey wash), or low-alpha ink over surface otherwise
    val pureOutline = look.theme.outline.value > 0f
    val container = if (pureOutline) sheet else text.copy(alpha = 0.16f).compositeOver(sheet)
    return copy(
        primary = lit,
        onPrimary = paper,
        primaryContainer = container,
        onPrimaryContainer = text,
        secondary = soft,
        onSecondary = paper,
        secondaryContainer = container,
        onSecondaryContainer = text,
        tertiary = lit,
        onTertiary = paper,
        background = paper,
        onBackground = text,
        surface = sheet,
        onSurface = text,
        surfaceVariant = sheet,
        onSurfaceVariant = soft,
        surfaceTint = sheet,
        surfaceContainerLowest = sheet,
        surfaceContainerLow = sheet,
        surfaceContainer = sheet,
        surfaceContainerHigh = container,
        surfaceContainerHighest = container,
        inverseSurface = text,
        inverseOnSurface = paper,
        outline = edge,
        outlineVariant = if (pureOutline) edge else soft,
    )
}

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
