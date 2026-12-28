// LaunchIntro.kt

package com.mochyy.mochymusic.ui.launch

import com.mochyy.mochymusic.ui.theme.BikiInk
import com.mochyy.mochymusic.ui.theme.BikiPaper
import com.mochyy.mochymusic.ui.theme.BikiPaletteState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp as lerpColor

import android.content.Context
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.PathParser
import com.mochyy.mochymusic.ui.component.BlurEffectCache
import com.mochyy.mochymusic.utils.AppIcon
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

// a cold start in order, the system splash shows the filled mark and the overlay draws the same thing in the same spot, the mark holds still while the player service, theme and home come up, then flies into home's logo, and only then does the heavy work get the main thread

/** process-wide: heavy startup work waits here until the launch intro has landed */
object LaunchGate {
    private val introDone = MutableStateFlow(false)
    private val splashGone = MutableStateFlow(false)

    /** a launch that plays the intro shows Home's skeleton first, even when its data is in already */
    @Volatile
    internal var holdHome = false

    /** a fresh launch from the launcher: the intro will play */
    fun begin() {
        holdHome = true
        splashGone.value = false
        introDone.value = false
    }

    /** no intro this time (a deep link, a recreated activity): nothing waits */
    fun skip() {
        holdHome = false
        introDone.value = true
    }

    /** the system splash has stepped aside; the app's own mark is the one on screen now */
    fun onSplashGone() {
        splashGone.value = true
    }

    internal fun finish() {
        introDone.value = true
    }

    internal suspend fun awaitSplashGone(timeoutMillis: Long) {
        withTimeoutOrNull(timeoutMillis) { splashGone.first { it } }
    }

    // suspends until the intro has landed but nevr longer than the timeout, a process started for the player service alone has no intro and shouldn't wait for one
    suspend fun awaitIntro(timeoutMillis: Long = 8_000L) {
        withTimeoutOrNull(timeoutMillis) { introDone.first { it } }
    }
}

// the flight, still then a gentle start then a long settle into the logo, scale leads the move a little so the big mark has shrunk before it crosses the screen
private const val FlightMillis = 660
private val MoveEasing = CubicBezierEasing(0.55f, 0f, 0.1f, 1f)
private val ScaleEasing = CubicBezierEasing(0.45f, 0f, 0.1f, 1f)

// the skeleton: each piece rises a little after the one above it
private const val RiseDelayMillis = 80
private const val RiseMillis = 520
private const val RiseStaggerMillis = 50
private const val RiseOrders = 4
private const val RiseTotalMillis = RiseMillis + (RiseOrders - 1) * RiseStaggerMillis
private val RiseEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val RiseDistance = 56.dp

// the essentials get this long then the intro plays regardless, generous because home's first real composition is the heaviest frame of the launch and must land while the mark stands still, a debug build can take a couple of seconds
private const val EssentialsTimeoutMillis = 1_000L

// the splash steps aside once the first frame is up; a launch with no splash at all moves on after this
private const val SplashTimeoutMillis = 600L

// blur through the middle of the morph, in the mark's own units (it scales with the mark)
private const val BlurPeak = 8f

// the anime icon bouncing out into the mark, ripple and all
private const val PreludeMillis = 1_100

// an adaptive icon on the splash: its 108dp layers drawn at 240dp, shown through a 160dp circle
private const val IconLayerSize = 240f / 288f * 235f
private const val IconCircleRadius = 80f / 288f * 235f

// the system splash draws an icon with no background at 288dp, masked to a 192dp circle
private val SplashIconSize = 288.dp
private const val SplashViewport = 235f
private const val SplashMaskRadius = 96f / 288f * SplashViewport

// Biki. mark: ic_splash_mark draws it in a 130-unit box starting at 52.5,52.5 in splash units
private val MarkOffset = Offset(52.5f, 52.5f)
private const val MarkViewportWidth = 130f
private const val MarkViewportHeight = 130f

