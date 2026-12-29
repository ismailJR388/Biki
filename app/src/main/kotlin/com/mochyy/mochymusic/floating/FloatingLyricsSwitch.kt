// FloatingLyricsSwitch.kt

package com.mochyy.mochymusic.floating

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.core.net.toUri
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.FloatingLyricsKey
import com.mochyy.mochymusic.utils.rememberAllowedSwitch

// the floating lyrics switch the player menu, customisation and app behaviour share; it only reads as on once android lets mochy show over other apps
@Composable
fun rememberFloatingLyricsSwitch(): Pair<Boolean, (Boolean) -> Unit> =
    rememberAllowedSwitch(FloatingLyricsKey, isAllowed = { false }, ask = ::askForOverlay)

// clean-release-test: no SYSTEM_ALERT_WINDOW, so floating lyrics stays off
private fun askForOverlay(context: Context): Boolean {
    Toast.makeText(context, R.string.floating_lyrics_permission, Toast.LENGTH_LONG).show()
    return false
}
