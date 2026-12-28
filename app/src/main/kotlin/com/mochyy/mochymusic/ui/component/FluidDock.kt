// the Fluid motion dock: home, search and library in one glass capsule with Biki in its own circle, in the same order as before.
// scrolling down folds it into two circles with a small player between them, holding and sliding lifts a lens over the tabs

package com.mochyy.mochymusic.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.mochyy.mochymusic.LocalGlassState
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.models.MediaMetadata
import com.mochyy.mochymusic.ui.screens.Screens
import com.mochyy.mochymusic.ui.theme.FluidMotion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.roundToInt

private val DockSide = 24.dp
private val DockGap = 10.dp
private val DockFolded = 56.dp

// how far the lifted lens grows past the resting pill, sideways and up and down, so it stands a little proud of the dock
private val LensGrowX = 8.dp
private val LensGrowY = 13.dp
private const val LensIconGrow = 0.26f

private val FoldSpring = spring<Float>(dampingRatio = 0.82f, stiffness = 280f)

private val NoMedia = MutableStateFlow<MediaMetadata?>(null)
private val NotPlaying = MutableStateFlow(false)

@Composable
internal fun FluidDock(
    navigationItems: List<Screens>,
    selectedTabRoute: String,
    onItemClick: (Screens, Boolean) -> Unit,
    onSearchDoubleTap: (() -> Unit)?,
    pureBlack: Boolean,
    obscured: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val tabs = remember(navigationItems) { navigationItems.filter { it != Screens.Settings } }
    val selectedIndex = tabs.indexOfFirst { it.route == selectedTabRoute }
    val orbSelected = selectedTabRoute == Screens.Settings.route
    val pill = rememberNavPill(selectedIndex)
    val glassState = LocalGlassState.current ?: remember { GlassState() }
    val accentWash = rememberChromeAccentWash()

    // the same fold the real mini player follows, so it steps aside on the frame the small one takes its place
    val scrollCollapse = LocalChromeScrollCollapse.current
    val collapsed = scrollCollapse?.collapsed == true
    val fold = scrollCollapse?.fold
    LaunchedEffect(fold, collapsed) { fold?.animateTo(if (collapsed) 1f else 0f, FoldSpring) }
    val progress: () -> Float = remember(fold) { { (fold?.value ?: 0f).coerceIn(0f, 1f) } }
    val showFolded by remember(progress) { derivedStateOf { progress() > 0.001f } }
    val showTabs by remember(progress) { derivedStateOf { progress() < 0.6f } }

    val glass: @Composable (ChromeSurface) -> Unit = { surface ->
        FrostedChromeGlass(
            state = glassState,
            pureBlack = pureBlack,
            accentWash = accentWash,
            modifier = Modifier.fillMaxSize(),
            surface = surface,
            obscured = obscured,
        )
    }

    Box(modifier = modifier) {
        Layout(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = DockSide, vertical = 8.dp)
                .align(Alignment.TopCenter)
                .height(NavBarHeight)
                .graphicsLayer {
                    val squeeze = (scrollCollapse?.squeeze ?: 0f) * (1f - progress())
                    scaleX = 1f - ChromeSqueezeAmount * squeeze
                    scaleY = 1f - ChromeSqueezeAmount * squeeze
                },
            content = {
                // the capsule of tabs
                Box(Modifier.press3D(maxTilt = 3f, pressedScale = 1.03f)) {
                    Box(Modifier.fillMaxSize().dockShell()) { glass(ChromeSurface.NavBar) }
                    if (showTabs) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = (1f - progress() * 2.2f).coerceIn(0f, 1f) }
                                .padding(horizontal = NavRowPadding)
                                .fluidLens(pill, tabs.size)
                                .navPillDrag(pill, tabs.size, selectedIndex) { index ->
                                    tabs.getOrNull(index)?.let { onItemClick(it, index == selectedIndex) }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            tabs.forEachIndexed { index, screen ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        // the tab under the lifted lens is magnified as the lens passes
                                        .graphicsLayer {
                                            val grow = 1f + LensIconGrow * pill.hoverOver(index)
                                            scaleX = grow
                                            scaleY = grow
                                        },
                                ) {
                                    NavTab(
                                        screen = screen,
                                        isSelected = screen.route == selectedTabRoute,
                                        onItemClick = onItemClick,
                                        onDoubleTap = onSearchDoubleTap.takeIf { screen == Screens.Search },
                                    )
                                }
                            }
                        }
                    }
                    if (showFolded) {
                        // folded, the capsule is a circle showing the tab you're on, a tap opens the dock again
                        val current = tabs.getOrNull(selectedIndex) ?: Screens.Home
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = (progress() * 2f - 1f).coerceIn(0f, 1f) }
                                .clip(CircleShape)
                                .clickable { scrollCollapse?.expand() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = rememberAsyncImagePainter(model = current.iconIdActive),
                                contentDescription = stringResource(current.titleId),
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
                // Biki in its own circle
                Box(Modifier.press3D(maxTilt = 4f, pressedScale = 1.05f)) {
                    Box(Modifier.fillMaxSize().dockShell()) { glass(ChromeSurface.NavBar) }
                    val lit = animateFloatAsState(if (orbSelected) 1f else 0f, label = "fluidOrbLit")
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                val radius = size.minDimension / 2f - 7.dp.toPx()
                                drawCircle(FluidMotion.Violet.copy(alpha = 0.34f * lit.value), radius + 4.dp.toPx())
                                drawCircle(Color.White.copy(alpha = 0.16f * lit.value), radius)
                            },
                    ) {
                        NavTab(
                            screen = Screens.Settings,
                            isSelected = orbSelected,
                            onItemClick = onItemClick,
                            onDoubleTap = null,
                        )
                    }
                }
                // the small player that sits between the circles
                Box {
                    if (showFolded) {
                        Box(Modifier.fillMaxSize().graphicsLayer { alpha = (progress() * 12f).coerceIn(0f, 1f) }) {
                            FluidMiniPlayer(glass = { glass(ChromeSurface.MiniPlayer) }, onExpandDock = { scrollCollapse?.expand() })
                        }
                    }
                }
            },
        ) { measurables, constraints ->
            val p = progress()
            val width = constraints.maxWidth
            val full = NavBarHeight.roundToPx()
            val small = DockFolded.toPx()
            val gap = DockGap.toPx()
            val height = lerpDock(full.toFloat(), small, p)
            val side = height.roundToInt().coerceAtLeast(1)
            val capsuleWidth = lerpDock(width - full - gap, small, p).roundToInt().coerceAtLeast(1)
            val capsule = measurables[0].measure(Constraints.fixed(capsuleWidth, side))
            val orb = measurables[1].measure(Constraints.fixed(side, side))
            // the small player starts exactly where the mini player sits above the dock and settles down between the circles
            val miniLeft = lerpDock(0f, small + gap, p)
            val miniRight = lerpDock(width.toFloat(), width - small - gap, p)
            val miniHeight = lerpDock(NavBarHeight.toPx(), small, p)
            val miniTop = lerpDock(-(NavBarHeight + 8.dp).toPx(), (full - small) / 2f, p)
            val mini = measurables[2].measure(
                Constraints.fixed((miniRight - miniLeft).roundToInt().coerceAtLeast(0), miniHeight.roundToInt().coerceAtLeast(1)),
            )
            layout(width, full) {
                val top = (full - side) / 2
                mini.place(miniLeft.roundToInt(), miniTop.roundToInt())
                capsule.place(0, top)
                orb.place(width - side, top)
            }
        }
    }
}

