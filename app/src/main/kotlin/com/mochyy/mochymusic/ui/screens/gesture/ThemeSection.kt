// settings > customisation > theme: Biki's own look, or Fluid motion

package com.mochyy.mochymusic.ui.screens.gesture

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.AppThemeStyle
import com.mochyy.mochymusic.constants.AppThemeStyleKey
import com.mochyy.mochymusic.ui.theme.FluidMotion
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import com.mochyy.mochymusic.utils.rememberEnumPreference

@Composable
internal fun ThemeSection() {
    var style by rememberEnumPreference(AppThemeStyleKey, defaultValue = AppThemeStyle.CLASSIC)
    Column {
        Text(
            text = stringResource(R.string.theme),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                letterSpacing = (-0.05).em,
            ),
            color = Color.White,
        )
        Spacer(Modifier.height(14.dp))
        ThemeChoice(
            title = stringResource(R.string.theme_classic),
            subtitle = stringResource(R.string.theme_classic_desc),
            swatch = Brush.linearGradient(listOf(Color(0xFF232326), Color(0xFF0A0A0A))),
            selected = style == AppThemeStyle.CLASSIC,
            onClick = { style = AppThemeStyle.CLASSIC },
        )
        Spacer(Modifier.height(10.dp))
        ThemeChoice(
            title = stringResource(R.string.theme_fluid_motion),
            subtitle = stringResource(R.string.theme_fluid_motion_desc),
            swatch = Brush.linearGradient(listOf(FluidMotion.Violet, FluidMotion.Blue, FluidMotion.Pink)),
            selected = style == AppThemeStyle.FLUID_MOTION,
            onClick = { style = AppThemeStyle.FLUID_MOTION },
        )
    }
}

@Composable
private fun ThemeChoice(
    title: String,
    subtitle: String,
    swatch: Brush,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = if (selected) 0.12f else 0.06f))
            .border(1.5.dp, if (selected) Color.White.copy(alpha = 0.7f) else Color.Transparent, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(16.dp),
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(swatch))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
                color = Color.White,
            )
            Text(
                text = subtitle,
                style = TextStyle(fontFamily = InterFontFamily, fontSize = 13.sp),
                color = Color.White.copy(alpha = 0.6f),
            )
        }
    }
}
