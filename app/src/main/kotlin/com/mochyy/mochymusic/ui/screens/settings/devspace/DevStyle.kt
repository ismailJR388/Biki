// colours, type and small helpers shared by the dev spaces page

package com.mochyy.mochymusic.ui.screens.settings.devspace

import com.mochyy.mochymusic.ui.theme.BikiInk
import com.mochyy.mochymusic.ui.theme.bikiNeutral

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.ui.theme.InterFontFamily

// the mock's measures: 34dp page sides, 24dp cards
internal val DevSideInset = 34.dp
internal val DevCardCorner = 24.dp
internal val DevCardPad = 20.dp

internal val DevCard  get() = bikiNeutral(Color(0xFF1C1C1E), Color(0xFFE3E3E1))
internal val DevRow  get() = bikiNeutral(Color(0xFF2C2C2E), Color(0xFFD3D3D1))
internal val DevMuted  get() = bikiNeutral(Color(0xFF8E8E93), Color(0xFF71716C))
internal val DevPill  get() = bikiNeutral(Color(0xFF3A3A3C), Color(0xFFC5C5C3))
internal val DevRule  get() = BikiInk.copy(alpha = 0.16f)
internal val DevLinkText  get() = bikiNeutral(Color(0xFFAEAEB2), Color(0xFF51514D))

internal fun devText(
    size: Float,
    weight: FontWeight = FontWeight.Bold,
    color: Color = BikiInk,
    tracking: Float = -0.4f,
) = TextStyle(fontFamily = InterFontFamily, fontWeight = weight, fontSize = size.sp, letterSpacing = tracking.sp, color = color)

/** a big figure's size in dp, so it follows the card's width rather than the font-size setting */
@Composable
internal fun devFigureSp(dp: Float): TextUnit = with(LocalDensity.current) { dp.dp.toSp() }

internal fun Context.openDevUrl(url: String) {
    val clean = url.trim()
    val parsed = runCatching { Uri.parse(clean) }.getOrNull() ?: return
    val scheme = parsed.scheme?.lowercase()
    // never let a module or bad link fire intent://, file://, or javascript:
    if (scheme != "https" && scheme != "http") return
    if (parsed.host.isNullOrBlank()) return
    runCatching {
        startActivity(Intent(Intent.ACTION_VIEW, parsed).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