// the splash viewport's centre: the point the flight scales around
private val Pivot = Offset(SplashViewport / 2f, SplashViewport / 2f)

// everything the marks draw, plus room for the blur, in splash units
private val ArtBounds = RectF(44f, 36f, 204f, 200f)

// the layer the blur runs on: the marks, and the anime icon's circle as it winds up
private val LayerBounds = RectF(28f, 28f, 207f, 207f)

@Stable
class LaunchIntroState internal constructor(
    val plays: Boolean,
    // the anime icon the splash showed (android 13+); null starts from the filled mark as always
    internal val icon: AppIcon? = null,
) {
    internal val prelude = Animatable(if (plays && icon != null) 0f else 1f)
    // captured once: the two themes open differently and never swap mid-intro
    internal val lightTheme = BikiPaletteState.light
    // Light only: 0 = black splash, 1 = white; Default starts (and stays) at 1, no fade runs
    internal val themeFade = Animatable(if (plays && lightTheme) 0f else 1f)
    internal val flight = Animatable(if (plays) 0f else 1f)
    internal val rise = Animatable(if (plays) 0f else 1f)

    /** Home's logo in root coordinates: where the mark lands */
    internal var markBounds by mutableStateOf<Rect?>(null)

    /** the real Home (not its shell) has composed once */
    internal var homeComposed by mutableStateOf(false)

    /** the mark has reached the logo; the real logo shows from this frame on */
    internal var landed by mutableStateOf(!plays)

    /** everything has settled; the overlay and every launch modifier step out of the way */
    var done by mutableStateOf(!plays)
        internal set

    internal fun riseAt(order: Int): Float {
        val millis = rise.value * RiseTotalMillis - order * RiseStaggerMillis
        return RiseEasing.transform((millis / RiseMillis).coerceIn(0f, 1f))
    }
}

val LocalLaunchIntro = staticCompositionLocalOf<LaunchIntroState?> { null }

@Composable
fun rememberLaunchIntroState(plays: Boolean): LaunchIntroState = remember { LaunchIntroState(plays) }

// home's logo is the spot the launch mark lands on, it reports where it is and stays hidden until the flying mark gets there and then takes over in the same frame
@Composable
fun Modifier.launchMarkTarget(): Modifier {
    val state = LocalLaunchIntro.current ?: return this
    if (state.done) return this
    return this
        .onGloballyPositioned { state.markBounds = it.boundsInRoot() }
        .graphicsLayer { alpha = if (state.landed) 1f else 0f }
}

// a piece of the skeleton that rises into place during the intro, order staggers it after the pieces above, read in the draw phase only so the rise never recomposes anything
@Composable
fun Modifier.launchRise(order: Int, distance: Dp = RiseDistance): Modifier {
    val state = LocalLaunchIntro.current ?: return this
    if (state.done) return this
    return graphicsLayer {
        val e = state.riseAt(order)
        alpha = e
        translationY = (1f - e) * distance.toPx()
        // faded per draw rather than through a buffer: some of these pieces are screen-sized
        compositingStrategy = CompositingStrategy.ModulateAlpha
    }
}

/** the real Home calls this once it has composed; the mark doesn't take off before then */
@Composable
fun ReportLaunchHomeComposed() {
    val state = LocalLaunchIntro.current ?: return
    if (state.done || state.homeComposed) return
    LaunchedEffect(state) { state.homeComposed = true }
}

// home holds its skeleton while this is true, the first home after a launch starts from bones so its content always arrives with its reveal instead of popping in under the intro
@Composable
fun rememberLaunchHold(): Boolean {
    var held by remember { mutableStateOf(LaunchGate.holdHome) }
    if (held) {
        LaunchedEffect(Unit) {
            // the intro always ends (its waits all time out), so this is only a backstop
            LaunchGate.awaitIntro(timeoutMillis = 15_000L)
            LaunchGate.holdHome = false
            held = false
        }
    }
    return held
}

/** where the mark is and how big, at one point of its flight */
private class MarkPlacement(val origin: Offset, val unit: Float)

