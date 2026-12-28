// the people on dev spaces and the top half of each page: banner, avatar, name, a line about them and their links

package com.mochyy.mochymusic.ui.screens.settings.devspace

import com.mochyy.mochymusic.ui.theme.BikiInk
import com.mochyy.mochymusic.ui.theme.BikiPaper
import com.mochyy.mochymusic.ui.theme.bikiNeutral

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.transformations
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.backend.CatalogBackend
import com.mochyy.mochymusic.extensions.togglePlayPause
import com.mochyy.mochymusic.models.toMediaMetadata
import com.mochyy.mochymusic.module.catalog.SearchFilter.Companion.FILTER_SONG
import com.mochyy.mochymusic.module.catalog.SongItem
import com.mochyy.mochymusic.playback.queues.YouTubeQueue
import kotlinx.coroutines.launch
import com.mochyy.mochymusic.core.updater.DiscordUrl
import com.mochyy.mochymusic.core.updater.InstagramUrl
import com.mochyy.mochymusic.core.updater.ThreadsUrl
import com.mochyy.mochymusic.ui.component.LocalZoomOutOverlayState
import com.mochyy.mochymusic.ui.component.pressBounce
import com.mochyy.mochymusic.ui.screens.donate.showDonateSheet
import com.mochyy.mochymusic.ui.theme.CircleShape
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import com.mochyy.mochymusic.ui.utils.SoftBlurTransformation
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.component.rememberResourcePainter

internal data class DevSocial(val label: String, val url: String)

internal data class DevPerson(
    val name: String,
    val bio: String,
    @DrawableRes val avatar: Int,
    /** the main dev takes donations, the donate section only shows for them */
    val takesDonations: Boolean = false,
    val socials: List<DevSocial> = emptyList(),
)

internal val DevPeople = listOf(
    DevPerson(
        name = "Alvi",
        bio = "@alvi_onto · lead dev of Biki",
        avatar = R.drawable.dev_alvi,
        socials = listOf(
            DevSocial("GitHub", com.mochyy.mochymusic.core.updater.GithubRepoUrl),
            DevSocial("Discord", DiscordUrl),
        ).filter { it.url.isNotBlank() },
    ),
)

/** Alvi's picture fills the round frame center-cropped, like a social-platform profile pic */
@Composable
internal fun DevAvatar(
    person: DevPerson,
    modifier: Modifier = Modifier,
    avatarUrl: String = "",
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.clip(CircleShape).background(Color(0xFFDEEBF4)),
    ) {
        if (avatarUrl.isNotBlank()) {
            // live picture from profile.json; bundled picture while it loads / if it fails
            AsyncImage(
                model = avatarUrl,
                contentDescription = person.name,
                contentScale = ContentScale.Crop,
                placeholder = rememberResourcePainter(person.avatar),
                error = rememberResourcePainter(person.avatar),
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = rememberResourcePainter(person.avatar),
                contentDescription = person.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private val AvatarSize = 84.dp
private val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** one person's whole page, its sections rise in one after another the first time it shows */
@Composable
internal fun DevProfilePage(
    person: DevPerson,
    profile: DeveloperProfile,
    scrollState: ScrollState,
    bannerHeight: Dp,
    modifier: Modifier = Modifier,
    below: @Composable ColumnScope.() -> Unit,
) {
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(900, easing = Emphasized)) }
    // each section starts a little after the one above it
    fun Modifier.rise(step: Int): Modifier = graphicsLayer {
        val p = ((reveal.value - step * 0.08f) / 0.6f).coerceIn(0f, 1f)
        alpha = p
        translationY = (1f - p) * 26.dp.toPx()
    }

    Column(modifier.fillMaxSize().verticalScroll(scrollState)) {
        ProfileHeader(person, profile, scrollState, bannerHeight)

        Column(Modifier.padding(horizontal = DevSideInset)) {
            Text(
                profile.name,
                style = devText(40f, tracking = -1.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 10.dp).rise(0),
            )
            Column(Modifier.rise(1)) {
                Rule(Modifier.padding(top = 16.dp))
                Text(
                    listOf(profile.handle, profile.title)
                        .filter { it.isNotBlank() }.joinToString(" · "),
                    style = devText(15f, FontWeight.SemiBold, DevLinkText, -0.4f),
                    modifier = Modifier.padding(top = 22.dp),
                )
                if (profile.bio.isNotBlank()) {
                    Text(
                        profile.bio,
                        style = devText(15f, FontWeight.Normal, DevLinkText, -0.4f),
                        modifier = Modifier.padding(top = 10.dp, bottom = 22.dp),
                    )
                } else {
                    Spacer(Modifier.height(22.dp))
                }
                Rule()
            }

            val socials = listOf(
                DevSocial("GitHub", profile.githubUrl),
                DevSocial("Discord", profile.discordUrl),
            ).filter { it.url.isNotBlank() }
            if (person.takesDonations || socials.isNotEmpty()) {
                Column(Modifier.rise(2).padding(top = 22.dp)) {
                    if (person.takesDonations) {
                        val popup = LocalZoomOutOverlayState.current
                        SectionTitle(stringResource(R.string.donate))
                        DevLinkRow(stringResource(R.string.s3_dev_donate_me)) { popup.showDonateSheet() }
                        Spacer(Modifier.height(14.dp))
                    }
                    if (socials.isNotEmpty()) {
                        val context = LocalContext.current
                        SectionTitle(stringResource(R.string.socials_title))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            socials.forEach { social ->
                                DevLinkRow(social.label) { context.openDevUrl(social.url) }
                            }
                        }
                    }
                    Rule(Modifier.padding(top = 22.dp))
                }
            }

            if (profile.announcement.isNotBlank()) {
                Column(Modifier.rise(3).padding(top = 22.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DevCard)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                    ) {
                        Text(
                            profile.announcement,
                            style = devText(15f, FontWeight.SemiBold, BikiInk, -0.4f),
                        )
                    }
                    Rule(Modifier.padding(top = 22.dp))
                }
            }

            if (profile.featuredSongs.isNotEmpty()) {
                Column(Modifier.rise(3).padding(top = 22.dp)) {
                    SectionTitle("Featured songs")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        profile.featuredSongs.forEach { song -> FeaturedSongRow(song) }
                    }
                    Rule(Modifier.padding(top = 22.dp))
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.rise(3).padding(top = 22.dp),
                content = below,
            )
        }
    }
}

