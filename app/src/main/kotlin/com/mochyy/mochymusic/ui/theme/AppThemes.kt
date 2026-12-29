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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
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


/** Fluid motion: Claude liquid-glass design - deep violet-black page, matte
 * frosted glass surfaces (white .17 -> .045 -> .085), violet accent, soft rim.
 * Placement/mechanism unchanged; only the material layer changes. */
val FluidBikiTheme = BikiThemeTokens(
    id = "fluid",
    nameRes = R.string.theme_fluid,
    descriptionRes = R.string.theme_fluid_desc,
    dark = true,
    colorScheme = darkColorScheme(
        primary = Color(0xFFC4B5FD),
        onPrimary = Color(0xFF1B1440),
        primaryContainer = Color(0xFF2A2145),
        onPrimaryContainer = Color.White,
        secondary = Color(0xFFF9A8D4),
        onSecondary = Color(0xFF2A1215),
        secondaryContainer = Color(0xFF33202E),
        onSecondaryContainer = Color.White,
        background = Color(0xFF05040B),
        onBackground = Color.White,
        surface = Color(0xFF0A0812),
        onSurface = Color.White,
        surfaceVariant = Color(0xFF1C1828),
        onSurfaceVariant = Color(0xFFC9C4D8),
        surfaceTint = Color(0xFF05040B),
        outline = Color(0x33FFFFFF),
        outlineVariant = Color(0x1FFFFFFF),
        surfaceContainerLowest = Color(0xFF05040B),
        surfaceContainerLow = Color(0xFF100D1C),
        surfaceContainer = Color(0xFF161225),
        surfaceContainerHigh = Color(0xFF1C1828),
        surfaceContainerHighest = Color(0xFF241E36),
        inverseSurface = Color.White,
        inverseOnSurface = Color(0xFF111318),
        scrim = Color.Black,
    ),
    background = Color(0xFF05040B),
    surface = Color(0xFF0A0812),
    card = Color(0xFF1C1828),
    ink = Color.White,
    muted = Color(0xFFB8B2CC),
    accent = Color(0xFFA78BFA),
    line = Color(0x24FFFFFF),
)


/** Material 3 Expressive: Claude design — violet on #15121B, tonal #37333D
 * surfaces, #D0BCFF primary, #513E7F container. Palette picks re-tint it. */
// Static entry is only the Violet palette from the attached generated file;
// Theme.kt replaces it with the selected palette's scheme at the root.
val MaterialBikiTheme = run {
    val scheme = m3ExpressiveColorScheme("violet")
    BikiThemeTokens(
        id = "material", nameRes = R.string.theme_material,
        descriptionRes = R.string.theme_material_desc, dark = true,
        colorScheme = scheme,
        background = scheme.surface, surface = scheme.surface,
        card = scheme.surfaceContainerHigh, ink = scheme.onSurface,
        muted = scheme.onSurfaceVariant, accent = scheme.primary,
        line = scheme.outlineVariant,
    )
}
val PopBikiTheme = BikiThemeTokens(
    id = "pop",
    nameRes = R.string.theme_pop,
    descriptionRes = R.string.theme_pop_desc,
    dark = false,
    colorScheme = lightColorScheme(
        primary = Color(0xFFFF7A59), onPrimary = Color(0xFF111111),
        primaryContainer = Color(0xFFFFD23F), onPrimaryContainer = Color(0xFF111111),
        secondary = Color(0xFF111111), onSecondary = Color.White,
        secondaryContainer = Color.White, onSecondaryContainer = Color(0xFF111111),
        background = Color(0xFFFFD23F), onBackground = Color(0xFF111111),
        surface = Color(0xFFFFD23F), onSurface = Color(0xFF111111),
        surfaceVariant = Color.White, onSurfaceVariant = Color(0xFF3D3D3D),
        surfaceTint = Color(0xFFFFD23F), outline = Color(0xFF111111),
        surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
        surfaceContainer = Color.White, surfaceContainerHigh = Color.White,
        surfaceContainerHighest = Color.White,
        inverseSurface = Color(0xFF111111), inverseOnSurface = Color.White,
        scrim = Color.Black,
    ),
    background = Color(0xFFFFD23F), surface = Color(0xFFFFD23F),
    card = Color.White, ink = Color(0xFF111111),
    muted = Color(0xFF3D3D3D), accent = Color(0xFFFF7A59),
    line = Color(0xFF111111),
)