// sits on top of the whole app for the intro, the black of the splash and the mark flying from the splash's spot into home's logo, the mark waits for the essentials before it moves
@Composable
fun LaunchIntroOverlay(
    state: LaunchIntroState,
    essentialsReady: Boolean,
    hold: Boolean = false,
    animationPreload: kotlinx.coroutines.Job? = null,
) {
    if (state.done) return
    val ready by rememberUpdatedState(essentialsReady)
    val currentHold by rememberUpdatedState(hold)
    val art = remember { LaunchMarkArt() }
    val context = LocalContext.current
    // read once for the first frame: it has to match what the splash showed
    val iconArt = remember { state.icon?.let { LaunchIconArt(context, it) } }

    LaunchedEffect(state) {
        // while Who's Listening is on screen, hold the mark still instead of letting the essentials timeout fly underneath it
        if (currentHold) snapshotFlow { !currentHold }.first { it }
        val shownAt = SystemClock.uptimeMillis()
        val inTime = withTimeoutOrNull(EssentialsTimeoutMillis) {
            snapshotFlow { ready && state.homeComposed && state.markBounds != null }.first { it }
        } != null
        // the system splash still covers us until the first frame is up, and flying unnder it would spend the start of the flight where nobody can see it
        LaunchGate.awaitSplashGone(SplashTimeoutMillis)
        // a slow driver must never hold the mark still indefinitely
        if (animationPreload?.isActive == true) withTimeoutOrNull(80L) { animationPreload.join() }
        Timber.tag("LaunchIntro").d(
            "take-off after %dms, essentials %s (player+theme=%b home=%b logo=%b)",
            SystemClock.uptimeMillis() - shownAt, if (inTime) "ready" else "timed out",
            ready, state.homeComposed, state.markBounds != null,
        )
        // whatever just came up draws its first (heavy) frame while the mark is still standing
        withFrameNanos { }
        withFrameNanos { }
        // Light: slowly gradient black -> white while the logo crossfades white -> black, then intro as before
        if (state.themeFade.value < 1f) {
            state.themeFade.animateTo(1f, tween(750, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)))
        }
        if (state.prelude.value < 1f) {
            state.prelude.animateTo(1f, tween(PreludeMillis, easing = LinearEasing))
        }
        val flightAt = SystemClock.uptimeMillis()
        var worstFrame = 0L
        coroutineScope {
            val watch = if (com.mochyy.mochymusic.BuildConfig.DEBUG) launch {
                var last = withFrameNanos { it }
                while (true) {
                    val now = withFrameNanos { it }
                    worstFrame = maxOf(worstFrame, (now - last) / 1_000_000L)
                    last = now
                }
            } else null
            launch { state.rise.animateTo(1f, tween(RiseTotalMillis, RiseDelayMillis, LinearEasing)) }
            state.flight.animateTo(1f, tween(FlightMillis, easing = LinearEasing))
            state.landed = true
            watch?.cancel()
        }
        Timber.tag("LaunchIntro").d(
            "landed %dms after take-off, worst frame %dms", SystemClock.uptimeMillis() - flightAt, worstFrame,
        )
        LaunchGate.finish()
        state.done = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // the splash's black, fading off the skeleton; it also keeps taps off the skeleton
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                        }
                    }
                }
                .drawBehind {
                    val backdrop = 1f - smoothstep(0.18f, 0.7f, state.flight.value)
                    if (backdrop > 0f) {
                        val f = state.themeFade.value
                        if (f >= 1f) {
                            drawRect(BikiPaper.copy(alpha = backdrop))
                        } else {
                            // vertical gradient: white rises from the bottom as black lifts
                            val top = lerpColor(Color.Black, Color(0xFFFAFAFB), (f * 0.85f).coerceIn(0f, 1f))
                            val bottom = lerpColor(Color.Black, Color(0xFFFAFAFB), f)
                            drawRect(
                                Brush.verticalGradient(listOf(top, bottom)),
                                alpha = backdrop,
                            )
                        }
                    }
                }
        )

        // the anime icon's ripple, running out from under the mark as it bounces in; drawn flat, never blurred
        if (iconArt != null) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val ripple = rippleAt(state.prelude.value) ?: return@drawBehind
                        drawCircle(
                            color = BikiInk.copy(alpha = 0.32f * (1f - ripple)),
                            radius = IconCircleRadius * (0.9f + 1.3f * ripple) * SplashIconSize.toPx() / SplashViewport,
                            center = center,
                            style = Stroke(width = (7f * (1f - ripple) + 1.5f) * SplashIconSize.toPx() / SplashViewport),
                        )
                    }
            )
        }

        // fixed-size layer scaled by graphicsLayer so skia reuses one fbo instead of allocating ~50 scratch render targets across the flight
        Spacer(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val windowSize = IntSize(constraints.maxWidth, constraints.maxHeight)
                    val baseUnit = SplashIconSize.toPx() / SplashViewport
                    val baseW = ceil(LayerBounds.width() * baseUnit).toInt().coerceAtLeast(1)
                    val baseH = ceil(LayerBounds.height() * baseUnit).toInt().coerceAtLeast(1)
                    val placeable = measurable.measure(Constraints.fixed(baseW, baseH))
                    layout(windowSize.width, windowSize.height) {
                        // the mark keeps its size in layout so flying across the screen only moves its layer
                        placeable.placeWithLayer(0, 0) {
                            val placement = placementAt(state, windowSize)
                            val ratio = placement.unit / baseUnit
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                            translationX = placement.origin.x + LayerBounds.left * placement.unit
                            translationY = placement.origin.y + LayerBounds.top * placement.unit
                            scaleX = ratio
                            scaleY = ratio
                            val p = state.prelude.value
                            val blur = if (p < 1f) preludeLook(p).blur else BlurPeak * bell((state.flight.value - 0.04f) / 0.76f)
                            renderEffect = BlurEffectCache.element(blur * baseUnit)
                        }
                    }
                }
                .drawBehind {
                    val t = state.flight.value
                    if (state.landed) return@drawBehind
                    val baseUnit = SplashIconSize.toPx() / SplashViewport
                    val p = state.prelude.value
                    if (p < 1f && iconArt != null) {
                        val look = preludeLook(p)
                        drawIntoCanvas { canvas ->
                            val native = canvas.nativeCanvas
                            native.save()
                            native.translate(-LayerBounds.left * baseUnit, -LayerBounds.top * baseUnit)
                            native.scale(baseUnit, baseUnit)
                            iconArt.draw(native, look.iconAlpha, look.iconScale)
                            art.draw(native, look.markAlpha, 0f, look.markScale, markColor(state.themeFade.value, state.lightTheme))
                            native.restore()
                        }
                        return@drawBehind
                    }
                    val fade = if (state.markBounds == null) 1f - smoothstep(0.55f, 1f, t) else 1f
                    val filledAlpha = (1f - smoothstep(0.3f, 0.78f, t)) * fade
                    val outlineAlpha = smoothstep(0.12f, 0.6f, t) * fade
                    drawIntoCanvas { canvas ->
                        val native = canvas.nativeCanvas
                        native.save()
                        native.translate(-LayerBounds.left * baseUnit, -LayerBounds.top * baseUnit)
                        native.scale(baseUnit, baseUnit)
                        art.draw(native, filledAlpha, outlineAlpha, color = markColor(state.themeFade.value, state.lightTheme))
                        native.restore()
                    }
                }
        )
    }
}

