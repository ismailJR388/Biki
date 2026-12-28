// SurfacePaletteSettingsUi.kt — Theme section rows, Divine order, Biki style.
// Stateless: caller owns preferences (rememberEnumPreference/rememberPreference)
// and passes current values + setters. Placement follows Biki's existing
// ThemeSection pattern; only the look of the app changes, never button order.

package com.mochyy.mochymusic.ui.theme.surfacepalette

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SurfacePaletteSection(
    settings: SurfacePaletteSettings,
    onSurface: (SurfaceTheme) -> Unit,
    onPalette: (ColorPalette) -> Unit,
    onMode: (AppearanceMode) -> Unit,
    onMaterialAccent: (ColorPalette) -> Unit,
    onMaterialDark: (Boolean) -> Unit,
    onPopTheme: (PopTheme) -> Unit,
    ink: Color = Color.White,
) {
    Column {
        SectionLabel("Surface theme", "Palette used across the interface", ink)
        SurfaceTheme.entries.forEach { surface ->
            ChoiceRow(surface.label, null, null, settings.surface == surface, ink) { onSurface(surface) }
            Spacer(Modifier.height(8.dp))
        }

        // Divine: Color palette + Appearance mode only for Divine/Fluid.
        if (settings.surface.usesColorPalette) {
            Spacer(Modifier.height(8.dp))
            SectionLabel("Color palette", "Soft tint applied across the whole interface", ink)
            PaletteGrid(ColorPalettes, settings.colorPaletteId, ink, onPalette)
            Spacer(Modifier.height(16.dp))
            SectionLabel("Appearance mode", "Follow the system, or force dark or light", ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppearanceMode.entries.forEach { mode ->
                    ChoiceChip(mode.name.lowercase().replaceFirstChar { it.uppercase() },
                        settings.mode == mode, ink) { onMode(mode) }
                }
            }
        }

        if (settings.surface == SurfaceTheme.MATERIAL) {
            Spacer(Modifier.height(8.dp))
            SectionLabel("Material appearance", "Light or dark Material surface", ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip("Light", !settings.materialDark, ink) { onMaterialDark(false) }
                ChoiceChip("Dark", settings.materialDark, ink) { onMaterialDark(true) }
            }
            Spacer(Modifier.height(16.dp))
            SectionLabel("Material accent", "Seed colour for the Material 3 tonal palette", ink)
            PaletteGrid(MaterialAccents, settings.materialAccentId, ink, onMaterialAccent)
        }

        if (settings.surface == SurfaceTheme.POP) {
            Spacer(Modifier.height(8.dp))
            SectionLabel("Pop theme", "Flat neo-brutalist colour scheme", ink)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(320.dp),
            ) {
                items(PopThemes) { theme ->
                    SwatchCell(theme.label, Color(theme.bg), settings.popThemeId == theme.id, ink) {
                        onPopTheme(theme)
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteGrid(palettes: List<ColorPalette>, selectedId: String, ink: Color,
                        onPick: (ColorPalette) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.height(420.dp),
    ) {
        items(palettes) { palette ->
            SwatchCell(palette.label, Color(palette.seed), palette.id == selectedId, ink) {
                onPick(palette)
            }
        }
    }
}

@Composable
private fun SectionLabel(title: String, hint: String, ink: Color) {
    Text(title, color = ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    Text(hint, color = ink.copy(alpha = 0.6f), fontSize = 13.sp)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun ChoiceRow(title: String, subtitle: String?, swatch: Color?,
                      selected: Boolean, ink: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clip(shape)
            .background(ink.copy(alpha = if (selected) 0.12f else 0.06f))
            .border(1.5.dp, if (selected) ink.copy(alpha = 0.7f) else Color.Transparent, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(16.dp),
    ) {
        if (swatch != null) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(swatch))
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            if (subtitle != null) Text(subtitle, color = ink.copy(alpha = 0.6f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, ink: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(percent = 50)
    Box(
        Modifier.clip(shape)
            .background(ink.copy(alpha = if (selected) 0.16f else 0.06f))
            .border(1.5.dp, if (selected) ink.copy(alpha = 0.7f) else Color.Transparent, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) { Text(label, color = ink, fontSize = 14.sp) }
}

@Composable
private fun SwatchCell(label: String, swatch: Color, selected: Boolean, ink: Color,
                       onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(role = Role.RadioButton, onClick = onClick).padding(4.dp),
    ) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(swatch)
                .border(2.dp, if (selected) ink else ink.copy(alpha = 0.15f), CircleShape),
        )
        Spacer(Modifier.height(6.dp))
        Text(label, color = ink.copy(alpha = if (selected) 1f else 0.65f), fontSize = 11.sp,
            maxLines = 1)
    }
}