/** Readymade themes shown in Settings > Theme, in display order. */
val BikiThemes: List<BikiThemeTokens> = listOf(DefaultBikiTheme, LightBikiTheme, FluidBikiTheme, MaterialBikiTheme, PopBikiTheme)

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
    var fluid by mutableStateOf(false)
    // Surface/palette tokens when active; null = classic Default/Light/Fluid
    var surfaceInk by mutableStateOf<Color?>(null)
    var surfacePaper by mutableStateOf<Color?>(null)
    var surfaceCard by mutableStateOf<Color?>(null)
    var material by mutableStateOf(false)
    var pop by mutableStateOf(false)
    var accent by mutableStateOf(Color.White)
    var cardAlt by mutableStateOf(Color.White)
    // The one Material 3 Expressive colour source (M3ExpressiveColors.kt),
    // mirrored here for non-composable legacy helpers. Null in every other theme.
    var m3Scheme by mutableStateOf<ColorScheme?>(null)
}

/** White in Default, near-black ink in Light (text/icons/controls). */
val BikiInk: Color get() = BikiPaletteState.surfaceInk ?: if (BikiPaletteState.light) Color(0xFF111318) else Color.White

/** Black in Default, near-white paper in Light (backgrounds/scrims). */
val BikiPaper: Color get() = BikiPaletteState.surfacePaper ?: when { BikiPaletteState.light -> Color(0xFFFAFAFB); BikiPaletteState.fluid -> Color(0xFF05040B); else -> Color.Black }

/** A neutral colour and its Light-theme counterpart. */
fun bikiNeutral(dark: Color, light: Color): Color = when {
    // Material: legacy neutral greys become scheme roles by lightness, so
    // surfaces, muted text and bright text all follow the selected palette.
    BikiPaletteState.material && BikiPaletteState.m3Scheme != null &&
        maxOf(dark.red, dark.green, dark.blue) - minOf(dark.red, dark.green, dark.blue) < 0.09f -> {
        val scheme = BikiPaletteState.m3Scheme!!
        val lum = 0.2126f * dark.red + 0.7152f * dark.green + 0.0722f * dark.blue
        when {
            lum < 0.32f -> scheme.surfaceContainerHigh
            lum < 0.72f -> scheme.onSurfaceVariant
            else -> scheme.onSurface
        }.copy(alpha = dark.alpha)
    }
    BikiPaletteState.surfaceCard != null && dark.red < 0.35f && dark.green < 0.35f && dark.blue < 0.4f ->
        BikiPaletteState.surfaceCard!!.copy(alpha = dark.alpha)
    BikiPaletteState.light -> light
    // Fluid: lift neutral surfaces toward violet glass, keep text colours
    BikiPaletteState.fluid && dark.red < 0.35f && dark.green < 0.35f && dark.blue < 0.4f ->
        Color(0xFF1C1828).copy(alpha = dark.alpha)
    else -> dark
}

/** Dark artwork colour in Default, soft pastel version in Light. */
/** Minimal premium soft shadow, Light only; Default look untouched. Cheap: one dropShadow, no blur pass. */
fun Modifier.bikiSoftShadow(shape: Shape, radius: Dp = 14.dp, alpha: Float = 0.10f): Modifier =
    when {
        BikiPaletteState.pop || BikiPaletteState.material -> bikiCardEffect(shape)
        !BikiPaletteState.light -> this
        else -> dropShadow(shape, Shadow(radius = radius, color = Color.Black.copy(alpha = alpha), offset = DpOffset(0.dp, 4.dp)))
    }

/** Claude Material/Pop card colours, cycling by seed so neighbouring boxes differ like the design. */
fun bikiCardColor(seed: Int = 0, fallback: Color): Color {
    val i = ((seed % 6) + 6) % 6
    return when {
        BikiPaletteState.pop -> listOf(Color.White, Color(0xFFFF7A59), Color(0xFFA98BF5),
            Color(0xFF6FE3A5), Color(0xFF7CC8F8), Color(0xFFFF9BD0))[i]
        // Material: scheme containers only, so every palette recolours cards.
        BikiPaletteState.material -> BikiPaletteState.m3Scheme?.let { scheme ->
            listOf(scheme.surfaceContainerHigh, scheme.secondaryContainer,
                scheme.primaryContainer, scheme.surfaceContainerHighest,
                scheme.tertiaryContainer, scheme.surfaceContainer)[i]
        } ?: fallback
        else -> fallback
    }
}