/** the mark's place at the flight's current point, for an overlay of [size] */
private fun Density.placementAt(state: LaunchIntroState, size: IntSize): MarkPlacement {
    val t = state.flight.value
    val splashSize = SplashIconSize.toPx()
    val startUnit = splashSize / SplashViewport
    val startOrigin = Offset(size.width / 2f - splashSize / 2f, size.height / 2f - splashSize / 2f)

    val target = state.markBounds
    val endUnit: Float
    val endOrigin: Offset
    if (target != null) {
        // the logo is an Icon: its art is fitted and centred in the logo's box
        endUnit = min(target.width / MarkViewportWidth, target.height / MarkViewportHeight)
        val artLeft = target.left + (target.width - MarkViewportWidth * endUnit) / 2f
        val artTop = target.top + (target.height - MarkViewportHeight * endUnit) / 2f
        endOrigin = Offset(artLeft, artTop) - MarkOffset * endUnit
    } else {
        // nowhere to land (Home never laid out): settle smaller where it is and fade
        endUnit = startUnit * 0.6f
        endOrigin = startOrigin + Pivot * (startUnit - endUnit)
    }

    val unit = startUnit * (endUnit / startUnit).pow(ScaleEasing.transform(t))
    val pivot = lerp(startOrigin + Pivot * startUnit, endOrigin + Pivot * endUnit, MoveEasing.transform(t))
    return MarkPlacement(origin = pivot - Pivot * unit, unit = unit)
}

