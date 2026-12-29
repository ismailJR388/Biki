// SpeedDialHero.kt

package com.mochyy.mochymusic.ui.component

import com.mochyy.mochymusic.ui.theme.BikiInk
import com.mochyy.mochymusic.ui.theme.BikiIsPop
import com.mochyy.mochymusic.ui.theme.BikiPaper
import com.mochyy.mochymusic.ui.theme.bikiCardEffect
import com.mochyy.mochymusic.ui.theme.bikiNeutral

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateTopPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.playback.PlayerConnection
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.utils.isTvLayout
import com.mochyy.mochymusic.ui.utils.resize
import com.mochyy.mochymusic.ui.utils.stableSystemBars

// the concept's tile grid: tiles this share of the hero's width, leaning up to the right
private const val TileShare = 0.44f
private const val TileGapShare = 0.05f
private const val TileTilt = -17f
private const val TileColumns = 4
private const val TileRows = 4

// where the middle of the grid sits, as a share of the hero, so the brightest tiles land above the words
private const val GridCenterX = 0.56f
private const val GridCenterY = 0.36f

// the concept's blank tile, shown until a cover loads
private val TileBlank  get() = bikiNeutral(Color(0xFFD9D9D9), Color(0xFF262626))

// the hero's own scrims dim this card already, so the wash keeps more of the covers' colour than a card does
private val HeroTintDarkening = floatArrayOf(0.3f, 0.45f, 0.6f)

private val SummonTitleStyle: TextStyle
    get() = HomeTitleStyle.copy(fontSize = 36.sp, lineHeight = 36.sp)

/** the hero card that opens your speed dial: its covers tilted over a wash of their own colours */
@Immutable
data class SpeedDialHeroItem(val covers: List<String>) : HeroCarouselItem {
    override fun label(isPlaying: Boolean): HeroLabel = HeroLabel("", textRes = R.string.speed_dial_label)
    override val mainText: String = ""
    override val mainTextRes: Int = R.string.ui_hero_summon_speed_dial
    override val subText: String = ""
    override val thumbnailUrl: String? = null
    override val mediaId: String? = null
    override val songTitle: String? = null
    override val artistName: String? = null
    override val albumTitle: String? = null
    override val opensPage: Boolean = true
    override fun onPlay(playerConnection: PlayerConnection, navController: NavController) = Unit
}

@Composable
internal fun SpeedDialHeroPage(
    item: SpeedDialHeroItem,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    transitionBlur: Boolean,
    onSummon: () -> Unit,
) {
    val peek = LocalHeroPeek.current
    // Pop only: the Summon page sits in the same sticker box as the other
    // Pop hero pages (black border + hard shadow over the dotted theme
    // background, collage clipped inside, blending to the theme colour at
    // the card's bottom). The wrapper is local to this page; every other
    // theme keeps the full-bleed hero exactly as before.
    val pop = BikiIsPop && !isTvLayout()
    val popShape = RoundedCornerShape(24.dp)
    val statusBarTop = WindowInsets.stableSystemBars.asPaddingValues().calculateTopPadding()
    PageWipe(pageOffset = pageOffset, curve = wipeCurve, blur = transitionBlur, peek = peek) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (pop) Modifier
                        .padding(start = 16.dp, end = 16.dp, top = statusBarTop + 72.dp, bottom = 20.dp)
                        .bikiCardEffect(popShape)
                        .clip(popShape)
                        .background(BikiPaper)
                    else Modifier
                )
        ) {
            // the whole card summons, not just the pill; the pill above it still takes its own taps
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = null, indication = null, onClick = onSummon)
                    .pageMediaDrift(pageOffset, peek)
                    .coverTintBackground(item.covers.take(2), seed = "speed_dial", darkening = HeroTintDarkening)
            ) {
                SpeedDialTiles(item.covers)
            }

            if (pop) SummonPopGradient() else HeroScrims()

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pageTextDrift(pageOffset, peek)
            ) {
                SummonChevrons(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 92.dp, end = if (pop) 10.dp else 0.dp)
                        .offset(x = if (pop) 0.dp else 18.dp)
                )
                HeroText(
                    label = null,
                    title = stringResource(R.string.speed_dial_summon_title),
                    pill = HeroPillKind.Summon,
                    onPillClick = onSummon,
                    titleStyle = SummonTitleStyle,
                    contentInset = if (pop) 24.dp else HomeContentInset,
                    bottomPadding = if (pop) 22.dp else null,
                    modifier = Modifier.align(Alignment.BottomStart),
                )
            }
        }
    }
}