/** Text/icon colour that stays readable on bikiCardColor(seed). */
fun bikiCardInk(seed: Int = 0, fallback: Color): Color {
    val i = ((seed % 6) + 6) % 6
    return when {
        BikiPaletteState.pop -> Color(0xFF111111)
        BikiPaletteState.material -> BikiPaletteState.m3Scheme?.let { scheme ->
            listOf(scheme.onSurface, scheme.onSecondaryContainer,
                scheme.onPrimaryContainer, scheme.onSurface,
                scheme.onTertiaryContainer, scheme.onSurface)[i]
        } ?: fallback
        else -> fallback
    }
}

/** Claude M3 asymmetric corners: one 32dp corner rotating by seed, rest 14dp. */
fun bikiCardShape(seed: Int, base: Shape): Shape {
    if (BikiPaletteState.pop)
        return androidx.compose.foundation.shape.RoundedCornerShape(14.4.dp)
    if (!BikiPaletteState.material) return base
    // Claude canvas 1080 -> 390dp: 96px=34.6dp, 36px=13dp
    val big = androidx.compose.foundation.shape.CornerSize(34.6.dp)
    val small = androidx.compose.foundation.shape.CornerSize(13.dp)
    return when (((seed % 4) + 4) % 4) {
        0 -> androidx.compose.foundation.shape.RoundedCornerShape(big, small, small, small)
        1 -> androidx.compose.foundation.shape.RoundedCornerShape(small, big, small, small)
        2 -> androidx.compose.foundation.shape.RoundedCornerShape(small, small, big, small)
        else -> androidx.compose.foundation.shape.RoundedCornerShape(small, small, small, big)
    }
}

private fun outlinePath(shape: Shape, size: androidx.compose.ui.geometry.Size,
                        dir: androidx.compose.ui.unit.LayoutDirection,
                        density: androidx.compose.ui.unit.Density): Path =
    when (val o = shape.createOutline(size, dir, density)) {
        is Outline.Rounded -> Path().apply { addRoundRect(o.roundRect) }
        is Outline.Generic -> o.path
        is Outline.Rectangle -> Path().apply { addRect(o.rect) }
    }

/** Full Claude card effect: Pop = thick black border + hard offset shadow;
 *  Material = accent tonal shadow + soft accent rim. Drawn over content so
 *  call-site clip/background order cannot hide it. */
fun Modifier.bikiCardEffect(shape: Shape): Modifier = when {
    BikiPaletteState.pop -> this
        .drawBehind {
            val path = outlinePath(shape, size, layoutDirection, this)
            translate(4.3.dp.toPx(), 4.3.dp.toPx()) { drawPath(path, Color(0xFF111111)) }
        }
        .drawWithContent {
            drawContent()
            // stroke fully inside the bounds: a centred stroke put half
            // outside the box, where it merged with the offset shadow and
            // read as an uneven thick outline on bottom/right (biki25)
            val strokePx = 2.5.dp.toPx()
            val inset = strokePx / 2f
            translate(inset, inset) {
                drawPath(
                    outlinePath(shape, androidx.compose.ui.geometry.Size(
                        size.width - strokePx, size.height - strokePx), layoutDirection, this@drawWithContent),
                    Color(0xFF111111), style = Stroke(strokePx))
            }
        }
    // Claude M3 cards are flat: no shadow, no rim/glow (biki20 blue neon was wrong)
    BikiPaletteState.material -> this
    else -> this
}

/** Claude Pop page pattern: dots radial 4px/5px, 50px grid, opacity .16
 *  (= 18dp grid, black alpha .16 at 390dp). No-op in other themes. */
fun Modifier.bikiPageDots(): Modifier =
    if (!BikiPaletteState.pop) this else drawBehind {
        val step = 18.dp.toPx(); val r = 1.45.dp.toPx()
        var y = step / 2
        while (y < size.height) { var x = step / 2
            while (x < size.width) { drawCircle(Color(0xFF111111).copy(alpha = 0.16f), r, Offset(x, y)); x += step }
            y += step }
    }

/** Claude semantic card assignment (page/component exact, not hash cycle).
 *  Keys are normalised English titles/labels from the design boards. */
private fun bikiKey(key: String) = key.lowercase().replace(Regex("[^a-z]"), "")

