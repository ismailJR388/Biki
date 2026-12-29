// settings > theme: readymade whole-app themes. Default / Light / Fluid are
// plain cards; Material 3 Expressive and Pop are individual themes whose
// card expands downward (3x) to reveal a scrollable colour palette inside.

package com.mochyy.mochymusic.ui.screens.settings

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.AppThemeKey
import com.mochyy.mochymusic.constants.MaterialAccentKey
import com.mochyy.mochymusic.constants.PopThemeKey
import com.mochyy.mochymusic.ui.component.SubSettingsScaffold
import com.mochyy.mochymusic.ui.theme.BikiThemeTokens
import com.mochyy.mochymusic.ui.theme.BikiThemes
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.theme.M3ExpressiveSwatches
import com.mochyy.mochymusic.ui.theme.m3ExpressiveColorScheme
import com.mochyy.mochymusic.ui.theme.surfacepalette.PopThemes
import com.mochyy.mochymusic.utils.rememberPreference

const val ThemeSettingsRoute = "theme_settings"

@Composable
fun ThemeSettingsScreen(navController: NavController) {
    val (themeId, setThemeId) = rememberPreference(AppThemeKey, defaultValue = "default")
    val (materialAccentId, setMaterialAccentId) =
        rememberPreference(MaterialAccentKey, defaultValue = "violet")
    val (popThemeId, setPopThemeId) = rememberPreference(PopThemeKey, defaultValue = "lemon")
    // the active Material/Pop card stays auto-expanded; switching expands it
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(themeId) {
        if (themeId == "material" || themeId == "pop") expandedId = themeId
    }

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
                // Material card/preview/Applied/check/outline follow the
                // selected generated scheme; other theme cards are untouched.
                val displayTheme = if (theme.id == "material") {
                    val scheme = m3ExpressiveColorScheme(materialAccentId)
                    theme.copy(
                        colorScheme = scheme,
                        background = scheme.surface,
                        surface = scheme.surface,
                        card = scheme.surfaceContainerHigh,
                        ink = scheme.onSurface,
                        muted = scheme.onSurfaceVariant,
                        accent = scheme.primary,
                        line = scheme.outlineVariant,
                    )
                } else theme
                if (theme.id == "material" || theme.id == "pop") {
                    ExpandableThemeCard(
                        theme = displayTheme,
                        selected = theme.id == themeId,
                        expanded = expandedId == theme.id,
                        onSelect = { setThemeId(theme.id); expandedId = theme.id },
                        onToggle = {
                            if (expandedId == theme.id) expandedId = null
                            else { setThemeId(theme.id); expandedId = theme.id }
                        },
                    ) {
                        if (theme.id == "material") {
                            PaletteGrid(
                                theme = displayTheme,
                                entries = M3ExpressiveSwatches.map {
                                    PaletteEntry(it.first.lowercase(), it.first, it.second, it.second)
                                },
                                selectedId = materialAccentId,
                                onPick = { setMaterialAccentId(it); setThemeId("material") },
                            )
                        } else {
                            PaletteGrid(
                                theme = displayTheme,
                                entries = PopThemes.map {
                                    PaletteEntry(it.id, it.label, Color(it.bg), Color(it.accent))
                                },
                                selectedId = popThemeId,
                                onPick = { setPopThemeId(it); setThemeId("pop") },
                            )
                        }
                    }
                } else {
                    ThemeCard(
                        theme = theme,
                        selected = theme.id == themeId,
                        onClick = { setThemeId(theme.id) },
                    )
                }
            }
        }
        Spacer(Modifier.height(140.dp))
    }
}

private data class PaletteEntry(val id: String, val label: String, val main: Color, val accent: Color)

