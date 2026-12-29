// the Fluid motion dock, TEST biki(27): Pearmochy's liquid-glass look and animation on Biki's own
// placement — home, search and library in one glass capsule with Biki in its own circle, same
// order and slots as biki(26). Scrolling down folds it into two circles with a small player
// between them, holding and sliding lifts the Pear lens over the tabs. Nothing outside this
// dock changes; biki(26) (b4a402f) is the rollback point.

package com.mochyy.mochymusic.ui.component

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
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
import com.mochyy.mochymusic.modules.skin.ActiveGlass
import com.mochyy.mochymusic.modules.skin.SkinColor
import com.mochyy.mochymusic.modules.skin.SkinGlassFallback
import com.mochyy.mochymusic.ui.screens.Screens
import com.mochyy.mochymusic.ui.theme.FluidMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Pearmochy bar defaults (manifest bar/glass, default settings): floating glass, labels always,
// search inside the pill, fold on scroll, tap pop, liquidness 1.
private val DockSide = 20.dp
private val DockHeight = 61.dp
private val DockGap = 10.dp
private val DockFolded = 48.dp
private val DockEnds = 14.dp
private val PearAccent = Color(0xFF2F8FFF)
private val PearIndicator = Color(0x26FFFFFF)
private const val PearSwell = 0.04f