fun bikiSemanticCardColor(key: String, fallback: Color): Color {
    val k = bikiKey(key)
    return when {
        BikiPaletteState.material -> BikiPaletteState.m3Scheme?.let { scheme -> when (k) {
            // Strongest / second / banner-accent / neutral, per role map.
            "songs", "audioquality" -> scheme.primaryContainer
            "playlists", "opensettings", "playback", "appbehaviour", "appbehavior" ->
                scheme.secondaryContainer
            "artists", "listeningstats", "appmanager", "version" -> scheme.tertiaryContainer
            "albums", "recentlyadded", "liked", "modules", "customisation",
            "customization", "nowplaying", "securityprivacy", "theme", "audiolab" ->
                scheme.surfaceContainerHigh
            // Mood tiles keep their fixed colours in every palette.
            "chill" -> Color(0xFF3A7CA5); "commute" -> Color(0xFFE6B422)
            "energize" -> Color(0xFFFFB020); "feelgood" -> Color(0xFF10B981)
            "focus" -> Color(0xFF8292A3); "gaming" -> Color(0xFFA078FF)
            "party" -> Color(0xFFE879F9); "romance" -> Color(0xFFFF8FA3)
            "sad" -> Color(0xFF9CA3AF); "sleep" -> Color(0xFF8083FF)
            "workout" -> Color(0xFFFF7F6E)
            else -> fallback
        } } ?: fallback
        BikiPaletteState.pop -> when (k) {
            "songs" -> Color.White; "playlists" -> Color(0xFFFF7A59)
            "albums" -> Color(0xFFA98BF5); "artists" -> Color(0xFF6FE3A5)
            "recentlyadded" -> Color.White; "liked" -> Color(0xFFFF9BD0)
            "opensettings" -> Color.White; "listeningstats" -> Color(0xFFFF7A59)
            "modules" -> Color.White; "version" -> Color(0xFF7CC8F8)
            "audiolab" -> Color.White; "playback" -> Color(0xFFA98BF5)
            "audioquality" -> Color(0xFF7CC8F8); "customisation", "customization" -> Color.White
            "nowplaying" -> Color(0xFF6FE3A5); "appmanager" -> Color.White
            "appbehaviour", "appbehavior" -> Color(0xFFFF9BD0)
            "securityprivacy" -> Color(0xFFFF7A59); "theme" -> Color.White
            "chill" -> Color(0xFF7CC8F8); "commute" -> Color.White
            "energize" -> Color(0xFFFF7A59); "feelgood" -> Color(0xFF6FE3A5)
            "focus" -> Color.White; "gaming" -> Color(0xFFA98BF5)
            "party" -> Color(0xFFFF9BD0); "romance" -> Color(0xFFFF7A59)
            "sad" -> Color.White; "sleep" -> Color(0xFFA98BF5)
            "workout" -> Color(0xFF6FE3A5)
            else -> fallback
        }
        else -> fallback
    }
}

fun bikiSemanticCardInk(key: String, fallback: Color): Color {
    val k = bikiKey(key)
    return when {
        BikiPaletteState.pop -> Color(0xFF111111)
        BikiPaletteState.material -> BikiPaletteState.m3Scheme?.let { scheme -> when (k) {
            "songs", "audioquality" -> scheme.onPrimaryContainer
            "playlists", "opensettings", "playback", "appbehaviour", "appbehavior" ->
                scheme.onSecondaryContainer
            "artists", "listeningstats", "appmanager", "version" -> scheme.onTertiaryContainer
            // Mood tile inks stay fixed with their tile colours.
            "chill" -> Color(0xFFFFFEFF); "commute" -> Color(0xFF5F4700)
            "energize" -> Color(0xFF6B4600); "feelgood" -> Color(0xFF00422B)
            "focus" -> Color(0xFF051622); "gaming" -> Color(0xFF14003B)
            "party" -> Color(0xFF68007B); "romance" -> Color(0xFF782539)
            "sad" -> Color(0xFF323943); "sleep" -> Color(0xFF01002B)
            "workout" -> Color(0xFF731710)
            else -> scheme.onSurface
        } } ?: fallback
        else -> fallback
    }
}

