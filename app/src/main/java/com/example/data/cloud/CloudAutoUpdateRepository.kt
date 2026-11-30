package com.example.data.cloud

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.data.firebase.FirestoreClipRepository
import com.example.data.local.ClipProjectRepository
import com.example.data.network.PopularVideosCatalog
import com.example.data.network.UrlSecurityValidator
import com.example.domain.model.CloudAutoUpdateState
import com.example.domain.model.CloudUpdateStatus
import com.example.domain.model.PopularVideoItem
import com.example.domain.model.SocialSourcePlatform
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class CloudAutoUpdateRepository(
    context: Context,
    private val projectRepository: ClipProjectRepository,
    private val firestoreRepository: FirestoreClipRepository?
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<CloudAutoUpdateState> = _state.asStateFlow()

    init {
        val cachedJson = prefs.getString(KEY_CACHED_VIDEOS_JSON, null)
        if (!cachedJson.isNullOrBlank()) {
            val cachedVideos = parsePopularVideoArray(cachedJson)
            if (cachedVideos.isNotEmpty()) {
                val merged = PopularVideosCatalog.updateCloudCatalog(cachedVideos)
                _state.update { it.copy(cloudCatalogCount = merged.size) }
            }
        }
    }

    private fun loadInitialState(): CloudAutoUpdateState {
        val enabled = prefs.getBoolean(KEY_AUTO_UPDATE_ENABLED, true)
        val version = prefs.getString(KEY_CATALOG_VERSION, DEFAULT_CATALOG_VERSION)
            ?: DEFAULT_CATALOG_VERSION
        val lastSynced = prefs.getLong(KEY_LAST_SYNCED_MS, 0L)
        val releaseNote = prefs.getString(KEY_RELEASE_NOTE, DEFAULT_RELEASE_NOTE)
            ?: DEFAULT_RELEASE_NOTE
        val feedUrl = prefs.getString(KEY_CUSTOM_FEED_URL, "").orEmpty()
        val fromPlay = isInstalledFromPlayStore()

        return CloudAutoUpdateState(
            autoUpdateEnabled = enabled,
            isSyncing = false,
            status = CloudUpdateStatus.UP_TO_DATE,
            catalogVersion = version,
            lastSyncedAtMs = lastSynced,
            cloudCatalogCount = PopularVideosCatalog.items.size,
            latestReleaseNote = releaseNote,
            installedFromPlayStore = fromPlay,
            customFeedUrl = feedUrl,
            statusNote = if (enabled) {
                "Auto-Update Cloud aktif untuk proyek, klip, & katalog video."
            } else {
                "Auto-Update Cloud dijeda. Ketuk sinkronkan kapan saja."
            }
        )
    }

    fun setAutoUpdateEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_UPDATE_ENABLED, enabled).apply()
        _state.update {
            it.copy(
                autoUpdateEnabled = enabled,
                statusNote = if (enabled) {
                    "Auto-Update Cloud aktif: proyek & katalog tersinkron otomatis."
                } else {
                    "Auto-Update Cloud dijeda sementara."
                }
            )
        }
    }

    fun setCustomFeedUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            prefs.edit().remove(KEY_CUSTOM_FEED_URL).apply()
            _state.update {
                it.copy(
                    customFeedUrl = "",
                    statusNote = "URL feed cloud dikembalikan ke katalog bawaan."
                )
            }
            return true
        }
        val validated = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(trimmed)
            ?: return false
        prefs.edit().putString(KEY_CUSTOM_FEED_URL, validated).apply()
        _state.update {
            it.copy(
                customFeedUrl = validated,
                statusNote = "URL feed cloud tersimpan & siap disinkronkan."
            )
        }
        return true
    }

    suspend fun syncFromCloud(forceFeedRefresh: Boolean = false): CloudAutoUpdateState {
        if (_state.value.isSyncing) return _state.value

        _state.update {
            it.copy(
                isSyncing = true,
                status = CloudUpdateStatus.SYNCING,
                statusNote = "Menyinkronkan pembaruan & proyek via Cloud…"
            )
        }

        return withContext(Dispatchers.IO) {
            try {
                var syncedProjects = 0
                var syncedExports = 0

                if (firestoreRepository != null) {
                    val localProjects = projectRepository.allProjects.first()
                    localProjects.forEach { proj ->
                        val segs = projectRepository.getSegmentsForProject(proj.id)
                        val result = firestoreRepository.syncProjectWithSegments(proj, segs)
                        if (result.isSuccess) {
                            syncedProjects++
                        }
                    }

                    val projectMap = localProjects.associateBy { it.id }
                    val localExports = projectRepository.allExportedClips.first()
                    localExports.forEach { exportClip ->
                        val parent = projectMap[exportClip.projectId]
                        val result = firestoreRepository.upsertExportedClip(exportClip, parent)
                        if (result.isSuccess) {
                            syncedExports++
                        }
                    }
                }

                var version = _state.value.catalogVersion
                var releaseNote = _state.value.latestReleaseNote
                var feedApplied = false

                val feedUrl = _state.value.customFeedUrl
                if (feedUrl.isNotBlank() || forceFeedRefresh) {
                    if (feedUrl.isNotBlank()) {
                        val manifest = fetchRemoteCatalogManifest(feedUrl)
                        if (manifest != null) {
                            version = manifest.version.ifBlank { version }
                            releaseNote = manifest.releaseNote.ifBlank { releaseNote }
                            if (manifest.videos.isNotEmpty()) {
                                val merged = PopularVideosCatalog.updateCloudCatalog(manifest.videos)
                                prefs.edit()
                                    .putString(KEY_CACHED_VIDEOS_JSON, serializePopularVideoArray(manifest.videos))
                                    .apply()
                                feedApplied = true
                                _state.update { it.copy(cloudCatalogCount = merged.size) }
                            }
                        }
                    }
                }

                val nowMs = System.currentTimeMillis()
                prefs.edit()
                    .putString(KEY_CATALOG_VERSION, version)
                    .putString(KEY_RELEASE_NOTE, releaseNote)
                    .putLong(KEY_LAST_SYNCED_MS, nowMs)
                    .apply()

                val summaryNote = buildString {
                    append("Cloud sinkron")
                    if (syncedProjects > 0 || syncedExports > 0) {
                        append(" ($syncedProjects proyek, $syncedExports ekspor)")
                    }
                    if (feedApplied) {
                        append(" • Katalog diperbarui")
                    }
                    append(".")
                }

                val finalState = _state.value.copy(
                    isSyncing = false,
                    status = if (feedApplied || syncedProjects > 0) {
                        CloudUpdateStatus.UPDATED
                    } else {
                        CloudUpdateStatus.UP_TO_DATE
                    },
                    catalogVersion = version,
                    lastSyncedAtMs = nowMs,
                    cloudCatalogCount = PopularVideosCatalog.items.size,
                    syncedProjectsCount = syncedProjects,
                    syncedExportsCount = syncedExports,
                    latestReleaseNote = releaseNote,
                    statusNote = summaryNote
                )
                _state.value = finalState
                finalState
            } catch (e: CancellationException) {
                _state.update { it.copy(isSyncing = false, status = CloudUpdateStatus.UP_TO_DATE) }
                throw e
            } catch (_: Exception) {
                val fallback = _state.value.copy(
                    isSyncing = false,
                    status = CloudUpdateStatus.UP_TO_DATE,
                    statusNote = "Mode lokal siap dipakai • Cloud akan sinkron otomatis saat online."
                )
                _state.value = fallback
                fallback
            }
        }
    }

    fun buildPlayStoreIntent(): Intent {
        val pkg = appContext.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val canResolveMarket = marketIntent.resolveActivity(appContext.packageManager) != null
        return if (canResolveMarket) {
            marketIntent
        } else {
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    private fun isInstalledFromPlayStore(): Boolean {
        return runCatching {
            val pm = appContext.packageManager
            val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(appContext.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                pm.getInstallerPackageName(appContext.packageName)
            }
            installer == PLAY_STORE_PACKAGE
        }.getOrDefault(false)
    }

    private fun fetchRemoteCatalogManifest(url: String): RemoteCatalogManifest? {
        val safeUrl = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(url) ?: return null
        return runCatching {
            val request = Request.Builder()
                .url(safeUrl)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string()?.take(512_000) ?: return null
                val json = JSONObject(body)
                val version = json.optString("version", "").trim()
                val releaseNote = json.optString("releaseNote", "").trim()
                val videosJson = json.optJSONArray("videos")?.toString()
                val videos = if (!videosJson.isNullOrBlank()) parsePopularVideoArray(videosJson) else emptyList()
                RemoteCatalogManifest(
                    version = version,
                    releaseNote = releaseNote,
                    videos = videos
                )
            }
        }.getOrNull()
    }

    private fun parsePopularVideoArray(rawJson: String): List<PopularVideoItem> {
        return runCatching {
            val array = JSONArray(rawJson)
            val list = mutableListOf<PopularVideoItem>()
            for (i in 0 until minOf(array.length(), 40)) {
                val obj = array.optJSONObject(i) ?: continue
                val stream = obj.optString("streamUrl", "").trim()
                val safeStream = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(stream) ?: continue
                val platformName = obj.optString("platform", "DIRECT_LINK").uppercase()
                val platform = SocialSourcePlatform.entries.firstOrNull { it.name == platformName }
                    ?: SocialSourcePlatform.DIRECT_LINK
                list += PopularVideoItem(
                    id = obj.optString("id", "cloud_$i"),
                    title = obj.optString("title", "Video Cloud Populer"),
                    author = obj.optString("author", "@CloudCreator"),
                    viewsLabel = obj.optString("viewsLabel", "Cloud • Terbaru"),
                    durationMs = obj.optLong("durationMs", 30_000L).coerceIn(1_000L, 3_600_000L),
                    width = obj.optInt("width", 1280).coerceIn(144, 3840),
                    height = obj.optInt("height", 720).coerceIn(144, 3840),
                    platform = platform,
                    streamUrl = safeStream,
                    thumbnailUrl = obj.optString("thumbnailUrl", "")
                )
            }
            list
        }.getOrDefault(emptyList())
    }

    private fun serializePopularVideoArray(items: List<PopularVideoItem>): String {
        val array = JSONArray()
        items.take(40).forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("author", item.author)
                    put("viewsLabel", item.viewsLabel)
                    put("durationMs", item.durationMs)
                    put("width", item.width)
                    put("height", item.height)
                    put("platform", item.platform.name)
                    put("streamUrl", item.streamUrl)
                    put("thumbnailUrl", item.thumbnailUrl)
                }
            )
        }
        return array.toString()
    }

    private data class RemoteCatalogManifest(
        val version: String,
        val releaseNote: String,
        val videos: List<PopularVideoItem>
    )

    companion object {
        private const val PREFS_NAME = "aldi_cloud_auto_update"
        private const val KEY_AUTO_UPDATE_ENABLED = "auto_update_enabled"
        private const val KEY_CATALOG_VERSION = "catalog_version"
        private const val KEY_LAST_SYNCED_MS = "last_synced_ms"
        private const val KEY_RELEASE_NOTE = "release_note"
        private const val KEY_CUSTOM_FEED_URL = "custom_feed_url"
        private const val KEY_CACHED_VIDEOS_JSON = "cached_videos_json"
        private const val PLAY_STORE_PACKAGE = "com.android.vending"
        private const val DEFAULT_CATALOG_VERSION = "2026.11.29"
        private const val DEFAULT_RELEASE_NOTE =
            "Simpan langsung ke Galeri HP, katalog video populer live, & sinkronisasi Cloud otomatis."
    }
}