private fun lerpDock(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction

// a floating stadium: its drop shadow, its clip and the lit edge round it
private fun Modifier.dockShell(): Modifier = this
    .dropShadow(FluidMotion.Capsule, FluidMotion.ChromeDrop)
    .clip(FluidMotion.Capsule)
    .drawWithContent {
        drawContent()
        drawChromeOutline(Offset.Zero, size, cornerRadius = size.height / 2f)
    }

// the lit tab's pill as a glass lens: a violet glow behind it, and a tinted rim while a finger holds it up
private fun Modifier.fluidLens(pill: NavPillState, tabCount: Int): Modifier = drawBehind {
    val rect = pill.rect(size, tabCount, this) ?: return@drawBehind
    val lift = pill.lift.value
    val shown = pill.shown.value
    val growX = lift * LensGrowX.toPx()
    val growY = lift * LensGrowY.toPx()
    val topLeft = Offset(rect.left - growX, rect.top - growY)
    val lens = Size(rect.width + growX * 2f, rect.height + growY * 2f)
    val corner = CornerRadius(lens.height / 2f)
    val glowRadius = lens.width * 0.72f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(FluidMotion.Violet.copy(alpha = 0.42f * shown), Color.Transparent),
            center = rect.center,
            radius = glowRadius,
        ),
        radius = glowRadius,
        center = rect.center,
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.10f)),
            startY = topLeft.y,
            endY = topLeft.y + lens.height,
        ),
        topLeft = topLeft,
        size = lens,
        cornerRadius = corner,
        alpha = shown,
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            if (lift > 0.05f) {
                listOf(FluidMotion.Violet, FluidMotion.Blue.copy(alpha = 0.6f), FluidMotion.Pink)
            } else {
                listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.16f))
            },
            start = topLeft,
            end = Offset(topLeft.x + lens.width, topLeft.y + lens.height),
        ),
        topLeft = topLeft,
        size = lens,
        cornerRadius = corner,
        style = Stroke(1.dp.toPx()),
        alpha = shown,
    )
}

// the player while the dock is folded: cover, title, play or pause and next; a tap opens the full player, a swipe skips
@Composable
private fun FluidMiniPlayer(glass: @Composable () -> Unit, onExpandDock: () -> Unit) {
    val connection = LocalPlayerConnection.current
    val sheetState = LocalPlayerBottomSheetState.current
    val media by (connection?.mediaMetadata ?: NoMedia).collectAsState()
    val playing by (connection?.isPlaying ?: NotPlaying).collectAsState()
    val current = media ?: return
    if (sheetState?.isDismissed == true) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .dockShell()
            .pointerInput(connection) {
                var travel = 0f
                detectHorizontalDragGestures(
                    onDragStart = { travel = 0f },
                    onHorizontalDrag = { _, amount -> travel += amount },
                    onDragEnd = {
                        if (travel < -56.dp.toPx()) connection?.seekToNext()
                        else if (travel > 56.dp.toPx()) connection?.seekToPrevious()
                        travel = 0f
                    },
                )
            }
            .clickable {
                onExpandDock()
                sheetState?.expandSoft()
            },
    ) {
        glass()
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 8.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AsyncImage(
                model = current.thumbnailUrl,
                contentDescription = current.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = current.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = current.artists.joinToString(", ") { it.name },
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .dropShadow(CircleShape, FluidMotion.Glow)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) {
                        connection?.togglePlayPause()
                    },
            ) {
                Icon(
                    painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                    contentDescription = stringResource(if (playing) R.string.pause else R.string.play),
                    tint = FluidMotion.Base,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