/** Big-corner position per Claude board (0=TL,1=TR,2=BR,3=BL). */
fun bikiSemanticShape(key: String, base: Shape): Shape {
    if (BikiPaletteState.pop)
        return androidx.compose.foundation.shape.RoundedCornerShape(14.4.dp)
    if (!BikiPaletteState.material) return base
    val corner = when (bikiKey(key)) {
        "songs", "opensettings", "audiolab", "appbehaviour", "appbehavior", "chill", "focus", "sad" -> 0
        "playlists", "listeningstats", "playback", "securityprivacy", "commute", "gaming", "sleep" -> 1
        "artists", "appmanager", "feelgood", "romance", "workout" -> 2
        "albums", "nowplaying", "energize", "party" -> 3
        "recentlyadded", "liked", "modules" ->
            return androidx.compose.foundation.shape.RoundedCornerShape(28.9.dp)
        "version", "audioquality" -> return androidx.compose.foundation.shape.RoundedCornerShape(
            androidx.compose.foundation.shape.CornerSize(28.9.dp),
            androidx.compose.foundation.shape.CornerSize(13.dp),
            androidx.compose.foundation.shape.CornerSize(28.9.dp),
            androidx.compose.foundation.shape.CornerSize(13.dp))
        "customisation", "customization" -> return androidx.compose.foundation.shape.RoundedCornerShape(
            androidx.compose.foundation.shape.CornerSize(13.dp),
            androidx.compose.foundation.shape.CornerSize(34.6.dp),
            androidx.compose.foundation.shape.CornerSize(13.dp),
            androidx.compose.foundation.shape.CornerSize(34.6.dp))
        else -> return base
    }
    return bikiCardShape(corner, base)
}

/** Claude M3 scallop/badge shape (12-lobe wavy disc) for icon chips/avatar. */
val BikiScallopShape: Shape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val cx = size.width / 2f; val cy = size.height / 2f
    val r = minOf(cx, cy)
    val lobes = 9; val steps = 144
    for (i in 0..steps) {
        val a = (i.toFloat() / steps) * 2f * Math.PI.toFloat()
        val rr = r * (0.935f + 0.065f * kotlin.math.cos(a * lobes))
        val x = cx + rr * kotlin.math.cos(a); val y = cy + rr * kotlin.math.sin(a)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

val BikiIsMaterial: Boolean get() = BikiPaletteState.material
val BikiIsPop: Boolean get() = BikiPaletteState.pop
/** Mini-player / dock solid colours (Claude): M3 mini violet, dock tonal; Pop white. */
val BikiMiniColor: Color? get() = when {
    BikiPaletteState.material -> BikiPaletteState.m3Scheme?.primaryContainer
    BikiPaletteState.pop -> Color.White
    else -> null
}
val BikiDockColor: Color? get() = when {
    BikiPaletteState.material -> BikiPaletteState.m3Scheme?.surfaceContainerHighest
    BikiPaletteState.pop -> Color.White
    else -> null
}
val BikiMiniInk: Color? get() = when {
    BikiPaletteState.material -> BikiPaletteState.m3Scheme?.onPrimaryContainer
    BikiPaletteState.pop -> Color(0xFF111111)
    else -> null
}
val BikiDockSelected: Color? get() = when {
    BikiPaletteState.material -> BikiPaletteState.m3Scheme?.primary
    BikiPaletteState.pop -> Color(0xFFFF7A59)
    else -> null
}
val BikiDockSelectedInk: Color? get() = when {
    BikiPaletteState.material -> BikiPaletteState.m3Scheme?.onPrimary
    BikiPaletteState.pop -> Color(0xFF111111)
    else -> null
}


fun bikiTint(dark: Color): Color {
    if (BikiPaletteState.material) {
        // Decorative artwork follows the selected palette's containers;
        // the input hue only picks which container, never a fixed colour.
        val scheme = BikiPaletteState.m3Scheme ?: return dark
        val pick = ((dark.red * 3f + dark.green * 5f + dark.blue * 7f) * 10f).toInt()
        return listOf(scheme.primaryContainer, scheme.secondaryContainer,
            scheme.tertiaryContainer, scheme.surfaceContainerHighest)[
            ((pick % 4) + 4) % 4].copy(alpha = dark.alpha)
    }
    if (BikiPaletteState.pop) {
        val f = 0.25f
        return Color(dark.red + (1f - dark.red) * f, dark.green + (1f - dark.green) * f,
            dark.blue + (1f - dark.blue) * f, dark.alpha)
    }
    if (!BikiPaletteState.light) return dark
    fun mix(c: Float) = c + (1f - c) * 0.72f
    return Color(mix(dark.red), mix(dark.green), mix(dark.blue), dark.alpha)
}