// Pear collapse spring: stiffness 150, damping 0.8
private val FoldSpring = spring<Float>(dampingRatio = 0.8f, stiffness = 150f)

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
    val density = LocalDensity.current
    val context = LocalContext.current

    // Pearmochy's exact liquid_glass.agsl, bundled as an asset and run through the existing
    // module-glass engine (cached backdrop, blur 5 at liquidness 1, margin 20). Dock only:
    // it is never registered as a module skin, so no other surface sees it.
    val pearGlass = remember(context) {
        val source = runCatching {
            context.assets.open("shaders/pear_liquid_glass.agsl").bufferedReader().use { it.readText() }
        }.getOrNull()
        ActiveGlass(
            moduleId = "pear-fluid-dock",
            shader = null,
            blurDp = 5f,
            marginDp = 20f,
            uniforms = mapOf("liquidness" to 1f, "tintOpacity" to 0.18f, "splitting" to 1f),
            outline = false,
            shadow = true,
            drawsPill = true,
            isNative = true,
            fallback = SkinGlassFallback(
                tint = SkinColor.Fixed(Color(0x99121214)),
                rim = SkinColor.Fixed(Color(0x33FFFFFF)),
                sheen = 0.14f,
            ),
            shaderSource = source,
        )
    }

    // the same fold the real mini player follows, so it steps aside on the frame the small one takes its place
    val scrollCollapse = LocalChromeScrollCollapse.current
    val collapsed = scrollCollapse?.collapsed == true
    val fold = scrollCollapse?.fold
    LaunchedEffect(fold, collapsed) { fold?.animateTo(if (collapsed) 1f else 0f, FoldSpring) }
    val progress: () -> Float = remember(fold) { { (fold?.value ?: 0f).coerceIn(0f, 1f) } }
    val showFolded by remember(progress) { derivedStateOf { progress() > 0.001f } }
    val showTabs by remember(progress) { derivedStateOf { progress() < 0.6f } }

    // Pear glass for one dock surface; the shader's accent uniform reads Material primary,
    // so the dock subtree below pins primary to Pear's #2F8FFF and nothing else changes.
    val glass: @Composable (ChromeSurface, ((Size) -> ChromePill?)?) -> Unit = { surface, pillForGlass ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            pearGlass.shaderSource != null && glassState.hasBackdropContent
        ) {
            ModuleChromeGlass(
                state = glassState,
                glass = pearGlass,
                pureBlack = pureBlack,
                accentWash = null,
                surface = surface,
                modifier = Modifier.fillMaxSize(),
                pill = pillForGlass,
                obscured = obscured,
            )
        } else {
            StaticFallbackChromeGlass(
                fallback = pearGlass.fallback!!,
                pureBlack = pureBlack,
                accentWash = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(primary = PearAccent)) {
        Box(modifier = modifier) {
            Layout(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = DockSide, vertical = 8.dp)
                    .align(Alignment.TopCenter)
                    .height(DockHeight)
                    .graphicsLayer {
                        val squeeze = (scrollCollapse?.squeeze ?: 0f) * (1f - progress())
                        scaleX = 1f - ChromeSqueezeAmount * squeeze
                        scaleY = 1f - ChromeSqueezeAmount * squeeze
                    },
                content = {
                    // the capsule of tabs
                    Box(Modifier.press3D(maxTilt = 3f, pressedScale = 1f + PearSwell)) {
                        Box(Modifier.fillMaxSize().dockShell()) {
                            glass(ChromeSurface.NavBar) { bar ->
                                pill.forGlass(bar, with(density) { DockEnds.toPx() }, tabs.size, density)
                            }
                        }
                        if (showTabs) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = (1f - progress() * 2.2f).coerceIn(0f, 1f) }
                                    .padding(horizontal = DockEnds)
                                    .pearIndicator(pill, tabs.size)
                                    .navPillDrag(pill, tabs.size, selectedIndex) { index ->
                                        tabs.getOrNull(index)?.let { onItemClick(it, index == selectedIndex) }
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                tabs.forEachIndexed { index, screen ->
                                    PearTab(
                                        screen = screen,
                                        label = when (screen) {
                                            Screens.Home -> "Home"
                                            Screens.Search -> "Search"
                                            Screens.Library -> "Library"
                                            else -> "Biki"
                                        },
                                        index = index,
                                        isSelected = screen.route == selectedTabRoute,
                                        onItemClick = onItemClick,
                                        onDoubleTap = onSearchDoubleTap.takeIf { screen == Screens.Search },
                                    )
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
                                    tint = PearAccent,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                    // Biki in its own circle, same slot as biki(26)
                    Box(Modifier.press3D(maxTilt = 4f, pressedScale = 1f + PearSwell)) {
                        Box(Modifier.fillMaxSize().dockShell()) { glass(ChromeSurface.NavBar, null) }
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    if (orbSelected) {
                                        drawCircle(
                                            PearIndicator,
                                            radius = size.minDimension / 2f - 4.dp.toPx(),
                                        )
                                    }
                                },
                        ) {
                            PearTab(
                                screen = Screens.Settings,
                                label = "Biki",
                                index = tabs.size,
                                isSelected = orbSelected,
                                onItemClick = onItemClick,
                                onDoubleTap = null,
                            )
                        }
                    }
                    // the small player that sits between the circles while folded (Pear mergeMini,
                    // already how the Fluid dock folds; placement and function unchanged)
                    Box {
                        if (showFolded) {
                            Box(Modifier.fillMaxSize().graphicsLayer { alpha = (progress() * 12f).coerceIn(0f, 1f) }) {
                                FluidMiniPlayer(
                                    glass = { glass(ChromeSurface.MiniPlayer, null) },
                                    onExpandDock = { scrollCollapse?.expand() },
                                )
                            }
                        }
                    }
                },
            ) { measurables, constraints ->
                val p = progress()
                val width = constraints.maxWidth
                val full = DockHeight.roundToPx()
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
                val miniHeight = lerpDock(DockHeight.toPx(), small, p)
                val miniTop = lerpDock(-(DockHeight + 8.dp).toPx(), (full - small) / 2f, p)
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
}

private fun lerpDock(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction

// a floating stadium: its drop shadow and clip; Pear outline is off, the shader draws its own rim
private fun Modifier.dockShell(): Modifier = this
    .dropShadow(FluidMotion.Capsule, FluidMotion.ChromeDrop)
    .clip(FluidMotion.Capsule)

// Pear's lit-tab indicator pill #26FFFFFF under the tabs, following the same pill the shader lens reads
private fun Modifier.pearIndicator(pill: NavPillState, tabCount: Int): Modifier = drawBehind {
    val rect = pill.rect(size, tabCount, this) ?: return@drawBehind
    val grow = 1f + PearSwell * pill.lift.value
    val width = rect.width * grow
    val height = size.height - 8.dp.toPx()
    drawRoundRect(
        color = PearIndicator,
        topLeft = Offset(rect.center.x - width / 2f, (size.height - height) / 2f),
        size = Size(width, height),
        cornerRadius = CornerRadius(height / 2f),
        alpha = pill.shown.value,
    )
}

// one Pear tab in its biki(26) slot: 28dp icon over an 11sp label, white unlit, accent lit,
// rise-in 420ms staggered 18ms, press 220ms swell, pop 320ms on becoming the lit tab
@Composable
private fun RowScope.PearTab(
    screen: Screens,
    label: String,
    index: Int,
    isSelected: Boolean,
    onItemClick: (Screens, Boolean) -> Unit,
    onDoubleTap: (() -> Unit)?,
) {
    val viewConfiguration = LocalViewConfiguration.current
    val haptics = LocalMochyHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lastTap = remember { longArrayOf(0L) }
    val lit = animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "pear_tab_lit",
    )
    val pressScale = animateFloatAsState(
        targetValue = if (pressed) 1f + PearSwell else 1f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "pear_tab_press",
    )
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 18L)
        rise.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(isSelected) {
        if (isSelected) {
            pop.snapTo(1f)
            launch { pop.animateTo(1.12f, tween(140, easing = FastOutSlowInEasing)) }
            delay(140)
            pop.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
        }
    }

    val unlitIcon = rememberAsyncImagePainter(model = screen.iconIdInactive)
    val litIcon = rememberAsyncImagePainter(model = screen.iconIdActive)

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = interactionSource,
                indication = RemoteFocus,
                onClick = {
                    tabTapped(lastTap, viewConfiguration.doubleTapTimeoutMillis, onDoubleTap, haptics) {
                        onItemClick(screen, isSelected)
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                alpha = rise.value
                translationY = (1f - rise.value) * 12.dp.toPx()
                val scale = pressScale.value * pop.value
                scaleX = scale
                scaleY = scale
            },
        ) {
            val icons: @Composable () -> Unit = {
                Box(contentAlignment = Alignment.Center) {
                    // Pear press lamp: a soft light behind the icon while pressed
                    if (pressed) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                        )
                    }
                    Icon(
                        painter = unlitIcon,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                alpha = 1f - lit.value
                                compositingStrategy = CompositingStrategy.ModulateAlpha
                            },
                    )
                    Icon(
                        painter = litIcon,
                        contentDescription = null,
                        tint = PearAccent,
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                alpha = lit.value
                                compositingStrategy = CompositingStrategy.ModulateAlpha
                            },
                    )
                }
            }
            if (screen == Screens.Library) LibraryDownloadIcon { icons() } else icons()
            Text(
                text = label,
                color = if (isSelected) PearAccent else Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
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
                    .size(36.dp)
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
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) {
                        connection?.togglePlayPause()
                    },
            ) {
                Icon(
                    painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                    contentDescription = stringResource(if (playing) R.string.pause else R.string.play),
                    tint = Color(0xFF121214),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
