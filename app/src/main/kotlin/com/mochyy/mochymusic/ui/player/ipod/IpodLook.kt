package com.mochyy.mochymusic.ui.player.ipod

import com.mochyy.mochymusic.ui.theme.BikiInk
import com.mochyy.mochymusic.ui.theme.BikiPaper
import com.mochyy.mochymusic.ui.theme.bikiNeutral

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.mochyy.mochymusic.constants.IpodShadowKey
import com.mochyy.mochymusic.constants.IpodTallScreenKey
import com.mochyy.mochymusic.constants.IpodTheme
import com.mochyy.mochymusic.constants.IpodThemeKey
import com.mochyy.mochymusic.constants.IpodWheelColor
import com.mochyy.mochymusic.constants.IpodWheelColorKey
import com.mochyy.mochymusic.utils.rememberEnumPreference
import com.mochyy.mochymusic.utils.rememberPreference

// every colour the ipod is drawn with, plus the two layout switches, worked out once from the settings
@Immutable
class IpodLook(
    val body: IpodBodyColors,
    val wheel: IpodWheelColors,
    val screen: IpodScreenColors,
    val shadow: Boolean,
    val tall: Boolean,
)

@Immutable
class IpodBodyColors(
    val top: Color,
    val bottom: Color,
    val chevron: Color,
    val bezel: Color,
    // light enough that the status bar icons need to turn dark over it
    val light: Boolean,
) {
    val brush: Brush = Brush.verticalGradient(listOf(top, bottom))
}

@Immutable
class IpodWheelColors(
    val face: Color,
    val edge: Color,
    val ink: Color,
    val center: Color,
    val centerPressed: Color,
    val pressGlow: Color,
)

@Immutable
class IpodScreenColors(
    val background: Color,
    val ink: Color,
    val softInk: Color,
    val quietInk: Color,
    val header: Brush,
    val headerLine: Color,
    val track: Brush,
    val trackLine: Color,
    val scrollTrack: Brush,
    val artBlank: Color,
)

val LocalIpodLook = staticCompositionLocalOf { lookOf(IpodTheme.SILVER, IpodWheelColor.THEME, shadow = true, tall = false) }

@Composable
fun rememberIpodLook(): IpodLook {
    val theme by rememberEnumPreference(IpodThemeKey, IpodTheme.SILVER)
    val wheel by rememberEnumPreference(IpodWheelColorKey, IpodWheelColor.THEME)
    val (shadow) = rememberPreference(IpodShadowKey, defaultValue = true)
    val (tall) = rememberPreference(IpodTallScreenKey, defaultValue = false)
    return remember(theme, wheel, shadow, tall) { lookOf(theme, wheel, shadow, tall) }
}

fun lookOf(theme: IpodTheme, wheel: IpodWheelColor, shadow: Boolean, tall: Boolean): IpodLook {
    val body = when (theme) {
        IpodTheme.SILVER -> SilverBody
        IpodTheme.BLACK, IpodTheme.U2 -> BlackBody
        IpodTheme.TRUE_DARK -> DarkBody
    }
    val wheelColors = when (wheel) {
        IpodWheelColor.WHITE -> WhiteWheel
        IpodWheelColor.BLACK -> BlackWheel
        IpodWheelColor.RED -> RedWheel
        IpodWheelColor.THEME -> when (theme) {
            IpodTheme.SILVER -> WhiteWheel
            IpodTheme.BLACK -> BlackWheel
            IpodTheme.U2 -> RedWheel
            IpodTheme.TRUE_DARK -> DarkWheel
        }
    }
    val screen = if (theme == IpodTheme.TRUE_DARK) DarkScreen else LightScreen
    return IpodLook(body, wheelColors, screen, shadow, tall)
}

// the colours below come from the mockup for silver and from ipod.js for the rest
private val SilverBody = IpodBodyColors(bikiNeutral(Color(0xFFE9E9E9), Color(0xFF161616)), bikiNeutral(Color(0xFFD9D9D9), Color(0xFF262626)), bikiNeutral(Color(0xFF555555), Color(0xFFAAAAAA)), bikiNeutral(Color(0xFF8A8A8A), Color(0xFF757575)), light = true)
private val BlackBody = IpodBodyColors(bikiNeutral(Color(0xFF7D7C7D), Color(0xFF828382)), bikiNeutral(Color(0xFF1E1E1E), Color(0xFFE1E1E1)), bikiNeutral(Color(0xFFE0E0E0), Color(0xFF1F1F1F)), bikiNeutral(Color(0xFF0E0E0E), Color(0xFFF1F1F1)), light = false)
private val DarkBody = IpodBodyColors(BikiPaper, BikiPaper, bikiNeutral(Color(0xFF5E5E5E), Color(0xFFA1A1A1)), bikiNeutral(Color(0xFF1C1C1C), Color(0xFFE3E3E3)), light = false)