/** Scrollable palette inside the expanded box: more colours scroll up. */
@Composable
private fun PaletteGrid(
    theme: BikiThemeTokens,
    entries: List<PaletteEntry>,
    selectedId: String,
    onPick: (String) -> Unit,
) {
    Text(
        text = "Color palette",
        color = theme.ink,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
    )
    Spacer(Modifier.height(10.dp))
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxWidth().height(178.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(entries, key = { it.id }) { entry ->
            val picked = entry.id == selectedId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable(role = Role.RadioButton) { onPick(entry.id) }
                    .semantics { contentDescription = entry.label; selected = picked },
            ) {
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape)
                        .background(entry.main)
                        .border(
                            if (picked) 3.dp else 1.5.dp,
                            if (picked) theme.accent else theme.line,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(16.dp).clip(CircleShape).background(entry.accent)
                            .border(1.dp, theme.line, CircleShape)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = entry.label,
                    color = theme.muted,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ExpandableThemeCard(
    theme: BikiThemeTokens,
    selected: Boolean,
    expanded: Boolean,
    onSelect: () -> Unit,
    onToggle: () -> Unit,
    palette: @Composable () -> Unit,
) {
    val isPop = theme.id == "pop"
    // normal card 116dp, expanded exactly 3x downward
    val cardHeight by animateDpAsState(
        targetValue = if (expanded) 348.dp else 116.dp,
        animationSpec = tween(420),
        label = "themeCardExpand",
    )
    val arrowTurn by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(320),
        label = "themeCardArrow",
    )
    Box(modifier = Modifier.fillMaxWidth().padding(end = if (isPop) 5.dp else 0.dp, bottom = if (isPop) 5.dp else 0.dp)) {
        if (isPop) {
            // Claude Pop hard shadow
            Box(
                Modifier.matchParentSize().offset(x = 5.dp, y = 5.dp)
                    .clip(RoundedCornerShape(24.dp)).background(Color(0xFF111111))
            )
        }
        Box(
            modifier = Modifier.fillMaxWidth().height(cardHeight)
                .clip(RoundedCornerShape(24.dp))
                .background(theme.card)
                .border(
                    when {
                        isPop -> 2.5.dp
                        selected -> 1.5.dp
                        else -> 1.dp
                    },
                    if (isPop) Color(0xFF111111) else if (selected) theme.accent else theme.line,
                    RoundedCornerShape(24.dp),
                )
        ) {
            Column {
                ThemeCardHeader(theme, selected, onSelect)
                if (expanded) {
                    Column(
                        modifier = Modifier.fillMaxWidth().height(232.dp)
                            .padding(start = 16.dp, end = 16.dp, bottom = 30.dp)
                    ) { palette() }
                }
            }
            // small arrow at the bottom-right corner, rides the bottom edge
            Box(
                modifier = Modifier.align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 8.dp)
                    .size(30.dp).clip(CircleShape)
                    .background(if (isPop) theme.accent else theme.background)
                    .border(1.dp, theme.line, CircleShape)
                    .clickable(role = Role.Button, onClick = onToggle)
                    .semantics { contentDescription = "Expand ${theme.id} palette" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_downward),
                    contentDescription = null,
                    tint = theme.ink,
                    modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = arrowTurn },
                )
            }
        }
    }
}

@Composable
private fun ThemeCardHeader(theme: BikiThemeTokens, selected: Boolean, onClick: () -> Unit) {
    val name = stringResource(theme.nameRes)
    Row(
        modifier = Modifier.fillMaxWidth().height(116.dp)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name; this.selected = selected }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ThemePreview(theme)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name, color = theme.ink, fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold, fontSize = 18.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(theme.descriptionRes), color = theme.muted,
                fontFamily = InterFontFamily, fontSize = 13.sp,
            )
            if (selected) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.theme_applied), color = theme.accent,
                    fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                )
            }
        }
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = null, tint = theme.accent,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun ThemePreview(theme: BikiThemeTokens) {
    val isPop = theme.id == "pop"
    Box(
        modifier = Modifier.size(width = 64.dp, height = 84.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(theme.background)
            .border(if (isPop) 2.dp else 1.dp, theme.line, RoundedCornerShape(14.dp))
            .padding(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                Modifier.fillMaxWidth().height(26.dp)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 6.dp, bottomEnd = 14.dp, bottomStart = 6.dp))
                    .background(theme.card)
                    .then(if (isPop) Modifier.border(1.5.dp, theme.line, RoundedCornerShape(8.dp)) else Modifier)
            )
            Box(Modifier.width(34.dp).height(6.dp).clip(CircleShape).background(theme.ink))
            Box(Modifier.width(24.dp).height(6.dp).clip(CircleShape).background(theme.muted))
            Box(Modifier.size(12.dp).clip(CircleShape).background(theme.accent))
        }
    }
}

@Composable
private fun ThemeCard(theme: BikiThemeTokens, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(theme.card)
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) theme.accent else theme.line,
                RoundedCornerShape(24.dp),
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = theme.id
                this.selected = selected
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ThemePreview(theme)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(theme.nameRes), color = theme.ink,
                fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(theme.descriptionRes), color = theme.muted,
                fontFamily = InterFontFamily, fontSize = 13.sp,
            )
            if (selected) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.theme_applied), color = theme.accent,
                    fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                )
            }
        }
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = null, tint = theme.accent,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