/** the Biki. mark, in the splash drawable's units, ready to draw at any scale */
private class LaunchMarkArt {
    // two ovals + four-point sparkle, matching ic_splash_mark / ic_mochy_mark
    private val mark = path(
        "M113.04,55.10L118.85,55.10L118.99,55.24L122.39,55.38L122.53,55.52L124.37,55.67L128.05,56.37L132.30,57.65L137.4" +
            "0,60.06L139.81,61.62L142.08,63.46L143.78,65.16L145.90,67.85L147.89,71.67L148.45,73.52L148.74,73.80L148.59,73.9" +
            "4L148.88,74.22L148.74,74.51L149.02,74.79L149.16,75.36L149.44,77.91L149.59,78.05L149.59,83.01L149.44,83.15L149." +
            "16,85.70L148.88,85.98L149.02,86.26L148.74,86.55L148.88,86.83L148.59,87.11L148.45,88.11L147.04,92.21L144.91,96." +
            "46L144.49,96.75L144.34,97.31L141.94,100.86L139.24,104.11L134.57,108.79L129.90,112.61L125.79,115.45L125.22,115." +
            "59L120.55,118.42L117.29,119.98L114.60,120.97L113.75,121.54L109.92,122.95L109.50,122.95L105.53,124.23L101.14,12" +
            "5.08L100.86,125.36L100.71,125.22L100.15,125.50L95.19,126.07L95.05,126.21L93.35,126.21L93.21,126.35L85.41,126.3" +
            "5L85.27,126.21L82.44,126.07L82.30,125.93L79.04,125.50L78.47,125.22L78.33,125.36L78.05,125.08L73.52,123.95L68.8" +
            "4,121.96L65.30,119.70L61.62,116.44L58.64,112.47L57.65,110.49L56.37,106.95L55.95,104.82L55.95,103.97L55.81,103." +
            "83L55.81,102.27L55.67,102.13L55.81,98.02L56.80,93.06L58.22,89.10L58.64,88.25L58.92,88.11L59.49,86.55L60.20,85." +
            "27L62.47,81.73L66.01,77.48L66.01,77.20L69.83,73.37L75.92,68.42L82.01,64.45L82.86,64.17L83.15,63.88L87.82,61.47" +
            "L96.46,58.07L98.02,57.79L99.01,57.37L101.28,56.80L106.24,55.81L108.36,55.67L109.50,55.38L110.91,55.38L111.05,5" +
            "5.24L112.90,55.24ZM119.98,133.15L123.66,133.15L123.80,133.29L123.95,133.15L124.23,133.44L126.07,133.44L127.49," +
            "133.72L128.76,133.72L135.42,135.14L139.53,136.55L140.66,137.26L142.93,138.25L145.62,139.81L147.18,140.94L147.7" +
            "4,141.65L148.03,141.65L151.00,144.63L152.70,147.32L152.99,147.46L154.12,149.87L154.69,151.57L154.97,153.84L155" +
            ".11,153.98L155.11,157.52L154.97,157.66L154.83,159.22L153.98,162.05L152.84,164.32L150.86,167.15L148.45,169.70L1" +
            "46.47,171.40L144.77,172.68L141.79,174.52L138.82,175.79L137.97,176.36L134.14,177.78L132.59,178.06L129.75,178.91" +
            "L127.35,179.19L126.50,179.48L125.50,179.48L125.36,179.62L121.96,179.76L121.82,179.90L115.02,179.90L114.88,179." +
            "76L113.32,179.76L113.18,179.62L112.05,179.62L111.05,179.33L108.50,179.05L104.54,178.06L100.15,176.50L99.72,176" +
            ".08L98.73,175.79L96.32,174.52L93.35,172.53L89.66,169.13L87.26,165.88L85.70,162.62L84.99,159.08L84.99,155.68L85" +
            ".56,152.99L85.84,152.14L86.12,151.85L85.98,151.71L86.55,150.86L87.26,149.02L89.66,145.62L93.35,142.08L97.17,13" +
            "9.39L98.02,139.10L102.27,136.84L104.82,135.99L105.25,135.70L105.81,135.70L107.80,134.99L113.18,133.86L116.86,1" +
            "33.58L117.00,133.44L119.70,133.44ZM159.22,100.86L159.64,102.84L160.21,104.26L161.48,106.52L162.90,108.50L166.3" +
            "0,111.76L169.56,113.75L172.53,114.88L175.37,115.45L176.93,115.45L177.07,115.59L177.21,115.45L177.63,115.59L177" +
            ".92,115.45L178.20,115.59L179.33,115.45L177.49,115.87L174.23,117.29L173.67,117.85L173.38,117.85L173.24,118.14L1" +
            "72.96,118.14L171.40,119.27L168.28,122.53L166.58,125.22L165.17,129.05L164.74,131.31L164.74,132.30L164.46,132.59" +
            "L164.60,132.73L164.46,134.71L164.74,135.70L164.60,135.70L164.46,135.28L164.32,134.57L164.46,134.43L164.18,134." +
            "29L163.75,132.59L162.62,130.32L161.48,128.76L161.48,128.48L157.52,124.51L157.23,124.51L156.81,124.09L154.69,12" +
            "2.81L154.40,122.81L153.13,122.10L151.43,121.54L150.86,121.54L150.72,121.25L148.45,120.97L148.31,120.83L146.19," +
            "120.83L146.04,120.69L145.76,120.83L144.49,120.83L145.05,120.83L147.18,120.12L150.15,118.70L153.27,116.30L155.9" +
            "6,113.18L155.96,112.90L156.24,112.75L156.38,112.19L156.81,111.90L157.66,110.20L158.79,106.95L159.08,104.40L159" +
            ".22,104.26Z"
    )
    private val mask = Path().apply { addCircle(Pivot.x, Pivot.y, SplashMaskRadius, Path.Direction.CW) }

