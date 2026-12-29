package com.mochyy.mochymusic.ui.screens.update

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mochyy.mochymusic.BuildConfig
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.RemoteUpdateDismissedIdKey
import com.mochyy.mochymusic.core.updater.GithubOwner
import com.mochyy.mochymusic.core.updater.GithubRepo
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.component.pressBounce
import com.mochyy.mochymusic.ui.screens.settings.devspace.DeveloperProfileRepository
import com.mochyy.mochymusic.ui.screens.settings.integrations.backup.BackupRoute
import com.mochyy.mochymusic.utils.rememberPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private data class RemoteUpdate(
    val enabled: Boolean,
    val id: String,
    val version: String,
    val versionCode: Int,
    val whatsNew: List<String>,
    val downloadUrl: String,
    val mandatory: Boolean,
    val showEveryOpen: Boolean,
)

private const val RemoteUpdateUrl =
    "https://raw.githubusercontent.com/$GithubOwner/$GithubRepo/main/developer/update.json"
private const val RemoteUpdateCache = "remote_update.json"

private fun parseRemoteUpdate(json: String): RemoteUpdate? = runCatching {
    val root = JSONObject(json)
    val downloadUrl = root.optString("downloadUrl").trim()
    if (!downloadUrl.startsWith("https://")) return null
    val whatsNew = root.optJSONArray("whatsNew")?.let { array ->
        buildList {
            for (i in 0 until array.length()) {
                array.optString(i).trim().takeIf { it.isNotBlank() }?.let(::add)
            }
        }
    } ?: emptyList()
    RemoteUpdate(
        enabled = root.optBoolean("enabled", false),
        id = root.optString("id").trim(),
        version = root.optString("version").trim(),
        versionCode = root.optInt("versionCode", 0),
        whatsNew = whatsNew,
        downloadUrl = downloadUrl,
        mandatory = root.optBoolean("mandatory", false),
        showEveryOpen = root.optBoolean("showEveryOpen", false),
    ).takeIf { it.id.isNotBlank() && it.version.isNotBlank() && it.versionCode > 0 }
}.getOrNull()

private suspend fun fetchRemoteUpdate(context: Context): RemoteUpdate? =
    withContext(Dispatchers.IO) {
        val cache = File(context.applicationContext.filesDir, RemoteUpdateCache)
        val fresh = runCatching {
            val cacheBustedUrl = "$RemoteUpdateUrl?t=${System.currentTimeMillis()}"
            val connection = (URL(cacheBustedUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 7_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "Biki")
                useCaches = false
            }
            try {
                if (connection.responseCode !in 200..299) error("update.json")
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
        if (fresh != null) {
            parseRemoteUpdate(fresh)?.also {
                runCatching { cache.writeText(fresh) }
            }
        } else {
            runCatching { parseRemoteUpdate(cache.readText()) }.getOrNull()
        }
    }

@Composable
fun RemoteUpdateHost(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var update by remember { mutableStateOf<RemoteUpdate?>(null) }
    var dismissedThisOpen by remember { mutableStateOf(false) }
    var fetching by remember { mutableStateOf(false) }
    val (dismissedId, setDismissedId) = rememberPreference(RemoteUpdateDismissedIdKey, "")

    fun refresh() {
        if (fetching) return
        fetching = true
        scope.launch {
            try {
                fetchRemoteUpdate(context)?.let { update = it }
            } finally {
                fetching = false
            }
        }
    }

    LaunchedEffect(Unit) { refresh() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        dismissedThisOpen = false
        refresh()
    }

    val remote = update ?: return
    val shouldShow = remote.enabled &&
        remote.versionCode > BuildConfig.VERSION_CODE &&
        !dismissedThisOpen &&
        (remote.mandatory || remote.showEveryOpen || dismissedId != remote.id)
    if (!shouldShow) return

    RemoteUpdatePage(
        update = remote,
        onLater = {
            setDismissedId(remote.id)
            dismissedThisOpen = true
        },
        onBackup = {
            dismissedThisOpen = true
            navController.navigate(BackupRoute)
        },
        onLeadDev = {
            dismissedThisOpen = true
            navController.navigate("developer_space?person=0")
        },
    )
}

@Composable
private fun RemoteUpdatePage(
    update: RemoteUpdate,
    onLater: () -> Unit,
    onBackup: () -> Unit,
    onLeadDev: () -> Unit,
) {
    val context = LocalContext.current
    var showWhatsNew by remember(update.id) { mutableStateOf(false) }
    val profile by DeveloperProfileRepository.current.collectAsState()
    LaunchedEffect(Unit) { DeveloperProfileRepository.refresh(context) }

    Dialog(
        onDismissRequest = { if (!update.mandatory) onLater() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !update.mandatory,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.94f)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color(0xFF0B0B0D))
                    .padding(horizontal = 24.dp),
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .align(Alignment.CenterHorizontally)
                        .width(44.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.28f)),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        VersionRing(
                            text = "BIKI ${update.version}",
                            modifier = Modifier.offset(y = (-34).dp),
                            ringColor = Color.White.copy(alpha = 0.08f),
                            textColor = Color.White.copy(alpha = 0.32f),
                        )
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF17171A)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_mochy_mark),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(42.dp),
                            )
                        }
                    }
                    Text(
                        text = "Update app",
                        color = Color.White,
                        fontSize = 42.sp,
                        lineHeight = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1.6).sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Biki | ${update.version}",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )

                    if (showWhatsNew) {
                        Spacer(Modifier.height(26.dp))
                        SectionLabel("What's new in ${update.version}")
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            update.whatsNew.ifEmpty { listOf("A new version of Biki is ready.") }
                                .forEach { item ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFF1C1C1E))
                                            .padding(horizontal = 18.dp, vertical = 15.dp),
                                    ) {
                                        Text(
                                            text = item,
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                        }
                        Spacer(Modifier.height(12.dp))
                        UpdateRow("← Back to update") { showWhatsNew = false }
                    } else {
                        Spacer(Modifier.height(26.dp))
                        SectionLabel("Actions")
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            UpdateRow("Back up my data →", onBackup)
                            UpdateRow("What's new in ${update.version} →") { showWhatsNew = true }
                        }
                        Spacer(Modifier.height(22.dp))
                        SectionLabel("Meet the lead dev")
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF1C1C1E))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = RemoteFocus,
                                    onClick = onLeadDev,
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDEEBF4)),
                            ) {
                                if (profile.avatarUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(profile.avatarUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        placeholder = painterResource(R.drawable.dev_alvi),
                                        error = painterResource(R.drawable.dev_alvi),
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.dev_alvi),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = profile.name,
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = listOf(profile.handle, profile.title)
                                        .filter { it.isNotBlank() }.joinToString(" · "),
                                    color = Color.White.copy(alpha = 0.62f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.10f)),
                            ) {
                                Text("→", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }

                val downloadInteraction = remember { MutableInteractionSource() }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .pressBounce(downloadInteraction, pressedScale = 0.98f)
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .clickable(
                            interactionSource = downloadInteraction,
                            indication = RemoteFocus,
                        ) { context.openUrl(update.downloadUrl) },
                ) {
                    Text(
                        text = "Download Biki ${update.version}",
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                if (!update.mandatory) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = RemoteFocus,
                                onClick = onLater,
                            ),
                    ) {
                        Text(
                            text = "Later",
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.55f),
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
    )
}

@Composable
private fun UpdateRow(text: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .pressBounce(interaction, pressedScale = 0.98f)
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF1C1C1E))
            .clickable(
                interactionSource = interaction,
                indication = RemoteFocus,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp),
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
