// M3ExpressiveDock.kt
//
// The Material 3 Expressive bottom dock, isolated from the original dock.
// The selected item itself expands and carries the pill as its own
// background; there is deliberately no separate offset indicator.

package com.mochyy.mochymusic.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.rememberAsyncImagePainter
import com.mochyy.mochymusic.ui.screens.Screens
import kotlin.math.abs

private val M3DockWeightSpring = spring<Float>(
    dampingRatio = 0.7f,
    stiffness = Spring.StiffnessMediumLow,
)

private val M3DockLabelSpring = spring<IntSize>(
    dampingRatio = 0.7f,
    stiffness = Spring.StiffnessMediumLow,
)

private fun m3DockLabel(screen: Screens): String = when (screen) {
    Screens.Home -> "Home"
    Screens.Search -> "Search"
    Screens.Library -> "Library"
    Screens.Settings -> "Biki"
}

@Composable
internal fun M3ExpressiveDock(
    navigationItems: List<Screens>,
    selectedTabRoute: String,
    onItemClick: (Screens, Boolean) -> Unit,
    onSearchDoubleTap: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    // Keep Alvi's exact order even if the caller ever supplies the tabs in a
    // different order. The selected tab is read only from navigation state.
    val items = remember(navigationItems) {
        Screens.MainScreens.filter { main ->
            navigationItems.any { it.route == main.route }
        }
    }
    val selectedIndex = items.indexOfFirst { it.route == selectedTabRoute }

    val weights = items.map { screen ->
        key(screen.route) {
            animateFloatAsState(
                targetValue = if (screen.route == selectedTabRoute) 1.9f else 1f,
                animationSpec = M3DockWeightSpring,
                label = "m3_dock_weight_${screen.route}",
            )
        }
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .align(Alignment.TopCenter)
                .height(64.dp)
                .dropShadow(CircleShape, ChromeShadow)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .m3DockDrag(weights) { index ->
                        items.getOrNull(index)?.let { screen ->
                            onItemClick(screen, index == selectedIndex)
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, screen ->
                    M3DockItem(
                        screen = screen,
                        isSelected = screen.route == selectedTabRoute,
                        weight = weights[index].value,
                        onItemClick = onItemClick,
                        onDoubleTap = onSearchDoubleTap.takeIf { screen == Screens.Search },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.M3DockItem(
    screen: Screens,
    isSelected: Boolean,
    weight: Float,
    onItemClick: (Screens, Boolean) -> Unit,
    onDoubleTap: (() -> Unit)?,
) {
    val viewConfiguration = LocalViewConfiguration.current
    val haptics = LocalMochyHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val lastTap = remember { longArrayOf(0L) }

    // Keep both painters loaded, as the original dock does, so a tab change
    // never waits on the filled icon.
    val outlineIcon = rememberAsyncImagePainter(model = screen.iconIdInactive)
    val filledIcon = rememberAsyncImagePainter(model = screen.iconIdActive)
    val label = m3DockLabel(screen)
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .pressBounce(interactionSource, pressedScale = 0.92f)
            .clip(CircleShape)
            .then(
                if (isSelected) {
                    Modifier.background(MaterialTheme.colorScheme.primary)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = RemoteFocus,
                onClick = {
                    tabTapped(
                        lastTap,
                        viewConfiguration.doubleTapTimeoutMillis,
                        onDoubleTap,
                        haptics,
                    ) {
                        onItemClick(screen, isSelected)
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                val icon: @Composable () -> Unit = {
                    Icon(
                        painter = if (isSelected) filledIcon else outlineIcon,
                        contentDescription = label,
                        tint = contentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
                if (screen == Screens.Library) {
                    LibraryDownloadIcon(icon)
                } else {
                    icon()
                }
            }

            AnimatedVisibility(
                visible = isSelected,
                enter = fadeIn(animationSpec = M3DockWeightSpring) +
                    expandHorizontally(
                        animationSpec = M3DockLabelSpring,
                        expandFrom = Alignment.Start,
                    ),
                exit = fadeOut(animationSpec = M3DockWeightSpring) +
                    shrinkHorizontally(
                        animationSpec = M3DockLabelSpring,
                        shrinkTowards = Alignment.Start,
                    ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = label,
                        color = contentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible,
                    )
                }
            }
        }
    }
}

/**
 * Preserves the original dock's drag behaviour without an offset indicator:
 * a plain tap remains the item's own click; a sideways drag is consumed once
 * it passes touch slop and picks the item under the finger on release. Item
 * boundaries come from the current animated weights, so the wider selected
 * item maps to the finger exactly as drawn.
 */
@Composable
private fun Modifier.m3DockDrag(
    weights: List<State<Float>>,
    onPick: (Int) -> Unit,
): Modifier {
    val latestWeights by rememberUpdatedState(weights)
    val latestPick by rememberUpdatedState(onPick)
    val haptics = LocalMochyHaptics.current

    return pointerInput(weights.size, haptics) {
        if (weights.isEmpty()) return@pointerInput

        fun indexAt(x: Float): Int {
            val currentWeights = latestWeights.map { it.value.coerceAtLeast(0.01f) }
            if (currentWeights.isEmpty() || size.width <= 0) return 0
            val total = currentWeights.sum()
            var boundary = 0f
            currentWeights.forEachIndexed { index, weight ->
                boundary += size.width * weight / total
                if (x < boundary) return index
            }
            return currentWeights.lastIndex
        }

        awaitEachGesture {
            val down = awaitFirstDown(
                requireUnconsumed = false,
                pass = PointerEventPass.Initial,
            )
            var dragging = false
            var travel = 0f
            var x = down.position.x
            var hovered = indexAt(x)

            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                x = change.position.x

                if (!change.pressed) {
                    if (dragging) {
                        change.consume()
                        haptics.play(HapticCue.TAP)
                        latestPick(indexAt(x))
                    }
                    break
                }

                travel += change.positionChange().x
                if (!dragging && abs(travel) > viewConfiguration.touchSlop) {
                    dragging = true
                    haptics.play(HapticCue.TICK)
                }
                if (dragging) {
                    // Consuming the move cancels the starting item's press, so
                    // a drag cannot also tap the tab it began on.
                    change.consume()
                    val over = indexAt(x)
                    if (over != hovered) {
                        hovered = over
                        haptics.play(HapticCue.TICK)
                    }
                }
            }
        }
    }
}