    // splash stage: white mark on the black splash background, transparent around it
    private val darkFill = paint(android.graphics.Color.WHITE) { style = Paint.Style.FILL }

    // home stage: the same mark in white on the dark UI
    private val lightFill = paint(android.graphics.Color.WHITE) { style = Paint.Style.FILL }

    fun draw(canvas: android.graphics.Canvas, filledAlpha: Float, outlineAlpha: Float, filledScale: Float = 1f, color: Int = android.graphics.Color.WHITE) {
        darkFill.color = color
        lightFill.color = color
        if (filledAlpha > 0.002f) {
            canvas.saveLayerAlpha(LayerBounds, (filledAlpha * 255f).toInt())
            canvas.scale(filledScale, filledScale, Pivot.x, Pivot.y)
            canvas.clipPath(mask)
            canvas.drawPath(mark, darkFill)
            canvas.restore()
        }
        if (outlineAlpha > 0.002f) {
            canvas.saveLayerAlpha(ArtBounds, (outlineAlpha * 255f).toInt())
            canvas.drawPath(mark, lightFill)
            canvas.restore()
        }
    }

    private fun path(data: String): Path = PathParser.createPathFromPathData(data)

    private inline fun paint(color: Int, setup: Paint.() -> Unit) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            setup()
        }
}

