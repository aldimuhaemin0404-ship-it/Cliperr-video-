package com.example.data.cloud

import android.content.Context
import com.example.domain.model.BatchExecutionMode
import com.example.domain.model.BatchItemStatus
import com.example.domain.model.BatchQueueConfig
import com.example.domain.model.BatchQueueItem
import com.example.domain.model.TargetPlatform
import com.example.domain.model.VideoFilterPreset
import org.json.JSONArray
import org.json.JSONObject

class BatchQueueLocalStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadConfig(sessionKey: String): BatchQueueConfig {
        val raw = prefs.getString("${KEY_CONFIG_PREFIX}$sessionKey", null) ?: return BatchQueueConfig()
        return runCatching {
            val obj = JSONObject(raw)
            BatchQueueConfig(
                targetPlatform = enumValues<TargetPlatform>()
                    .firstOrNull { it.name == obj.optString("targetPlatform") }
                    ?: TargetPlatform.REELS_TIKTOK,
                videoFilter = enumValues<VideoFilterPreset>()
                    .firstOrNull { it.name == obj.optString("videoFilter") }
                    ?: VideoFilterPreset.NONE,
                includeWatermark = obj.optBoolean("includeWatermark", false),
                autoExportTopClip = obj.optBoolean("autoExportTopClip", true),
                executionMode = enumValues<BatchExecutionMode>()
                    .firstOrNull { it.name == obj.optString("executionMode") }
                    ?: BatchExecutionMode.CLOUD_AI_PIPELINE,
                notifyOnCompletion = obj.optBoolean("notifyOnCompletion", true),
                remoteBackendEndpoint = obj.optString("remoteBackendEndpoint", "")
            )
        }.getOrDefault(BatchQueueConfig())
    }

    fun saveConfig(sessionKey: String, config: BatchQueueConfig) {
        val obj = JSONObject().apply {
            put("targetPlatform", config.targetPlatform.name)
            put("videoFilter", config.videoFilter.name)
            put("includeWatermark", config.includeWatermark)
            put("autoExportTopClip", config.autoExportTopClip)
            put("executionMode", config.executionMode.name)
            put("notifyOnCompletion", config.notifyOnCompletion)
            put("remoteBackendEndpoint", config.remoteBackendEndpoint)
        }
        prefs.edit().putString("${KEY_CONFIG_PREFIX}$sessionKey", obj.toString()).apply()
    }

    fun loadQueue(sessionKey: String): List<BatchQueueItem> {
        val raw = prefs.getString("${KEY_QUEUE_PREFIX}$sessionKey", null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            val list = mutableListOf<BatchQueueItem>()
            for (i in 0 until minOf(array.length(), 100)) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                val sourceUri = obj.optString("sourceUri").takeIf { it.isNotBlank() } ?: continue
                val rawStatus = enumValues<BatchItemStatus>()
                    .firstOrNull { it.name == obj.optString("status") }
                    ?: BatchItemStatus.QUEUED
                val executionMode = enumValues<BatchExecutionMode>()
                    .firstOrNull { it.name == obj.optString("executionMode") }
                    ?: BatchExecutionMode.CLOUD_AI_PIPELINE

                // Normalize interrupted active jobs cleanly on app restart
                val restoredStatus: BatchItemStatus
                val restoredStage: String
                val restoredProgress: Int
                if (rawStatus == BatchItemStatus.UPLOADING_CLOUD ||
                    rawStatus == BatchItemStatus.INSPECTING ||
                    rawStatus == BatchItemStatus.RENDERING ||
                    (rawStatus == BatchItemStatus.ANALYZING && executionMode == BatchExecutionMode.CLOUD_AI_PIPELINE)
                ) {
                    restoredStatus = BatchItemStatus.QUEUED
                    restoredStage = "Siap dilanjutkan di antrean cloud"
                    restoredProgress = 0
                } else {
                    restoredStatus = rawStatus
                    restoredStage = obj.optString("stageDetail", "Menunggu antrean cloud")
                    restoredProgress = obj.optInt("progressPercent", 0).coerceIn(0, 100)
                }

                list += BatchQueueItem(
                    id = id,
                    sourceLabel = obj.optString("sourceLabel", "Video Batch"),
                    sourceUri = sourceUri,
                    isSocialLink = obj.optBoolean("isSocialLink", false),
                    durationMs = obj.optLong("durationMs", 0L).coerceAtLeast(0L),
                    status = restoredStatus,
                    executionMode = executionMode,
                    progressPercent = restoredProgress,
                    stageDetail = restoredStage,
                    targetPlatform = enumValues<TargetPlatform>()
                        .firstOrNull { it.name == obj.optString("targetPlatform") }
                        ?: TargetPlatform.REELS_TIKTOK,
                    videoFilter = enumValues<VideoFilterPreset>()
                        .firstOrNull { it.name == obj.optString("videoFilter") }
                        ?: VideoFilterPreset.NONE,
                    includeWatermark = obj.optBoolean("includeWatermark", false),
                    autoExportTopClip = obj.optBoolean("autoExportTopClip", true),
                    remoteBackendEndpoint = obj.optString("remoteBackendEndpoint").takeIf { it.isNotBlank() },
                    cloudPayloadSummary = obj.optString("cloudPayloadSummary").takeIf { it.isNotBlank() },
                    createdProjectId = obj.optLong("createdProjectId", -1L).takeIf { it > 0L },
                    generatedClipsCount = obj.optInt("generatedClipsCount", 0).coerceAtLeast(0),
                    exportedClipId = obj.optLong("exportedClipId", -1L).takeIf { it > 0L },
                    cloudSynced = obj.optBoolean("cloudSynced", false),
                    notificationSent = obj.optBoolean("notificationSent", false),
                    errorMessage = obj.optString("errorMessage").takeIf { it.isNotBlank() },
                    createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
                    updatedAtMs = obj.optLong("updatedAtMs", System.currentTimeMillis())
                )
            }
            list
        }.getOrDefault(emptyList())
    }

    fun saveQueue(sessionKey: String, items: List<BatchQueueItem>) {
        val array = JSONArray()
        items.take(100).forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("sourceLabel", item.sourceLabel)
                    put("sourceUri", item.sourceUri)
                    put("isSocialLink", item.isSocialLink)
                    put("durationMs", item.durationMs)
                    put("status", item.status.name)
                    put("executionMode", item.executionMode.name)
                    put("progressPercent", item.progressPercent)
                    put("stageDetail", item.stageDetail)
                    put("targetPlatform", item.targetPlatform.name)
                    put("videoFilter", item.videoFilter.name)
                    put("includeWatermark", item.includeWatermark)
                    put("autoExportTopClip", item.autoExportTopClip)
                    put("remoteBackendEndpoint", item.remoteBackendEndpoint ?: "")
                    put("cloudPayloadSummary", item.cloudPayloadSummary ?: "")
                    put("createdProjectId", item.createdProjectId ?: -1L)
                    put("generatedClipsCount", item.generatedClipsCount)
                    put("exportedClipId", item.exportedClipId ?: -1L)
                    put("cloudSynced", item.cloudSynced)
                    put("notificationSent", item.notificationSent)
                    put("errorMessage", item.errorMessage ?: "")
                    put("createdAtMs", item.createdAtMs)
                    put("updatedAtMs", item.updatedAtMs)
                }
            )
        }
        prefs.edit().putString("${KEY_QUEUE_PREFIX}$sessionKey", array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "aldi_cloud_batch_queue"
        private const val KEY_QUEUE_PREFIX = "queue_"
        private const val KEY_CONFIG_PREFIX = "config_"
    }
}