private val WhiteWheel = IpodWheelColors(BikiInk, bikiNeutral(Color(0xFFB9B9B9), Color(0xFF464646)), bikiNeutral(Color(0xFFAFAFAF), Color(0xFF505050)), bikiNeutral(Color(0xFFE6E6E6), Color(0xFF191919)), bikiNeutral(Color(0xFFD4D4D4), Color(0xFF2B2B2B)), bikiNeutral(Color(0x14000000), Color(0x14FFFFFF)))
private val BlackWheel = IpodWheelColors(bikiNeutral(Color(0xFF2A2A2A), Color(0xFFD5D5D5)), bikiNeutral(Color(0xFF1A1A1A), Color(0xFFE5E5E5)), BikiInk, bikiNeutral(Color(0xFF7D7C7D), Color(0xFF828382)), bikiNeutral(Color(0xFF656465), Color(0xFF9A9B9A)), bikiNeutral(Color(0x1FFFFFFF), Color(0x1F000000)))
private val RedWheel = IpodWheelColors(Color(0xFFDE2029), bikiNeutral(Color(0xFF1A1A1A), Color(0xFFE5E5E5)), BikiInk, bikiNeutral(Color(0xFF5D5C5D), Color(0xFFA2A3A2)), bikiNeutral(Color(0xFF4A494A), Color(0xFFB5B6B5)), bikiNeutral(Color(0x24FFFFFF), Color(0x24000000)))
private val DarkWheel = IpodWheelColors(bikiNeutral(Color(0xFF121212), Color(0xFFEDEDED)), bikiNeutral(Color(0xFF242424), Color(0xFFDBDBDB)), bikiNeutral(Color(0xFF8A8A8A), Color(0xFF757575)), bikiNeutral(Color(0xFF050505), Color(0xFFFAFAFA)), bikiNeutral(Color(0xFF1C1C1C), Color(0xFFE3E3E3)), bikiNeutral(Color(0x14FFFFFF), Color(0x14000000)))

private val LightScreen = IpodScreenColors(
    background = BikiInk,
    ink = BikiPaper,
    softInk = bikiNeutral(Color(0xFF6F6F6F), Color(0xFF909090)),
    quietInk = bikiNeutral(Color(0xFF8A8A8A), Color(0xFF757575)),
    header = Brush.verticalGradient(listOf(bikiNeutral(Color(0xFFFDFDFD), Color(0xFF020202)), bikiNeutral(Color(0xFFE2E4E6), Color(0xFF1D1B19)), bikiNeutral(Color(0xFFA9AEB3), Color(0xFF56514C)))),
    headerLine = bikiNeutral(Color(0xFF8C8C8C), Color(0xFF737373)),
    track = Brush.verticalGradient(listOf(bikiNeutral(Color(0xFFFDFDFD), Color(0xFF020202)), bikiNeutral(Color(0xFFE6E6E6), Color(0xFF191919)), bikiNeutral(Color(0xFFD4D4D4), Color(0xFF2B2B2B)), bikiNeutral(Color(0xFFF2F2F2), Color(0xFF0D0D0D)))),
    trackLine = bikiNeutral(Color(0xFFC4C4C4), Color(0xFF3B3B3B)),
    scrollTrack = Brush.horizontalGradient(listOf(bikiNeutral(Color(0xFFDADADA), Color(0xFF252525)), bikiNeutral(Color(0xFFF6F6F6), Color(0xFF090909)), bikiNeutral(Color(0xFFDADADA), Color(0xFF252525)))),
    artBlank = bikiNeutral(Color(0xFFD9D9D9), Color(0xFF262626)),
)

private val DarkScreen = IpodScreenColors(
    background = bikiNeutral(Color(0xFF0B0B0B), Color(0xFFF4F4F4)),
    ink = bikiNeutral(Color(0xFFF2F2F2), Color(0xFF0D0D0D)),
    softInk = bikiNeutral(Color(0xFF9C9C9C), Color(0xFF636363)),
    quietInk = bikiNeutral(Color(0xFF6A6A6A), Color(0xFF959595)),
    header = Brush.verticalGradient(listOf(bikiNeutral(Color(0xFF3A3A3A), Color(0xFFC5C5C5)), bikiNeutral(Color(0xFF242424), Color(0xFFDBDBDB)), bikiNeutral(Color(0xFF151515), Color(0xFFEAEAEA)))),
    headerLine = bikiNeutral(Color(0xFF2E2E2E), Color(0xFFD1D1D1)),
    track = Brush.verticalGradient(listOf(bikiNeutral(Color(0xFF3A3A3A), Color(0xFFC5C5C5)), bikiNeutral(Color(0xFF262626), Color(0xFFD9D9D9)), bikiNeutral(Color(0xFF1C1C1C), Color(0xFFE3E3E3)), bikiNeutral(Color(0xFF2E2E2E), Color(0xFFD1D1D1)))),
    trackLine = bikiNeutral(Color(0xFF444444), Color(0xFFBBBBBB)),
    scrollTrack = Brush.horizontalGradient(listOf(bikiNeutral(Color(0xFF1E1E1E), Color(0xFFE1E1E1)), bikiNeutral(Color(0xFF2E2E2E), Color(0xFFD1D1D1)), bikiNeutral(Color(0xFF1E1E1E), Color(0xFFE1E1E1)))),
    artBlank = bikiNeutral(Color(0xFF222222), Color(0xFFDDDDDD)),
)
