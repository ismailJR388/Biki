// settings > theme: readymade whole-app themes. For now only Default;
// switching persists the choice and re-skins the whole app, data untouched.

package com.mochyy.mochymusic.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.AppThemeKey
import com.mochyy.mochymusic.constants.AppearanceModeKey
import com.mochyy.mochymusic.constants.ColorPaletteKey
import com.mochyy.mochymusic.constants.MaterialAccentKey
import com.mochyy.mochymusic.constants.MaterialDarkKey
import com.mochyy.mochymusic.constants.PopThemeKey
import com.mochyy.mochymusic.constants.SurfaceThemeKey
import com.mochyy.mochymusic.ui.theme.BikiInk
import com.mochyy.mochymusic.ui.theme.surfacepalette.AppearanceMode
import com.mochyy.mochymusic.ui.theme.surfacepalette.SurfacePaletteSection
import com.mochyy.mochymusic.ui.theme.surfacepalette.SurfacePaletteSettings
import com.mochyy.mochymusic.ui.theme.surfacepalette.SurfaceTheme
import com.mochyy.mochymusic.ui.component.SubSettingsScaffold
import com.mochyy.mochymusic.ui.theme.BikiThemeTokens
import com.mochyy.mochymusic.ui.theme.BikiThemes
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.utils.rememberPreference

const val ThemeSettingsRoute = "theme_settings"

@Composable
fun ThemeSettingsScreen(navController: NavController) {
    val (themeId, setThemeId) = rememberPreference(AppThemeKey, defaultValue = "default")
    val (surfaceId, setSurfaceId) = rememberPreference(SurfaceThemeKey, defaultValue = "dot")
    val (paletteId, setPaletteId) = rememberPreference(ColorPaletteKey, defaultValue = "divine")
    val (modeId, setModeId) = rememberPreference(AppearanceModeKey, defaultValue = "dark")
    val (materialAccentId, setMaterialAccentId) = rememberPreference(MaterialAccentKey, defaultValue = "green")
    val (materialDark, setMaterialDark) = rememberPreference(MaterialDarkKey, defaultValue = true)
    val (popThemeId, setPopThemeId) = rememberPreference(PopThemeKey, defaultValue = "paper")

    SubSettingsScaffold(
        title = stringResource(R.string.settings_theme),
        onBack = { navController.navigateUp() },
    ) {
        Text(
            text = stringResource(R.string.settings_theme_desc),
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = InterFontFamily,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BikiThemes.forEach { theme ->
                ThemeCard(
                    theme = theme,
                    selected = theme.id == themeId,
                    onClick = { setThemeId(theme.id) },
                )
            }
        }
        Spacer(Modifier.height(28.dp))
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            SurfacePaletteSection(
                settings = SurfacePaletteSettings(
                    surface = SurfaceTheme.byId(surfaceId),
                    colorPaletteId = paletteId,
                    mode = AppearanceMode.byId(modeId),
                    materialAccentId = materialAccentId,
                    materialDark = materialDark,
                    popThemeId = popThemeId,
                ),
                onSurface = { setSurfaceId(it.id); setThemeId("surface") },
                onPalette = { setPaletteId(it.id); setThemeId("surface") },
                onMode = { setModeId(it.id); setThemeId("surface") },
                onMaterialAccent = { setMaterialAccentId(it.id); setThemeId("surface") },
                onMaterialDark = { setMaterialDark(it); setThemeId("surface") },
                onPopTheme = { setPopThemeId(it.id); setThemeId("surface") },
                ink = BikiInk,
            )
        }
        Spacer(Modifier.height(140.dp))
    }
}

@Composable
private fun ThemeCard(theme: BikiThemeTokens, selected: Boolean, onClick: () -> Unit) {
    val name = stringResource(theme.nameRes)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(theme.card)
            .then(
                if (selected) Modifier.border(1.5.dp, theme.accent, RoundedCornerShape(24.dp))
                else Modifier.border(1.dp, theme.line, RoundedCornerShape(24.dp))
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = name
                this.selected = selected
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // mini preview of the whole-app look: page, card, text bars, accent dot
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 84.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(theme.background)
                .border(1.dp, theme.line, RoundedCornerShape(14.dp))
                .padding(8.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.card)
                )
                Box(
                    Modifier
                        .width(34.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(theme.ink)
                )
                Box(
                    Modifier
                        .width(24.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(theme.muted)
                )
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(theme.accent)
                )
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                color = theme.ink,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(theme.descriptionRes),
                color = theme.muted,
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
            )
            if (selected) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.theme_applied),
                    color = theme.accent,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                )
            }
        }
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
