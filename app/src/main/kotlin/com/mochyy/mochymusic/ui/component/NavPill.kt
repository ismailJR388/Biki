// the lit tab's pill: one shape that stretches from tab to tab, lifts while a finger is on the bar and follows it across, drawn by mochy or by a look's glass

package com.mochyy.mochymusic.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.ui.theme.LookShapes
import com.mochyy.mochymusic.ui.theme.LookTheme
import com.mochyy.mochymusic.ui.utils.smoothFrames
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

// the pill sits this far in from the bar's top, bottom and both ends
private val NavHighlightInset = 8.dp

// room between a pill and where its neighbour's would be
private val NavHighlightGap = 4.dp

// half the gap is the row's padding and half is inside each slot, so the pill sits as far from the ends as from the top and bottom
internal val NavRowPadding = NavHighlightInset - NavHighlightGap / 2

// Divine's middle Dock-style selector (FluidGlassTabBar / glass-tab-bar-motion.ts): the selected
// pill settles with response 0.4s damping 0.85, follows a drag at response 0.2s damping 0.85,
// takes its tab's width at response 0.25s damping 1, and lifts into a glass lens (rise 0.25s/1,
// fade 0.4s/1, +16px) that lengthens and thins with its own speed. Compose stiffness = (2pi/response)^2.
// The front edge leads at the follow rate and the back edge trails at the settle rate, so the pill
// stretches toward the new tab and gathers as it lands, exactly as the selector's lens does.
private val NavHighlightLead = spring<Float>(dampingRatio = 0.85f, stiffness = 987f)
private val NavHighlightTrail = spring<Float>(dampingRatio = 0.85f, stiffness = 247f)
private val PillRise = spring<Float>(dampingRatio = 1f, stiffness = 631f)
private val PillSettle = spring<Float>(dampingRatio = 1f, stiffness = 247f)

// after a plain tap the tab's own click picks the page; if nothing changes by then, the pill goes back to the lit tab
private const val TapSettleMs = 450L

/** what a look's glass hears about the pill, in the bar's own pixels, read while drawing */
class ChromePill(val rect: Rect, val shown: Float, val lift: Float)

/** where the pill is, in tabs: its back and front edges, how shown it is, and how lifted by a finger */
@Stable
internal class NavPillState(initial: Int) {
    val start = Animatable(initial.coerceAtLeast(0).toFloat())
    val end = Animatable(initial.coerceAtLeast(0).toFloat())
    val shown = Animatable(if (initial >= 0) 1f else 0f)
    val lift = Animatable(0f)

    /** the pill in the tab row's own pixels, null while hidden */
    fun rect(rowSize: Size, tabCount: Int, density: Density): Rect? {
        if (tabCount == 0 || shown.value <= 0f) return null
        val slot = rowSize.width / tabCount
        val halfGap = with(density) { NavHighlightGap.toPx() } / 2f
        val inset = with(density) { NavHighlightInset.toPx() }
        // Divine lens flex: speeding up it lengthens (up to ~+10% wide) and thins, slowing it gathers back
        val speed = kotlin.math.abs((start.velocity + end.velocity) / 2f)
        val stretch = (speed * 0.035f).coerceIn(0f, 0.10f)
        val centreX = (start.value + end.value + 1f) / 2f * slot
        val halfW = ((end.value - start.value + 1f) * slot - halfGap * 2f) / 2f * (1f + stretch)
        val thin = (rowSize.height - inset * 2f) * stretch * 0.5f
        return Rect(centreX - halfW, inset + thin, centreX + halfW, rowSize.height - inset - thin)
    }

    /** the pill as a bar's glass sees it, for a row sitting [rowPadding] in from both of the bar's ends */
    fun forGlass(barSize: Size, rowPadding: Float, tabCount: Int, density: Density): ChromePill? {
        val rect = rect(Size(barSize.width - rowPadding * 2f, barSize.height), tabCount, density) ?: return null
        return ChromePill(rect.translate(rowPadding, 0f), shown.value, lift.value)
    }

    /** how much the lifted lens sits over tab [index], 0 to 1, for a tab that lights up under it; read while drawing */
    fun hoverOver(index: Int): Float {
        val middle = (start.value + end.value) / 2f
        return (1f - kotlin.math.abs(middle - index)).coerceIn(0f, 1f) * lift.value
    }

    // the new tab's page is built on the frame the pill is moving, so its springs run on capped frames and glide through that instead of jumping
    suspend fun moveTo(target: Float) = smoothFrames {
        val movingRight = target > (start.value + end.value) / 2f
        launch { start.animateTo(target, if (movingRight) NavHighlightTrail else NavHighlightLead) }
        end.animateTo(target, if (movingRight) NavHighlightLead else NavHighlightTrail)
    }
}