// a tilted wall of the speed dial's covers, overflowing the card on every side
@Composable
private fun SpeedDialTiles(covers: List<String>) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val tile = maxWidth * TileShare
        val gap = maxWidth * TileGapShare
        val gridWidth = tile * TileColumns + gap * (TileColumns - 1)
        val gridHeight = tile * TileRows + gap * (TileRows - 1)
        val shape = RoundedCornerShape(tile * 0.14f)
        // a painter rather than a background, so a tile is one draw whether its cover is in or not
        val blank = remember { ColorPainter(TileBlank) }
        Column(
            verticalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier
                // bigger than the card on purpose: required size lets it spill out, centred
                .requiredSize(gridWidth, gridHeight)
                .offset(x = maxWidth * (GridCenterX - 0.5f), y = maxHeight * (GridCenterY - 0.5f))
                .graphicsLayer { rotationZ = TileTilt }
        ) {
            repeat(TileRows) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    repeat(TileColumns) { column ->
                        // a short speed dial repeats, staggered a step per row so the same cover never stacks
                        val url = covers[(row * TileColumns + column + row) % covers.size]
                        AsyncImage(
                            model = url.resize(360, 360),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            placeholder = blank,
                            error = blank,
                            fallback = blank,
                            modifier = Modifier
                                .size(tile)
                                .clip(shape),
                        )
                    }
                }
            }
        }
    }
}

// the two soft arrows at the right of the concept, pointing on toward the sheet; built once per size, not per frame
@Composable
private fun SummonChevrons(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .size(width = 96.dp, height = 60.dp)
            .drawWithCache {
                val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val brush = Brush.verticalGradient(
                    0f to BikiInk.copy(alpha = 0.42f),
                    1f to BikiInk.copy(alpha = 0.08f),
                )
                val arm = size.height / 2f - stroke.width
                val reach = arm * 0.8f
                val chevrons = Path().apply {
                    listOf(size.width * 0.3f, size.width * 0.72f).forEach { tipX ->
                        moveTo(tipX - reach, size.height / 2f - arm)
                        lineTo(tipX, size.height / 2f)
                        lineTo(tipX - reach, size.height / 2f + arm)
                    }
                }
                onDrawBehind { drawPath(chevrons, brush, style = stroke) }
            }
    )
}

// Pop Summon card: the collage blends into the selected Pop palette's
// background colour, reaching that exact colour at 100% opacity at the
// card's bottom edge, like the other Pop hero pages. No top fade.
@Composable
private fun BoxScope.SummonPopGradient() {
    Box(
        modifier = Modifier
            .matchParentSize()
            .drawWithCache {
                val blend = Brush.verticalGradient(
                    0f to BikiPaper.copy(alpha = 0f),
                    0.45f to BikiPaper.copy(alpha = 0f),
                    0.62f to BikiPaper.copy(alpha = 0.25f),
                    0.76f to BikiPaper.copy(alpha = 0.55f),
                    0.88f to BikiPaper.copy(alpha = 0.85f),
                    1f to BikiPaper.copy(alpha = 1f),
                    startY = 0f,
                    endY = size.height,
                )
                onDrawBehind { drawRect(blend) }
            }
    )
}
