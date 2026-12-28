// MixItTheme.kt

package com.mochyy.mochymusic.ui.mixit

import com.mochyy.mochymusic.ui.theme.BikiInk
import com.mochyy.mochymusic.ui.theme.bikiNeutral

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.CrossmixMode
import com.mochyy.mochymusic.mixit.MixItFallbackMode
import kotlin.math.roundToInt

// studio palette and lightweight formatting helpers for mix it, warm dj amber gold accents over deep obsidian surfaces matching mochy's dark glass look
internal object MixItColors {
    val SheetSurface = bikiNeutral(Color(0xFF101013), Color(0xFFEFEFEC))
    val DeckBackground = bikiNeutral(Color(0xFF15151A), Color(0xFFEAEAE5))
    val CardSurface = bikiNeutral(Color(0xFF1B1B21), Color(0xFFE4E4DE))
    val CardSurfaceElevated = bikiNeutral(Color(0xFF23232B), Color(0xFFDCDCD4))
    val Hairline = BikiInk.copy(alpha = 0.09f)

    // Signature DJ Gold from the Transition Editor concept
    val Gold = Color(0xFFF5D64B)
    val GoldBright = Color(0xFFFFE97D)
    val GoldSoft = Color(0xFFF5D64B).copy(alpha = 0.16f)
    val GoldBorder = Color(0xFFF5D64B).copy(alpha = 0.72f)
    val OnGold = bikiNeutral(Color(0xFF13120D), Color(0xFFECEDF2))

    // Distinct yet cohesive waveform colors for Track 1 (Outgoing) and Track 2 (Incoming)
    val Track1Wave = bikiNeutral(Color(0xFFE9E6DC), Color(0xFF161923)).copy(alpha = 0.72f)
    val Track1WaveActive = Color(0xFFFFF4BD)
    val Track2Wave = Color(0xFFD2DBE8).copy(alpha = 0.72f)
    val Track2WaveActive = Color(0xFFEAF3FF)

    // Cool cyan hint for beat-lock / incoming curve contrast
    val SyncAccent = Color(0xFF7BE3FF)

    val TextPrimary = BikiInk
    val TextSecondary = BikiInk.copy(alpha = 0.62f)
    val TextMuted = BikiInk.copy(alpha = 0.38f)
}

internal fun formatMixClock(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalSeconds = clamped / 1_000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}

@Composable
internal fun formatMixDuration(durationMs: Long, beatMs: Double?): String {
    val sec = durationMs / 1_000.0
    val secLabel = if (kotlin.math.abs(sec - sec.roundToInt()) < 0.12) "${sec.roundToInt()}s" else "%.1fs".format(sec)
    if (beatMs != null && beatMs in 250.0..1_200.0) {
        val beats = (durationMs / beatMs).roundToInt().coerceAtLeast(1)
        return stringResource(R.string.mixit_duration_beats_seconds, beats, secLabel)
    }
    return secLabel
}

internal fun fallbackDisplayLabel(
    context: Context,
    fallback: MixItFallbackMode,
    appMode: CrossmixMode,
    manualCrossfadeSeconds: Int,
): String = when (fallback) {
    MixItFallbackMode.CROSSMIX -> context.getString(R.string.transition_crossmix)
    MixItFallbackMode.AUTO_CROSSFADE -> context.getString(R.string.transition_auto)
    MixItFallbackMode.OFF -> context.getString(R.string.mixit_no_transition)
    MixItFallbackMode.APP_DEFAULT -> when (appMode) {
        CrossmixMode.CROSSMIX -> context.getString(R.string.transition_crossmix)
        CrossmixMode.AUTO_CROSSFADE -> context.getString(R.string.transition_auto)
        CrossmixMode.MANUAL_CROSSFADE -> context.getString(R.string.mixit_crossfade_seconds, manualCrossfadeSeconds)
        CrossmixMode.OFF -> context.getString(R.string.mixit_no_transition)
    }
}