/** the banner is the person's own picture, blurred and dimmed, so every page gets its own colour */
@Composable
private fun ProfileHeader(person: DevPerson, profile: DeveloperProfile, scrollState: ScrollState, bannerHeight: Dp) {
    val context = LocalContext.current
    // blurred once, small and off the main thread, so it costs the same on every phone
    val banner = remember(person.avatar, profile.avatarUrl) {
        ImageRequest.Builder(context)
            .data(profile.avatarUrl.ifBlank { person.avatar })
            .size(192)
            .transformations(SoftBlurTransformation())
            .build()
    }
    Box(Modifier.fillMaxWidth().height(bannerHeight + AvatarSize / 2)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .graphicsLayer {
                    translationY = scrollState.value * 0.45f
                    alpha = 1f - (scrollState.value / bannerHeight.toPx()).coerceIn(0f, 1f) * 0.6f
                }
                .background(bikiNeutral(Color(0xFF4A4A4A), Color(0xFFB5B5B5))),
        ) {
            AsyncImage(
                model = banner,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        drawContent()
                        drawRect(BikiPaper.copy(alpha = 0.32f))
                        // melts into the black page so the avatar's lower half sits on one colour
                        drawRect(Brush.verticalGradient(0.55f to Color.Transparent, 1f to BikiPaper))
                    },
            )
        }
        DevAvatar(
            person,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = DevSideInset - 2.dp)
                .size(AvatarSize)
                .graphicsLayer {
                    val p = (scrollState.value / bannerHeight.toPx()).coerceIn(0f, 1f)
                    val s = 1f - 0.18f * p
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(0f, 1f)
                },
            avatarUrl = profile.avatarUrl,
        )
    }
}

@Composable
private fun Rule(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(DevRule))
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = devText(17f, tracking = -0.6f), modifier = Modifier.padding(bottom = 10.dp))
}

/** a dark row with a grey label as in the mock, it squishes a little under the finger */
@Composable
private fun DevLinkRow(label: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .pressBounce(interaction, pressedScale = 0.96f)
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(DevCard)
            .clickable(interactionSource = interaction, indication = RemoteFocus, onClick = onClick)
            .padding(horizontal = 18.dp),
    ) {
        Text(label, style = devText(15f, FontWeight.SemiBold, DevLinkText, -0.4f), maxLines = 1)
    }
}

/** one featured song from profile.json; tap searches and plays the best match */
@Composable
private fun FeaturedSongRow(song: FeaturedSong) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val scope = rememberCoroutineScope()
    var loading by remember(song.query) { mutableStateOf(false) }
    val mediaMetadata = playerConnection?.mediaMetadata?.collectAsState()?.value
    val interaction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .pressBounce(interaction, pressedScale = 0.96f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DevCard)
            .clickable(interactionSource = interaction, indication = RemoteFocus) {
                if (loading) return@clickable
                val connection = playerConnection ?: return@clickable
                loading = true
                scope.launch {
                    val item = CatalogBackend.search(song.query, FILTER_SONG)
                        .getOrNull()?.items?.filterIsInstance<SongItem>()?.firstOrNull()
                    loading = false
                    when {
                        item == null -> Toast.makeText(
                            context,
                            "Couldn't find \"${song.title}\"",
                            Toast.LENGTH_SHORT,
                        ).show()
                        item.id == mediaMetadata?.id -> connection.player.togglePlayPause()
                        else -> connection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                    }
                }
            }
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                song.title,
                style = devText(15f, FontWeight.SemiBold, BikiInk, -0.4f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (song.artist.isNotBlank()) {
                Text(
                    song.artist,
                    style = devText(13f, FontWeight.Normal, DevLinkText, -0.4f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (loading) {
            Text(
                "…",
                style = devText(15f, FontWeight.SemiBold, DevLinkText, -0.4f),
                modifier = Modifier.padding(end = 8.dp),
            )
        }
        Icon(
            painterResource(R.drawable.play),
            contentDescription = "Play ${song.title}",
            tint = BikiInk,
            modifier = Modifier.size(20.dp),
        )
    }
}
