// SurfacePalette.kt — Divine-style Surface theme + Color palette, separated for Biki.
//
// Studied from Divine (github.com/vdcoolok/divine, apps/web/src/lib/theme.ts +
// SettingsView.svelte Appearance > Theme). Values/mechanism ported, code rewritten
// in Kotlin; no Divine source copied. Divine is LGPL-3.0 — keep this note if shipped.
//
// Mechanism (exactly how Divine does it):
//   Surface theme  = HOW surfaces look:  Divine(dot) / Material 3 Expressive / Pop / Fluid motion
//   Color palette  = WHICH tint:         49 named seed colours, only for Divine + Fluid
//   Appearance     = dark / light / system (Material & Pop carry their own mode rules)
// Fluid is NOT a palette: it uses the same palette as Divine and only swaps the
// material layer to liquid glass. Material ignores Color palette (own accent seeds);
// Pop ignores it too (own 21 flat themes). Changing any of the three only re-skins:
// layout, button placement, order and function never change.
//
// This file is pure Kotlin (ARGB Longs, no Compose) so it can be dropped into
// ui/theme/ as-is; SurfacePaletteCompose.kt adapts it to BikiThemeTokens.

package com.mochyy.mochymusic.ui.theme.surfacepalette

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// ---------------------------------------------------------------- settings

enum class SurfaceTheme(val id: String, val label: String) {
    DIVINE("dot", "Divine"),
    MATERIAL("material", "Material 3 Expressive"),
    POP("pop", "Pop"),
    FLUID("fluid", "Fluid motion");

    /** Divine shows the Color palette row only for these two. */
    val usesColorPalette: Boolean get() = this == DIVINE || this == FLUID

    companion object {
        fun byId(id: String?): SurfaceTheme = entries.firstOrNull { it.id == id } ?: DIVINE
    }
}

enum class AppearanceMode(val id: String) {
    SYSTEM("system"), DARK("dark"), LIGHT("light");

