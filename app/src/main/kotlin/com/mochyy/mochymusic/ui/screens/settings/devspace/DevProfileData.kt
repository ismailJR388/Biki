// Biki developer profile: one JSON file in the GitHub repo drives the developer
// page in every copy of the app. Editing developer/profile.json on GitHub updates
// everyone's app with no app update. Offline, the last good copy is shown; on a
// first run with no cache, the bundled seed below (identical to profile.json).

package com.mochyy.mochymusic.ui.screens.settings.devspace

import android.content.Context
import com.mochyy.mochymusic.core.updater.DiscordUrl
import com.mochyy.mochymusic.core.updater.GithubOwner
import com.mochyy.mochymusic.core.updater.GithubRepo
import com.mochyy.mochymusic.core.updater.GithubRepoUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class FeaturedSong(
    val title: String,
    val artist: String,
    val query: String,
)

data class DeveloperProfile(
    val name: String,
    val handle: String,
    val title: String,
    val bio: String,
    val avatarUrl: String,
    val discordUrl: String,
    val githubUrl: String,
    val announcement: String,
    val featuredSongs: List<FeaturedSong>,
)

/** bundled fallback, identical to developer/profile.json in the repo */
internal val BundledDeveloperProfile = DeveloperProfile(
    name = "Alvi",
    handle = "@alvi_onto",
    title = "Lead developer of Biki",
    bio = "Hi, I'm Alvi — I made Biki so everyone can listen freely. Thanks for being here.",
    avatarUrl = "https://raw.githubusercontent.com/$GithubOwner/$GithubRepo/main/" +
        "app/src/main/res/drawable-nodpi/dev_alvi.jpg",
    discordUrl = DiscordUrl,
    githubUrl = GithubRepoUrl,
    announcement = "",
    featuredSongs = listOf(
        FeaturedSong("Starboy", "The Weeknd", "The Weeknd Starboy"),
        FeaturedSong("Die For You", "The Weeknd", "The Weeknd Die For You"),
    ),
)

object DeveloperProfileRepository {
    /** the one file Alvi edits; every app reads it from here */
    const val ProfileUrl =
        "https://raw.githubusercontent.com/$GithubOwner/$GithubRepo/main/developer/profile.json"

    private const val CacheFileName = "developer_profile.json"
    private const val CacheTimeFileName = "developer_profile_fetched_at.txt"

    /** a copy younger than this is shown as-is; older copies refresh on page open */
    private const val MaxAgeMs = 60 * 60 * 1000L

    private val profile = MutableStateFlow(BundledDeveloperProfile)
    private val mutex = Mutex()
    @Volatile private var cacheLoaded = false

    val current: StateFlow<DeveloperProfile> = profile.asStateFlow()

    /**
     * Shows the cached copy right away, then refetches when it is older than an
     * hour (or always, when [force]). Any failure keeps the last good copy.
     */
    suspend fun refresh(context: Context, force: Boolean = false) {
        if (!mutex.tryLock()) return
        try {
            val appContext = context.applicationContext
            if (!cacheLoaded) {
                cacheLoaded = true
                readCache(appContext)?.let { profile.value = it }
            }
            if (!force && System.currentTimeMillis() - cacheFetchedAt(appContext) < MaxAgeMs) return
            val fresh = withContext(Dispatchers.IO) {
                runCatching { parse(fetch()) }.getOrNull()
            } ?: return
            profile.value = fresh
            withContext(Dispatchers.IO) {
                runCatching {
                    File(appContext.filesDir, CacheFileName).writeText(serialize(fresh))
                    File(appContext.filesDir, CacheTimeFileName)
                        .writeText(System.currentTimeMillis().toString())
                }
            }
        } finally {
            mutex.unlock()
        }
    }

    private fun fetch(): String {
        val connection = URL(ProfileUrl).openConnection() as HttpURLConnection
        connection.connectTimeout = 8000
        connection.readTimeout = 10000
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("User-Agent", "Biki")
        // raw.githubusercontent caches for a few minutes; ask for the newest copy
        connection.useCaches = false
        try {
            val code = connection.responseCode
            if (code !in 200..299) error("profile.json answered $code")
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun readCache(context: Context): DeveloperProfile? = runCatching {
        val file = File(context.filesDir, CacheFileName)
        if (!file.exists()) null else parse(file.readText())
    }.getOrNull()

    private fun cacheFetchedAt(context: Context): Long = runCatching {
        File(context.filesDir, CacheTimeFileName).readText().trim().toLong()
    }.getOrDefault(0L)

    /**
     * Defensive parse: unknown fields are ignored, missing or blank fields fall
     * back to the bundled seed, links must be https to be kept.
     */
    internal fun parse(json: String): DeveloperProfile {
        val root = JSONObject(json)
        val seed = BundledDeveloperProfile
        fun text(key: String, fallback: String): String =
            root.optString(key).trim().ifBlank { fallback }
        fun link(key: String, fallback: String): String {
            if (!root.has(key)) return fallback
            val value = root.optString(key).trim()
            // an explicitly empty link hides the button; anything non-https is dropped
            return if (value.isEmpty() || value.startsWith("https://")) value else fallback
        }
        val songs = root.optJSONArray("featuredSongs")?.let { array ->
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    val artist = item.optString("artist").trim()
                    val query = item.optString("query").trim()
                        .ifBlank { listOf(artist, title).filter { it.isNotBlank() }.joinToString(" ") }
                    if (title.isNotBlank() && query.isNotBlank()) {
                        add(FeaturedSong(title, artist, query))
                    }
                }
            }
        }
        return DeveloperProfile(
            name = text("name", seed.name),
            handle = text("handle", seed.handle),
            title = text("title", seed.title),
            bio = text("bio", seed.bio),
            avatarUrl = link("avatarUrl", seed.avatarUrl),
            discordUrl = link("discordUrl", seed.discordUrl),
            githubUrl = link("githubUrl", seed.githubUrl),
            announcement = root.optString("announcement").trim(),
            // an explicitly empty list hides the section; a missing one uses the seed
            featuredSongs = songs ?: seed.featuredSongs,
        )
    }

    private fun serialize(profile: DeveloperProfile): String = JSONObject().apply {
        put("name", profile.name)
        put("handle", profile.handle)
        put("title", profile.title)
        put("bio", profile.bio)
        put("avatarUrl", profile.avatarUrl)
        put("discordUrl", profile.discordUrl)
        put("githubUrl", profile.githubUrl)
        put("announcement", profile.announcement)
        put(
            "featuredSongs",
            org.json.JSONArray().apply {
                profile.featuredSongs.forEach { song ->
                    put(
                        JSONObject().apply {
                            put("title", song.title)
                            put("artist", song.artist)
                            put("query", song.query)
                        },
                    )
                }
            },
        )
    }.toString()
}