/** the launcher icon as the splash drew it: its background and art through a circle, in splash units */
private class LaunchIconArt(context: Context, icon: AppIcon) {
    private val fill = icon.background?.let { color -> Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = context.getColor(color) } }
    // drawn into a fixed box and scaled, so a vector renders sharp at whatever size the canvas asks
    private val art = ContextCompat.getDrawable(context, icon.foreground)?.mutate()?.apply { setBounds(0, 0, ArtBox, ArtBox) }
    private val circle = Path().apply { addCircle(Pivot.x, Pivot.y, IconCircleRadius, Path.Direction.CW) }

    fun draw(canvas: android.graphics.Canvas, alpha: Float, scale: Float) {
        if (alpha <= 0.002f) return
        canvas.saveLayerAlpha(LayerBounds, (alpha * 255f).toInt())
        canvas.scale(scale, scale, Pivot.x, Pivot.y)
        canvas.clipPath(circle)
        fill?.let { canvas.drawPath(circle, it) }
        art?.let {
            canvas.translate(Pivot.x - IconLayerSize / 2f, Pivot.y - IconLayerSize / 2f)
            canvas.scale(IconLayerSize / ArtBox, IconLayerSize / ArtBox)
            it.draw(canvas)
        }
        canvas.restore()
    }

    private companion object {
        const val ArtBox = 1024
    }
}

/** the icon and the mark at one point of the prelude, and the blur over both */
private class PreludeLook(val iconAlpha: Float, val iconScale: Float, val markAlpha: Float, val markScale: Float, val blur: Float)

// mochy winds up a little and zooms out, then the mark pops in past its size and settles while the ripple runs out
private fun preludeLook(t: Float): PreludeLook {
    val out = (t / 0.5f).coerceIn(0f, 1f)
    val pop = ((t - 0.38f) / 0.62f).coerceIn(0f, 1f)
    return PreludeLook(
        iconAlpha = 1f - smoothstep(0.55f, 1f, out),
        iconScale = 1f - 0.7f * backIn(out),
        markAlpha = smoothstep(0f, 0.25f, pop),
        markScale = 0.35f + 0.65f * springOut(pop),
        blur = BlurPeak * 1.4f * bell((t - 0.12f) / 0.5f),
    )
}

/** how far the ripple has run, 0 to 1, or null while there's none */
private fun rippleAt(t: Float): Float? = ((t - 0.5f) / 0.5f).takeIf { it in 0f..1f }

// starts by pulling back a little before it goes, the wind-up of a zoom out
private fun backIn(x: Float): Float = x * x * (2.70158f * x - 1.70158f)

// a spring let go: past 1 by about a sixth, back under, then still, landing on exactly 1
private fun springOut(x: Float): Float = (1f - exp(-6f * x) * cos(10f * x)) / (1f - exp(-6f) * cos(10f))

/** logo colour during the Light intro fade: white on black -> black on white */
private fun markColor(fade: Float, lightTheme: Boolean): Int {
    // Default/Dark: the pre-biki(13) intro exactly — white mark on black, no crossfade
    if (!lightTheme) return android.graphics.Color.WHITE
    val v = (255f * (1f - fade) + 17f * fade).toInt().coerceIn(0, 255)
    return android.graphics.Color.rgb(v, v, v)
}

private fun smoothstep(from: Float, to: Float, x: Float): Float {
    val t = ((x - from) / (to - from)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/** 0 at both ends, 1 in the middle, soft all the way */
private fun bell(x: Float): Float {
    if (x <= 0f || x >= 1f) return 0f
    val s = sin(PI.toFloat() * x)
    return s * s
}