    companion object {
        fun byId(id: String?): AppearanceMode = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

/** Everything the Theme section persists. Keys match Divine's setting names. */
data class SurfacePaletteSettings(
    val surface: SurfaceTheme = SurfaceTheme.DIVINE,
    val colorPaletteId: String = "divine",
    val mode: AppearanceMode = AppearanceMode.SYSTEM,
    val materialAccentId: String = "green",
    val materialDark: Boolean = false,
    val popThemeId: String = "paper",
    val popFollowSystem: Boolean = false,
) {
    companion object {
        const val KEY_SURFACE = "surfaceTheme"       // Divine: theme
        const val KEY_PALETTE = "colorPalette"       // Divine: color_palette
        const val KEY_MODE = "appearanceMode"        // Divine: theme_mode
        const val KEY_MATERIAL_ACCENT = "materialAccent"
        const val KEY_MATERIAL_DARK = "materialDark"
        const val KEY_POP_THEME = "popTheme"
        const val KEY_POP_FOLLOW_SYSTEM = "popFollowSystem"
    }
}

// ---------------------------------------------------------------- palettes

data class ColorPalette(val id: String, val label: String, val seed: Long)

/** Divine's 49 palettes, same order/labels/seeds (SettingsView dropdown order). */
val ColorPalettes: List<ColorPalette> = listOf(
    ColorPalette("divine", "Divine", 0xFFF2F2EE),
    ColorPalette("soft-pink", "Soft Pink", 0xFFF8C8DC),
    ColorPalette("soft-lavender", "Soft Lavender", 0xFFE6D6F8),
    ColorPalette("soft-mint", "Soft Mint", 0xFFCDEFE0),
    ColorPalette("soft-peach", "Soft Peach", 0xFFFDE0CF),
    ColorPalette("soft-sky", "Soft Sky", 0xFFD4EAF8),
    ColorPalette("rose", "Rose", 0xFFFF8FA3),
    ColorPalette("coral", "Coral", 0xFFFF7F6E),
    ColorPalette("red", "Red", 0xFFEF4444),
    ColorPalette("crimson", "Crimson", 0xFFDC143C),
    ColorPalette("rust", "Rust", 0xFFC65D3B),
    ColorPalette("orange", "Orange", 0xFFFF9F43),
    ColorPalette("amber", "Amber", 0xFFFFB020),
    ColorPalette("gold", "Gold", 0xFFE6B422),
    ColorPalette("yellow", "Yellow", 0xFFFDE047),
    ColorPalette("lemon", "Lemon", 0xFFFFF3A3),
    ColorPalette("lime", "Lime", 0xFFA3E635),
    ColorPalette("green", "Green", 0xFF22C55E),
    ColorPalette("emerald", "Emerald", 0xFF10B981),
    ColorPalette("forest", "Forest", 0xFF4F7942),
    ColorPalette("sage", "Sage", 0xFFA3B18A),
    ColorPalette("olive", "Olive", 0xFF9CA65A),
    ColorPalette("mint", "Mint", 0xFFB8F2D8),
    ColorPalette("teal", "Teal", 0xFF14B8A6),
    ColorPalette("turquoise", "Turquoise", 0xFF2DD4BF),
    ColorPalette("cyan", "Cyan", 0xFF22D3EE),
    ColorPalette("ice", "Ice", 0xFFCFFAFE),
    ColorPalette("sky", "Sky", 0xFF38BDF8),
    ColorPalette("azure", "Azure", 0xFF3B82F6),
    ColorPalette("blue", "Blue", 0xFF2563EB),
    ColorPalette("ocean", "Ocean", 0xFF3A7CA5),
    ColorPalette("indigo", "Indigo", 0xFF6366F1),
    ColorPalette("periwinkle", "Periwinkle", 0xFFC3D0FF),
    ColorPalette("violet", "Violet", 0xFF8B5CF6),
    ColorPalette("purple", "Purple", 0xFFA855F7),
    ColorPalette("orchid", "Orchid", 0xFFE5B8F4),
    ColorPalette("magenta", "Magenta", 0xFFD946EF),
    ColorPalette("fuchsia", "Fuchsia", 0xFFE879F9),
    ColorPalette("plum", "Plum", 0xFFB05C9E),
    ColorPalette("peach", "Peach", 0xFFFFCBA4),
    ColorPalette("apricot", "Apricot", 0xFFFBCEB1),
    ColorPalette("rose-gold", "Rose Gold", 0xFFE8B4A0),
    ColorPalette("sand", "Sand", 0xFFE7D7B8),
    ColorPalette("latte", "Latte", 0xFFD9B99B),
    ColorPalette("cocoa", "Cocoa", 0xFFA67C52),
    ColorPalette("tan", "Tan", 0xFFD2B48C),
    ColorPalette("slate", "Slate", 0xFF708090),
    ColorPalette("graphite", "Graphite", 0xFF6B7280),
    ColorPalette("steel", "Steel", 0xFF9CA3AF),
)

fun colorPaletteById(id: String?): ColorPalette =
    ColorPalettes.firstOrNull { it.id == id } ?: ColorPalettes[0]

/** Material surface seed accents (Divine ACCENTS, dark value = seed). */
val MaterialAccents: List<ColorPalette> = listOf(
    "green" to 0xFF1DB954, "blue" to 0xFF4C8DFF, "purple" to 0xFFA98BFF,
    "pink" to 0xFFF472B6, "red" to 0xFFF2545B, "orange" to 0xFFFB923C,
    "yellow" to 0xFFFACC15, "teal" to 0xFF2DD4BF, "mono" to 0xFFF2F2F2,
    "lime" to 0xFFA3E635, "emerald" to 0xFF34D399, "cyan" to 0xFF22D3EE,
    "sky" to 0xFF38BDF8, "indigo" to 0xFF818CF8, "violet" to 0xFFC4B5FD,
    "magenta" to 0xFFF0ABFC, "rose" to 0xFFFDA4AF, "coral" to 0xFFFF8A7A,
    "amber" to 0xFFFBBF24, "gold" to 0xFFEAB308, "limegreen" to 0xFF84CC16,
    "turquoise" to 0xFF5EEAD4, "azure" to 0xFF60A5FA, "plum" to 0xFFD8B4FE,
    "rust" to 0xFFFB923C, "cocoa" to 0xFFD6B48C,
).map { (id, seed) -> ColorPalette(id, id.replaceFirstChar { it.uppercase() }, seed) }

// ---------------------------------------------------------------- tokens

/** Resolved whole-app colours. Field names follow Divine's palette roles. */
data class SurfaceTokens(
    val dark: Boolean,
    val bg: Long, val surface: Long, val card: Long,
    val text: Long, val textSecondary: Long,
    val accent: Long, val accentText: Long, val onAccent: Long,
    val border: Long, val recessed: Long, val float: Long,
    val knob: Long, val panelDark: Long, val frostTint: Long,
    val glassChrome: Long, val glassIdle: Long, val glassPanel: Long,
    val glassMenu: Long, val glassHover: Long,
    val glassBorder: Long, val glassBorderSoft: Long, val glassBorderStrong: Long,
    val glassFill: Long, val glassFillSoft: Long, val glassFillStrong: Long,
    val glassFillStronger: Long, val glassFillActive: Long,
    val inkBright: Long, val inkSoft: Long, val inkMuted: Long, val inkFaint: Long,
    val skeleton: Long, val chipBg: Long, val scrim: Long, val artBg: Long,
    val cardGradientTop: Long, val cardGradientMid: Long, val cardGradientBottom: Long,
    // material-layer flags: the ONLY thing a surface change is allowed to flip
    val glassMaterial: Boolean,   // Fluid: liquid-glass controls/dock/cards
    val flatMaterial: Boolean,    // Material/Pop: flat surfaces, no glass blur
    val popOutlineDp: Float = 0f, // Pop ink outline (bold = 2.5), 0 elsewhere
    val popShadowOffsetDp: Float = 0f,
)

// Divine base palettes (DOT_DARK / DOT_LIGHT), glass alphas included.
private fun baseTokens(dark: Boolean): SurfaceTokens = if (dark) SurfaceTokens(
    dark = true,
    bg = 0xFF0A0A0A, surface = 0xFF1A1A1A, card = 0xFF1A1A1A,
    text = 0xFFF2F2EE, textSecondary = 0xFF8C8C87,
    accent = 0xFFF2F2EE, accentText = 0xFFFF453A, onAccent = 0xFF0A0A0A,
    border = 0xFF262626, recessed = 0xFF030303, float = 0xFF1C1C1C,
    knob = 0xFF242424, panelDark = 0xFF161616, frostTint = 0x5208080E,
    glassChrome = 0xD11C1C1C, glassIdle = 0x8F202020, glassPanel = 0xE6161616,
    glassMenu = 0xF21C1C1C, glassHover = 0xDB282828,
    glassBorder = 0x1AFFFFFF, glassBorderSoft = 0x12FFFFFF, glassBorderStrong = 0x2EFFFFFF,
    glassFill = 0x0EFFFFFF, glassFillSoft = 0x0AFFFFFF, glassFillStrong = 0x14FFFFFF,
    glassFillStronger = 0x21FFFFFF, glassFillActive = 0x16FFFFFF,
    inkBright = 0xD1F2F2EE, inkSoft = 0x8FF2F2EE, inkMuted = 0x6BF2F2EE, inkFaint = 0x61F2F2EE,
    skeleton = 0x14F2F2EE, chipBg = 0xB8222222, scrim = 0x940A0A0A, artBg = 0xFF151515,
    cardGradientTop = 0xFF1D1D1D, cardGradientMid = 0xFF141414, cardGradientBottom = 0xFF101010,
    glassMaterial = false, flatMaterial = false,
) else SurfaceTokens(
    dark = false,
    bg = 0xFFF4F3EE, surface = 0xFFFFFFFF, card = 0xFFFFFFFF,
    text = 0xFF141412, textSecondary = 0xFF6D6C67,
    accent = 0xFF141412, accentText = 0xFFE5342A, onAccent = 0xFFFFFFFF,
    border = 0xFFD9D7CF, recessed = 0xFFE8E6DF, float = 0xFFFFFFFF,
    knob = 0xFFF7F6F2, panelDark = 0xFFEFEEE8, frostTint = 0x8CFAF9F4,
    glassChrome = 0xDBFFFFFF, glassIdle = 0xB8FFFFFF, glassPanel = 0xF5FFFFFF,
    glassMenu = 0xF7FFFFFF, glassHover = 0xFAFFFFFF,
    glassBorder = 0x1F141412, glassBorderSoft = 0x14141412, glassBorderStrong = 0x38141412,
    glassFill = 0x0E141412, glassFillSoft = 0x0A141412, glassFillStrong = 0x14141412,
    glassFillStronger = 0x1F141412, glassFillActive = 0x16141412,
    inkBright = 0xD1141412, inkSoft = 0x94141412, inkMuted = 0x75141412, inkFaint = 0x6B141412,
    skeleton = 0x14141412, chipBg = 0xDBE8E6DF, scrim = 0x52141412, artBg = 0xFFE8E6DF,
    cardGradientTop = 0xFFFFFFFF, cardGradientMid = 0xFFF4F3EE, cardGradientBottom = 0xFFECEAE4,
    glassMaterial = false, flatMaterial = false,
)

// ---------------------------------------------------------------- colour math

private fun rgb(argb: Long) = Triple(
    ((argb shr 16) and 0xFF).toInt(), ((argb shr 8) and 0xFF).toInt(), (argb and 0xFF).toInt(),
)

private fun argb(r: Int, g: Int, b: Int, a: Int = 0xFF): Long =
    (a.coerceIn(0, 255).toLong() shl 24) or
        (r.coerceIn(0, 255).toLong() shl 16) or
        (g.coerceIn(0, 255).toLong() shl 8) or b.coerceIn(0, 255).toLong()

private fun withAlpha(argb: Long, alpha: Double): Long =
    ((alpha * 255).roundToInt().coerceIn(0, 255).toLong() shl 24) or (argb and 0xFFFFFF)

/** RGB -> HSL (h 0..360, s/l 0..100), same as Divine rgbToHsl. */
private fun rgbToHsl(argb: Long): Triple<Double, Double, Double> {
    val (r, g, b) = rgb(argb)
    val rn = r / 255.0; val gn = g / 255.0; val bn = b / 255.0
    val mx = max(rn, max(gn, bn)); val mn = min(rn, min(gn, bn))
    val l = (mx + mn) / 2
    if (mx == mn) return Triple(0.0, 0.0, l * 100)
    val d = mx - mn
    val sat = if (l > 0.5) d / (2 - mx - mn) else d / (mx + mn)
    var h = when (mx) {
        rn -> ((gn - bn) / d + if (gn < bn) 6 else 0) / 6
        gn -> ((bn - rn) / d + 2) / 6
        else -> ((rn - gn) / d + 4) / 6
    }
    if (h < 0) h += 1
    return Triple(h * 360, sat * 100, l * 100)
}

private fun hslToArgb(h: Double, s: Double, l: Double): Long {
    val hue = ((h % 360) + 360) % 360
    val sn = s.coerceIn(0.0, 100.0) / 100
    val ln = l.coerceIn(0.0, 100.0) / 100
    val c = (1 - abs(2 * ln - 1)) * sn
    val x = c * (1 - abs((hue / 60) % 2 - 1))
    val m = ln - c / 2
    val (r, g, b) = when {
        hue < 60 -> Triple(c, x, 0.0); hue < 120 -> Triple(x, c, 0.0)
        hue < 180 -> Triple(0.0, c, x); hue < 240 -> Triple(0.0, x, c)
        hue < 300 -> Triple(x, 0.0, c); else -> Triple(c, 0.0, x)
    }
    return argb(((r + m) * 255).roundToInt(), ((g + m) * 255).roundToInt(), ((b + m) * 255).roundToInt())
}

// ---------------------------------------------------------------- builders

/**
 * Divine buildPalette: one seed colour tints the whole interface.
 * Saturation clamped 32..82, every role = same hue at a fixed sat-scale/lightness,
 * so any of the 49 seeds stays readable in dark and light. "divine" = base as-is;
 * "soft-pink" is Divine's one hand-built light palette (forces light mode).
 */
fun buildPaletteTokens(palette: ColorPalette, dark: Boolean): SurfaceTokens {
    if (palette.id == "soft-pink") return softPinkTokens()
    val base = baseTokens(dark)
    if (palette.id == "divine") return base
    val (h, rawSat, _) = rgbToHsl(palette.seed)
    val sat = rawSat.coerceIn(32.0, 82.0)
    fun tint(satScale: Double, light: Double) = hslToArgb(h, sat * satScale, light)
    val bg = if (dark) tint(0.34, 7.0) else tint(0.72, 95.0)
    val surface = if (dark) tint(0.30, 11.0) else tint(0.45, 99.0)
    val surfaceSoft = if (dark) tint(0.32, 14.0) else tint(0.45, 97.0)
    val onAccent = if (dark) tint(0.42, 9.0) else tint(0.46, 15.0)
    return base.copy(
        bg = bg, surface = surface, card = surface,
        text = if (dark) tint(0.16, 95.0) else tint(0.26, 11.0),
        textSecondary = if (dark) tint(0.14, 62.0) else tint(0.14, 39.0),
        accent = palette.seed,
        accentText = if (dark) tint(0.88, 78.0) else tint(0.78, 47.0),
        onAccent = onAccent,
        border = if (dark) tint(0.30, 21.0) else tint(0.42, 86.0),
        recessed = if (dark) tint(0.28, 5.0) else tint(0.45, 91.0),
        float = if (dark) tint(0.28, 13.0) else tint(0.35, 100.0),
        knob = if (dark) tint(0.28, 16.0) else tint(0.40, 97.0),
        panelDark = if (dark) tint(0.28, 9.0) else tint(0.42, 92.0),
        skeleton = withAlpha(palette.seed, if (dark) 0.10 else 0.24),
        glassChrome = withAlpha(surface, if (dark) 0.82 else 0.86),
        glassIdle = withAlpha(surfaceSoft, if (dark) 0.56 else 0.72),
        glassPanel = withAlpha(surface, if (dark) 0.90 else 0.96),
        glassMenu = withAlpha(tint(0.26, if (dark) 13.0 else 100.0), if (dark) 0.95 else 0.97),
        glassHover = withAlpha(tint(0.32, if (dark) 17.0 else 97.0), if (dark) 0.86 else 0.98),
        artBg = if (dark) tint(0.30, 11.0) else tint(0.45, 96.0),
        chipBg = withAlpha(tint(0.38, if (dark) 16.0 else 96.0), if (dark) 0.72 else 0.86),
        cardGradientTop = if (dark) tint(0.34, 14.0) else tint(0.30, 100.0),
        cardGradientMid = if (dark) tint(0.28, 10.0) else tint(0.45, 98.0),
        cardGradientBottom = if (dark) tint(0.24, 8.0) else tint(0.52, 95.0),
    )
}

private fun softPinkTokens(): SurfaceTokens = baseTokens(false).copy(
    dark = false,
    bg = 0xFFF8C8DC, surface = 0xFFFBD9E7, card = 0xFFFBD9E7,
    text = 0xFF2B1A22, textSecondary = 0xFF72505F,
    accent = 0xFFFFFCFE, accentText = 0xFFFFF7FB, onAccent = 0xFF3A1E2B,
    border = 0xFFE7ADC4, recessed = 0xFFF2BDD1, float = 0xFFFCDDE9,
    knob = 0xFFFAD2E2, panelDark = 0xFFF5C1D6, frostTint = 0x73FFF5FA,
    glassChrome = 0xDBFAD5E4, glassIdle = 0xB8FBdCE9, glassPanel = 0xF0FCE2ED,
    glassMenu = 0xF5FDE8F1, glassHover = 0xEBFFF4F9,
    glassBorder = 0x297A3C54, glassBorderSoft = 0x1A7A3C54, glassBorderStrong = 0x427A3C54,
    glassFill = 0x52FFFCFE, glassFillSoft = 0x38FFFCFE, glassFillStrong = 0x73FFFCFE,
    glassFillStronger = 0x99FFFCFE, glassFillActive = 0x80FFFCFE,
    skeleton = 0x61FFFCFE, chipBg = 0x6BFFFAFC, scrim = 0x4D462030, artBg = 0xFFF7CCDE,
    cardGradientTop = 0xFFFDEAF2, cardGradientMid = 0xFFFBD9E7, cardGradientBottom = 0xFFF8CCDF,
)

/** Pop: 21 flat neo-brutalist themes (bg, surface, text, secondary, accent). */
data class PopTheme(val id: String, val label: String, val bg: Long, val surface: Long,
                    val text: Long, val textSecondary: Long, val accent: Long)

val PopThemes: List<PopTheme> = listOf(
    PopTheme("paper", "Paper", 0xFFFBFAF5, 0xFFFFFFFF, 0xFF111111, 0xFF5A5A5A, 0xFFD4F25A),
    PopTheme("lilac", "Lilac", 0xFFA98BF5, 0xFFFFFFFF, 0xFF111111, 0xFF33265A, 0xFFD4F25A),
    PopTheme("lemon", "Lemon", 0xFFFFD23F, 0xFFFFFFFF, 0xFF111111, 0xFF5A4A10, 0xFFFF7A59),
    PopTheme("bubblegum", "Bubblegum", 0xFFFF9BD0, 0xFFFFFFFF, 0xFF111111, 0xFF5E2445, 0xFFFFD23F),
    PopTheme("sky", "Sky", 0xFF7CC8F8, 0xFFFFFFFF, 0xFF111111, 0xFF173F5C, 0xFFFFD23F),
    PopTheme("mint", "Mint", 0xFF6FE3A5, 0xFFFFFFFF, 0xFF111111, 0xFF174D31, 0xFFA98BF5),
    PopTheme("night", "Night", 0xFF161618, 0xFF222226, 0xFFF4F4F0, 0xFFA4A4A0, 0xFFD4F25A),
    PopTheme("grape", "Grape", 0xFF1E1530, 0xFF2C2145, 0xFFF4F0FF, 0xFFB2A6D6, 0xFFFF9BD0),
    PopTheme("rose", "Rose", 0xFFFFB3C6, 0xFFFFFFFF, 0xFF111111, 0xFF5C2033, 0xFFFF7A59),
    PopTheme("coral", "Coral", 0xFFFF8F80, 0xFFFFFFFF, 0xFF111111, 0xFF5A1F18, 0xFFFFD23F),
    PopTheme("peach", "Peach", 0xFFFFD1A9, 0xFFFFFFFF, 0xFF111111, 0xFF5A3410, 0xFFA98BF5),
    PopTheme("butter", "Butter", 0xFFFFF1A8, 0xFFFFFFFF, 0xFF111111, 0xFF5A4A10, 0xFFFF7A59),
    PopTheme("lavender", "Lavender", 0xFFD6C4FF, 0xFFFFFFFF, 0xFF111111, 0xFF3A2A66, 0xFFD4F25A),
    PopTheme("ocean", "Ocean", 0xFF8FD3F4, 0xFFFFFFFF, 0xFF111111, 0xFF0B3A5C, 0xFFFFD23F),
    PopTheme("forest", "Forest", 0xFF9ED9B4, 0xFFFFFFFF, 0xFF111111, 0xFF14402A, 0xFFFFD23F),
    PopTheme("teal", "Teal", 0xFF7FE3DC, 0xFFFFFFFF, 0xFF111111, 0xFF0E4744, 0xFFFF7A59),
    PopTheme("sand", "Sand", 0xFFF0DFC0, 0xFFFFFFFF, 0xFF111111, 0xFF57452A, 0xFFFF7A59),
    PopTheme("coffee", "Coffee", 0xFF2A211C, 0xFF3A2D26, 0xFFF7EFE8, 0xFFB8A79A, 0xFFFFD23F),
    PopTheme("midnight", "Midnight", 0xFF111827, 0xFF1F2937, 0xFFF0F4FF, 0xFFA8B3CF, 0xFFFF9BD0),
    PopTheme("plum", "Plum", 0xFF2B1530, 0xFF3D2145, 0xFFFAF0FF, 0xFFC4A9CE, 0xFFFFD23F),
    PopTheme("ember", "Ember", 0xFF2A1512, 0xFF3D211C, 0xFFFFF1EC, 0xFFC9A69D, 0xFFD4F25A),
)

private fun isLight(argb: Long): Boolean {
    val (r, g, b) = rgb(argb)
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0 > 0.55
}

private fun flatTokens(dark: Boolean, bg: Long, surface: Long, text: Long,
                       secondary: Long, accent: Long, border: Long): SurfaceTokens =
    baseTokens(dark).copy(
        dark = dark, bg = bg, surface = surface, card = surface,
        text = text, textSecondary = secondary, accent = accent, accentText = accent,
        onAccent = 0xFF111111, border = border, recessed = surface, float = surface,
        knob = surface, panelDark = surface,
        glassChrome = surface, glassIdle = surface, glassPanel = surface,
        glassMenu = surface, glassHover = surface,
        glassBorder = border, glassBorderSoft = border, glassBorderStrong = border,
        glassFill = surface, glassFillSoft = surface, glassFillStrong = surface,
        glassFillStronger = surface, glassFillActive = accent,
        inkBright = withAlpha(text, 0.82), inkSoft = withAlpha(text, 0.58),
        inkMuted = withAlpha(text, 0.46), inkFaint = withAlpha(text, 0.42),
        skeleton = withAlpha(text, if (dark) 0.08 else 0.10),
        chipBg = surface, scrim = 0x6B000000, artBg = surface,
        cardGradientTop = surface, cardGradientMid = surface, cardGradientBottom = surface,
        glassMaterial = false, flatMaterial = true,
    )

/**
 * Material 3 Expressive: Divine seeds SchemeTonalSpot (HCT) from the accent.
 * Biki already ships Material3, so the Compose adapter feeds [seed] to
 * dynamicLight/DarkColorScheme-style tonal generation; here the same seed is
 * expanded with the HSL tint ladder as a dependency-free fallback.
 */
fun buildMaterialTokens(accentId: String, dark: Boolean): SurfaceTokens {
    val seed = MaterialAccents.firstOrNull { it.id == accentId }?.seed ?: 0xFF1DB954
    val tinted = buildPaletteTokens(ColorPalette("material", "Material", seed), dark)
    return flatTokens(dark, tinted.bg, tinted.surface, tinted.text,
        tinted.textSecondary, tinted.accent, tinted.border)
        .copy(accentText = tinted.accentText, onAccent = tinted.onAccent,
              recessed = tinted.recessed, float = tinted.float, knob = tinted.knob)
}

fun buildPopTokens(popThemeId: String, followSystem: Boolean, systemDark: Boolean): SurfaceTokens {
    val theme = if (followSystem) {
        PopThemes.first { it.id == if (systemDark) "night" else "paper" }
    } else {
        PopThemes.firstOrNull { it.id == popThemeId } ?: PopThemes[0]
    }
    val dark = !isLight(theme.bg)
    return flatTokens(dark, theme.bg, theme.surface, theme.text,
        theme.textSecondary, theme.accent, theme.text)
        .copy(popOutlineDp = 2.5f, popShadowOffsetDp = 4f) // Divine defaults: bold/short
}

// ---------------------------------------------------------------- resolver

/**
 * Divine applyTheme(), as a pure function. [systemDark] = OS night mode.
 * Returns tokens; caller only re-skins — placement/mechanism untouched.
 */
fun resolveSurfaceTokens(settings: SurfacePaletteSettings, systemDark: Boolean): SurfaceTokens {
    val dark = when (settings.mode) {
        AppearanceMode.DARK -> true
        AppearanceMode.LIGHT -> false
        AppearanceMode.SYSTEM -> systemDark
    }
    return when (settings.surface) {
        SurfaceTheme.MATERIAL -> buildMaterialTokens(settings.materialAccentId, settings.materialDark)
        SurfaceTheme.POP -> buildPopTokens(settings.popThemeId, settings.popFollowSystem, systemDark)
        SurfaceTheme.DIVINE, SurfaceTheme.FLUID -> {
            val palette = colorPaletteById(settings.colorPaletteId)
            buildPaletteTokens(palette, dark)
                .copy(glassMaterial = settings.surface == SurfaceTheme.FLUID)
        }
    }
}