/** the pill for a bar, following [selectedIndex]: it fades out when no tab is lit and back in where it belongs */
@Composable
internal fun rememberNavPill(selectedIndex: Int): NavPillState {
    val pill = remember { NavPillState(selectedIndex) }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex < 0) {
            smoothFrames { pill.shown.animateTo(0f, tween(200)) }
            return@LaunchedEffect
        }
        val target = selectedIndex.toFloat()
        // back from no lit tab, it fades in where it belongs rather than sliding over from the old one
        if (pill.shown.value == 0f) {
            pill.start.snapTo(target)
            pill.end.snapTo(target)
        }
        launch { smoothFrames { pill.shown.animateTo(1f, tween(200)) } }
        pill.moveTo(target)
    }
    return pill
}

/** mochy's own pill behind the lit tab, left out while [drawn] says the look's glass draws it; only read while drawing, so it never recomposes the bar */
internal fun Modifier.navHighlight(pill: NavPillState, tabCount: Int, drawn: () -> Boolean = { true }): Modifier = drawBehind {
    if (!drawn()) return@drawBehind
    val rect = pill.rect(size, tabCount, this) ?: return@drawBehind
    val lift = pill.lift.value
    // lifted, it swells a little past its slot and brightens, as if it rose off the bar
    val grow = lift * 5.dp.toPx() // Divine lens lift: +16px wider/taller in total
    val corner = if (LookShapes.square) 0f else rect.height / 2f + grow
    val line = LookTheme.line
    val width = LookTheme.outline.toPx()
    if (line != null && width > 0f) {
        // a theme that draws things as lines gets the lit tab as a box round it, kept inside so the bar's clip can't shave it
        drawRoundRect(
            color = line,
            topLeft = Offset(rect.left - grow + width / 2f, rect.top - grow + width / 2f),
            size = Size(rect.width + grow * 2f - width, rect.height + grow * 2f - width),
            cornerRadius = CornerRadius(corner),
            style = Stroke(width),
            alpha = pill.shown.value,
        )
        return@drawBehind
    }
    drawRoundRect(
        color = ChromeHighlightColor.copy(alpha = ChromeHighlightColor.alpha * (1f + 0.7f * lift)),
        topLeft = Offset(rect.left - grow, rect.top - grow),
        size = Size(rect.width + grow * 2f, rect.height + grow * 2f),
        cornerRadius = CornerRadius(corner),
        alpha = pill.shown.value,
    )
}

// a finger on the bar lifts the pill under it; a sideways drag takes over from the tabs and picks the tab it ends on, a plain tap stays the tab's own
private fun Modifier.navPillGesture(
    pill: NavPillState,
    tabCount: Int,
    selectedIndex: () -> Int,
    haptics: MochyHaptics,
    onPick: (Int) -> Unit,
): Modifier =
    pointerInput(pill, tabCount, haptics) {
        if (tabCount == 0) return@pointerInput
        coroutineScope {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val slot = size.width.toFloat() / tabCount
                fun tabAt(x: Float) = (x / slot - 0.5f).coerceIn(0f, tabCount - 1f)
                launch { smoothFrames { pill.lift.animateTo(1f, PillRise) } }
                launch { pill.moveTo(tabAt(down.position.x)) }
                var dragging = false
                var travel = 0f
                var x = down.position.x
                var hoveredTab = tabAt(x).roundToInt()
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    travel += change.positionChange().x
                    x = change.position.x
                    if (!dragging && abs(travel) > viewConfiguration.touchSlop) {
                        dragging = true
                        haptics.play(HapticCue.TICK)
                    }
                    if (dragging) {
                        // taking the moves here cancels the tab's own press, so a drag never also taps the tab it started on
                        change.consume()
                        val pos = tabAt(x)
                        val over = pos.roundToInt()
                        if (over != hoveredTab) {
                            hoveredTab = over
                            haptics.play(HapticCue.TICK)
                        }
                        launch { pill.moveTo(pos) }
                    }
                }
                launch { smoothFrames { pill.lift.animateTo(0f, PillSettle) } }
                val target = tabAt(x).roundToInt()
                launch { pill.moveTo(target.toFloat()) }
                if (dragging) {
                    haptics.play(HapticCue.TAP)
                    onPick(target)
                } else {
                    launch {
                        delay(TapSettleMs)
                        val lit = selectedIndex()
                        if (lit >= 0 && lit != target) pill.moveTo(lit.toFloat())
                    }
                }
            }
        }
    }

/** lifts the pill under a finger and lets it be dragged across the tabs, picking the one it's let go on with [onPick] */
@Composable
internal fun Modifier.navPillDrag(pill: NavPillState, tabCount: Int, selectedIndex: Int, onPick: (Int) -> Unit): Modifier {
    val lit by rememberUpdatedState(selectedIndex)
    val pick by rememberUpdatedState(onPick)
    val haptics = LocalMochyHaptics.current
    return navPillGesture(pill, tabCount, { lit }, haptics) { pick(it) }
}
