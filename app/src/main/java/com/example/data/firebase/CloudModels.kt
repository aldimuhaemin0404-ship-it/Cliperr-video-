package com.example.data.firebase

import androidx.annotation.Keep
import com.example.domain.model.AspectRatioPreset
import com.example.domain.model.BatchExecutionMode
import com.example.domain.model.BatchItemStatus
import com.example.domain.model.BatchQueueItem
import com.example.domain.model.CaptionTone
import com.example.domain.model.ClipProject
import com.example.domain.model.ClipSegment
import com.example.domain.model.ExportContainerFormat
import com.example.domain.model.ExportQuality
import com.example.domain.model.ExportedClip
import com.example.domain.model.HookOverlayStyle
import com.example.domain.model.SubtitlePosition
import com.example.domain.model.TargetPlatform
import com.example.domain.model.VideoFilterPreset
import com.example.domain.model.VideoTransitionStyle
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

inline fun <reified T : Enum<T>> safeEnumValueOf(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudClipProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localProjectId: Long = 0L,
    val title: String = "",
    val sourceUri: String = "",
    val durationMs: Long = 0L,
    val width: Long = 0L,
    val height: Long = 0L,
    val targetPlatform: String = TargetPlatform.REELS_TIKTOK.name,
    val focusTopic: String = "",
    val sourcePlatformName: String? = null,
    val authorName: String? = null,
    val thumbnailUrl: String? = null,
    val hasPlayableStream: Boolean = true,
    val placeholderAi: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toDomain(): ClipProject = ClipProject(
        id = localProjectId,
        title = title,
        sourceUri = sourceUri,
        durationMs = durationMs,
        width = width.toInt(),
        height = height.toInt(),
        targetPlatform = safeEnumValueOf(targetPlatform, TargetPlatform.REELS_TIKTOK),
        focusTopic = focusTopic,
        sourcePlatformName = sourcePlatformName,
        authorName = authorName,
        thumbnailUrl = thumbnailUrl,
        hasPlayableStream = hasPlayableStream,
        isPlaceholderAi = placeholderAi,
        createdAtMs = (createdAt?.seconds ?: 0L) * 1000L
    )
}

@Keep
@IgnoreExtraProperties
data class CloudClipSegment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val projectCloudId: String = "",
    val localProjectId: Long = 0L,
    val localSegmentId: Long = 0L,
    val title: String = "",
    val hookLine: String = "",
    val viralScore: Long = 90L,
    val rationale: String = "",
    val captionText: String = "",
    val hashtags: String = "",
    val startMs: Long = 0L,
    val endMs: Long = 0L,
    val aspectRatio: String = AspectRatioPreset.VERTICAL_9_16.name,
    val tone: String = CaptionTone.ENERGETIC.name,
    val videoFilter: String = VideoFilterPreset.NONE.name,
    val brightness: Double = 0.0,
    val showSubtitles: Boolean = true,
    val showIntroHook: Boolean = true,
    val hookDurationMs: Long = 3_000L,
    val hookOverlayStyle: String = HookOverlayStyle.NEON_BADGE.name,
    val transitionStyle: String = VideoTransitionStyle.FADE.name,
    val transitionDurationMs: Long = 600L,
    val includeAudio: Boolean = true,
    val selectedMusicTrackId: String? = null,
    val selectedMusicTitle: String? = null,
    val selectedMusicUrl: String? = null,
    val musicVolume: Double = 0.35,
    val audioMoodLabel: String? = null,
    val audioBpm: Long? = null,
    val exportQuality: String = ExportQuality.HD_1080P.name,
    val includeWatermark: Boolean = false,
    val favorite: Boolean = false,
    val subtitleTextColorHex: String = "#FFFFFF",
    val subtitleBgColorHex: String = "#0B0E14",
    val subtitleBgAlpha: Double = 0.82,
    val subtitlePosition: String = SubtitlePosition.BOTTOM.name,
    val containerFormat: String = ExportContainerFormat.MP4.name,
    val placeholderAi: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toDomain(): ClipSegment = ClipSegment(
        id = localSegmentId,
        projectId = localProjectId,
        title = title,
        hookLine = hookLine,
        viralScore = viralScore.toInt().coerceIn(0, 100),
        rationale = rationale,
        captionText = captionText,
        hashtags = hashtags,
        startMs = startMs,
        endMs = endMs,
        aspectRatio = safeEnumValueOf(aspectRatio, AspectRatioPreset.VERTICAL_9_16),
        tone = safeEnumValueOf(tone, CaptionTone.ENERGETIC),
        videoFilter = safeEnumValueOf(videoFilter, VideoFilterPreset.NONE),
        brightness = brightness.toFloat().coerceIn(-0.5f, 0.5f),
        showSubtitles = showSubtitles,
        showIntroHook = showIntroHook,
        hookDurationMs = hookDurationMs.coerceIn(500L, 10_000L),
        hookOverlayStyle = safeEnumValueOf(hookOverlayStyle, HookOverlayStyle.NEON_BADGE),
        transitionStyle = safeEnumValueOf(transitionStyle, VideoTransitionStyle.FADE),
        transitionDurationMs = transitionDurationMs.coerceIn(100L, 3_000L),
        includeAudio = includeAudio,
        selectedMusicTrackId = selectedMusicTrackId,
        selectedMusicTitle = selectedMusicTitle,
        selectedMusicUrl = selectedMusicUrl,
        musicVolume = musicVolume.toFloat().coerceIn(0.05f, 1.0f),
        audioMoodLabel = audioMoodLabel,
        audioBpm = audioBpm?.toInt(),
        exportQuality = safeEnumValueOf(exportQuality, ExportQuality.HD_1080P),
        includeWatermark = includeWatermark,
        isFavorite = favorite,
        subtitleTextColorHex = subtitleTextColorHex.ifBlank { "#FFFFFF" },
        subtitleBgColorHex = subtitleBgColorHex.ifBlank { "#0B0E14" },
        subtitleBgAlpha = subtitleBgAlpha.toFloat().coerceIn(0f, 1f),
        subtitlePosition = safeEnumValueOf(subtitlePosition, SubtitlePosition.BOTTOM),
        containerFormat = safeEnumValueOf(containerFormat, ExportContainerFormat.MP4),
        isPlaceholderAi = placeholderAi
    )
}

@Keep
@IgnoreExtraProperties
data class CloudExportedClip(
    @DocumentId val id: String = "",
    val userId: String = "",
    val projectCloudId: String = "",
    val localExportId: Long = 0L,
    val localProjectId: Long = 0L,
    val localSegmentId: Long = 0L,
    val title: String = "",
    val filePath: String = "",
    val durationMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val aspectRatio: String = AspectRatioPreset.VERTICAL_9_16.name,
    val galleryUri: String? = null,
    val containerFormat: String = ExportContainerFormat.MP4.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toDomain(): ExportedClip = ExportedClip(
        id = localExportId,
        projectId = localProjectId,
        segmentId = localSegmentId,
        title = title,
        filePath = filePath,
        durationMs = durationMs,
        fileSizeBytes = fileSizeBytes,
        aspectRatio = safeEnumValueOf(aspectRatio, AspectRatioPreset.VERTICAL_9_16),
        galleryUri = galleryUri,
        containerFormat = safeEnumValueOf(containerFormat, ExportContainerFormat.MP4),
        exportedAtMs = (createdAt?.seconds ?: 0L) * 1000L
    )
}

@Keep
@IgnoreExtraProperties
data class CloudBatchJob(
    @DocumentId val id: String = "",
    val userId: String = "",
    val jobId: String = "",
    val sourceLabel: String = "",
    val sourceUri: String = "",
    val socialLink: Boolean = false,
    val durationMs: Long = 0L,
    val status: String = BatchItemStatus.QUEUED.name,
    val executionMode: String = BatchExecutionMode.CLOUD_AI_PIPELINE.name,
    val progressPercent: Long = 0L,
    val stageDetail: String = "",
    val targetPlatform: String = TargetPlatform.REELS_TIKTOK.name,
    val videoFilter: String = VideoFilterPreset.NONE.name,
    val includeWatermark: Boolean = false,
    val autoExportTopClip: Boolean = true,
    val remoteBackendEndpoint: String? = null,
    val cloudPayloadSummary: String? = null,
    val createdProjectId: Long? = null,
    val generatedClipsCount: Long = 0L,
    val exportedClipId: Long? = null,
    val notificationSent: Boolean = false,
    val errorMessage: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toDomain(): BatchQueueItem = BatchQueueItem(
        id = jobId.ifBlank { id },
        sourceLabel = sourceLabel.ifBlank { "Video Cloud" },
        sourceUri = sourceUri,
        isSocialLink = socialLink,
        durationMs = durationMs.coerceAtLeast(0L),
        status = safeEnumValueOf(status, BatchItemStatus.QUEUED),
        executionMode = safeEnumValueOf(executionMode, BatchExecutionMode.CLOUD_AI_PIPELINE),
        progressPercent = progressPercent.toInt().coerceIn(0, 100),
        stageDetail = stageDetail.ifBlank { "Tersinkron dari Cloud Firestore" },
        targetPlatform = safeEnumValueOf(targetPlatform, TargetPlatform.REELS_TIKTOK),
        videoFilter = safeEnumValueOf(videoFilter, VideoFilterPreset.NONE),
        includeWatermark = includeWatermark,
        autoExportTopClip = autoExportTopClip,
        remoteBackendEndpoint = remoteBackendEndpoint,
        cloudPayloadSummary = cloudPayloadSummary,
        createdProjectId = createdProjectId?.takeIf { it > 0L },
        generatedClipsCount = generatedClipsCount.toInt().coerceIn(0, 50),
        exportedClipId = exportedClipId?.takeIf { it > 0L },
        cloudSynced = true,
        notificationSent = notificationSent,
        errorMessage = errorMessage?.takeIf { it.isNotBlank() },
        createdAtMs = (createdAt?.seconds ?: 0L) * 1000L,
        updatedAtMs = (updatedAt?.seconds ?: createdAt?.seconds ?: 0L) * 1000L
    )
}

private fun sanitizeCloudUriOrNull(raw: String?): String? {
    val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val lower = trimmed.lowercase()
    val allowed = lower.startsWith("https://") ||
        lower.startsWith("http://") ||
        lower.startsWith("content://") ||
        lower.startsWith("synth://") ||
        lower.startsWith("local://")
    return if (allowed) trimmed.take(1000) else null
}

private fun sanitizeProjectSourceUri(raw: String): String {
    return sanitizeCloudUriOrNull(raw) ?: "local://video"
}

private fun sanitizeGalleryUriOrNull(raw: String?): String? {
    val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() && !it.contains("..") } ?: return null
    val lower = trimmed.lowercase()
    val allowed = lower.startsWith("https://") ||
        lower.startsWith("http://") ||
        lower.startsWith("content://") ||
        lower.startsWith("file://")
    return if (allowed) trimmed.take(1000) else null
}

internal fun ClipProject.toFirestoreCreateMap(userId: String): Map<String, Any> =
    mapOf<String, Any?>(
        "userId" to userId,
        "localProjectId" to id.coerceAtLeast(0L),
        "title" to title.trim().ifEmpty { "Proyek Klip" }.take(200),
        "sourceUri" to sanitizeProjectSourceUri(sourceUri),
        "durationMs" to durationMs.coerceIn(0L, 86_400_000L),
        "width" to width.toLong().coerceIn(0L, 16_384L),
        "height" to height.toLong().coerceIn(0L, 16_384L),
        "targetPlatform" to targetPlatform.name,
        "focusTopic" to focusTopic.take(200),
        "sourcePlatformName" to sourcePlatformName?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
        "authorName" to authorName?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
        "thumbnailUrl" to sanitizeCloudUriOrNull(thumbnailUrl),
        "hasPlayableStream" to hasPlayableStream,
        "placeholderAi" to isPlaceholderAi,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

internal fun ClipProject.toFirestoreUpdateMap(): Map<String, Any> =
    mapOf<String, Any?>(
        "title" to title.trim().ifEmpty { "Proyek Klip" }.take(200),
        "sourceUri" to sanitizeProjectSourceUri(sourceUri),
        "durationMs" to durationMs.coerceIn(0L, 86_400_000L),
        "width" to width.toLong().coerceIn(0L, 16_384L),
        "height" to height.toLong().coerceIn(0L, 16_384L),
        "targetPlatform" to targetPlatform.name,
        "focusTopic" to focusTopic.take(200),
        "sourcePlatformName" to sourcePlatformName?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
        "authorName" to authorName?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
        "thumbnailUrl" to sanitizeCloudUriOrNull(thumbnailUrl),
        "hasPlayableStream" to hasPlayableStream,
        "placeholderAi" to isPlaceholderAi,
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

internal fun ClipSegment.toFirestoreCreateMap(
    userId: String,
    projectCloudId: String
): Map<String, Any> {
    val safeStart = startMs.coerceIn(0L, 86_399_000L)
    val safeEnd = endMs.coerceIn(safeStart + 1L, 86_400_000L)
    return mapOf<String, Any?>(
        "userId" to userId,
        "projectCloudId" to projectCloudId,
        "localProjectId" to projectId.coerceAtLeast(0L),
        "localSegmentId" to id.coerceAtLeast(0L),
        "title" to title.trim().ifEmpty { "Klip Sorotan" }.take(200),
        "hookLine" to hookLine.take(300),
        "viralScore" to viralScore.toLong().coerceIn(0L, 100L),
        "rationale" to rationale.take(800),
        "captionText" to captionText.take(1500),
        "hashtags" to hashtags.take(400),
        "startMs" to safeStart,
        "endMs" to safeEnd,
        "aspectRatio" to aspectRatio.name,
        "tone" to tone.name,
        "videoFilter" to videoFilter.name,
        "brightness" to brightness.toDouble().coerceIn(-1.0, 1.0),
        "showSubtitles" to showSubtitles,
        "showIntroHook" to showIntroHook,
        "hookDurationMs" to hookDurationMs.coerceIn(500L, 10_000L),
        "hookOverlayStyle" to hookOverlayStyle.name,
        "transitionStyle" to transitionStyle.name,
        "transitionDurationMs" to transitionDurationMs.coerceIn(100L, 3_000L),
        "includeAudio" to includeAudio,
        "selectedMusicTrackId" to selectedMusicTrackId?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
        "selectedMusicTitle" to selectedMusicTitle?.trim()?.takeIf { it.isNotEmpty() }?.take(200),
        "selectedMusicUrl" to sanitizeCloudUriOrNull(selectedMusicUrl),
        "musicVolume" to musicVolume.toDouble().coerceIn(0.0, 1.0),
        "audioMoodLabel" to audioMoodLabel?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
        "audioBpm" to audioBpm?.toLong()?.coerceIn(30L, 300L),
        "exportQuality" to exportQuality.name,
        "includeWatermark" to includeWatermark,
        "favorite" to isFavorite,
        "subtitleTextColorHex" to subtitleTextColorHex.take(16),
        "subtitleBgColorHex" to subtitleBgColorHex.take(16),
        "subtitleBgAlpha" to subtitleBgAlpha.toDouble().coerceIn(0.0, 1.0),
        "subtitlePosition" to subtitlePosition.name,
        "containerFormat" to containerFormat.name,
        "placeholderAi" to isPlaceholderAi,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

internal fun ClipSegment.toFirestoreUpdateMap(): Map<String, Any> {
    val safeStart = startMs.coerceIn(0L, 86_399_000L)
    val safeEnd = endMs.coerceIn(safeStart + 1L, 86_400_000L)
    return mapOf<String, Any?>(
        "title" to title.trim().ifEmpty { "Klip Sorotan" }.take(200),
        "hookLine" to hookLine.take(300),
        "viralScore" to viralScore.toLong().coerceIn(0L, 100L),
        "rationale" to rationale.take(800),
        "captionText" to captionText.take(1500),
        "hashtags" to hashtags.take(400),
        "startMs" to safeStart,
        "endMs" to safeEnd,
        "aspectRatio" to aspectRatio.name,
        "tone" to tone.name,
        "videoFilter" to videoFilter.name,
        "brightness" to brightness.toDouble().coerceIn(-1.0, 1.0),
        "showSubtitles" to showSubtitles,
        "showIntroHook" to showIntroHook,
        "hookDurationMs" to hookDurationMs.coerceIn(500L, 10_000L),
        "hookOverlayStyle" to hookOverlayStyle.name,
        "transitionStyle" to transitionStyle.name,
        "transitionDurationMs" to transitionDurationMs.coerceIn(100L, 3_000L),
        "includeAudio" to includeAudio,
        "selectedMusicTrackId" to selectedMusicTrackId?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
        "selectedMusicTitle" to selectedMusicTitle?.trim()?.takeIf { it.isNotEmpty() }?.take(200),
        "selectedMusicUrl" to sanitizeCloudUriOrNull(selectedMusicUrl),
        "musicVolume" to musicVolume.toDouble().coerceIn(0.0, 1.0),
        "audioMoodLabel" to audioMoodLabel?.trim()?.takeIf { it.isNotEmpty() }?.take(80),
        "audioBpm" to audioBpm?.toLong()?.coerceIn(30L, 300L),
        "exportQuality" to exportQuality.name,
        "includeWatermark" to includeWatermark,
        "favorite" to isFavorite,
        "subtitleTextColorHex" to subtitleTextColorHex.take(16),
        "subtitleBgColorHex" to subtitleBgColorHex.take(16),
        "subtitleBgAlpha" to subtitleBgAlpha.toDouble().coerceIn(0.0, 1.0),
        "subtitlePosition" to subtitlePosition.name,
        "containerFormat" to containerFormat.name,
        "placeholderAi" to isPlaceholderAi,
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

internal fun ExportedClip.toFirestoreCreateMap(
    userId: String,
    projectCloudId: String
): Map<String, Any> =
    mapOf<String, Any?>(
        "userId" to userId,
        "projectCloudId" to projectCloudId,
        "localExportId" to id.coerceAtLeast(0L),
        "localProjectId" to projectId.coerceAtLeast(0L),
        "localSegmentId" to segmentId.coerceAtLeast(0L),
        "title" to title.trim().ifEmpty { "Klip Ekspor" }.take(200),
        "filePath" to filePath.trim().replace("..", "_").ifEmpty { "exports/clip.mp4" }.take(1000),
        "durationMs" to durationMs.coerceIn(0L, 86_400_000L),
        "fileSizeBytes" to fileSizeBytes.coerceAtLeast(0L),
        "aspectRatio" to aspectRatio.name,
        "galleryUri" to sanitizeGalleryUriOrNull(galleryUri),
        "containerFormat" to containerFormat.name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

internal fun ExportedClip.toFirestoreUpdateMap(): Map<String, Any> =
    mapOf<String, Any?>(
        "title" to title.trim().ifEmpty { "Klip Ekspor" }.take(200),
        "filePath" to filePath.trim().replace("..", "_").ifEmpty { "exports/clip.mp4" }.take(1000),
        "durationMs" to durationMs.coerceIn(0L, 86_400_000L),
        "fileSizeBytes" to fileSizeBytes.coerceAtLeast(0L),
        "aspectRatio" to aspectRatio.name,
        "galleryUri" to sanitizeGalleryUriOrNull(galleryUri),
        "containerFormat" to containerFormat.name,
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

internal fun sanitizeSafeBatchId(rawId: String): String =
    rawId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        .take(120)
        .ifBlank { "job_${System.currentTimeMillis()}" }

internal fun BatchQueueItem.toFirestoreCreateMap(userId: String): Map<String, Any> {
    val safeJobId = sanitizeSafeBatchId(id)
    val safeEndpoint = sanitizeCloudUriOrNull(remoteBackendEndpoint)
        ?.takeIf { it.lowercase().startsWith("https://") }
        ?.take(500)
    return mapOf<String, Any?>(
        "userId" to userId,
        "jobId" to safeJobId,
        "sourceLabel" to sourceLabel.trim().ifEmpty { "Video Batch" }.take(200),
        "sourceUri" to sanitizeProjectSourceUri(sourceUri),
        "socialLink" to isSocialLink,
        "durationMs" to durationMs.coerceIn(0L, 86_400_000L),
        "status" to status.name,
        "executionMode" to executionMode.name,
        "progressPercent" to progressPercent.toLong().coerceIn(0L, 100L),
        "stageDetail" to stageDetail.trim().take(300),
        "targetPlatform" to targetPlatform.name,
        "videoFilter" to videoFilter.name,
        "includeWatermark" to includeWatermark,
        "autoExportTopClip" to autoExportTopClip,
        "remoteBackendEndpoint" to safeEndpoint,
        "cloudPayloadSummary" to cloudPayloadSummary?.trim()?.takeIf { it.isNotEmpty() }?.take(1500),
        "createdProjectId" to createdProjectId?.takeIf { it >= 0L },
        "generatedClipsCount" to generatedClipsCount.toLong().coerceIn(0L, 50L),
        "exportedClipId" to exportedClipId?.takeIf { it >= 0L },
        "notificationSent" to notificationSent,
        "errorMessage" to errorMessage?.trim()?.takeIf { it.isNotEmpty() }?.take(300),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

internal fun BatchQueueItem.toFirestoreUpdateMap(): Map<String, Any> {
    val safeEndpoint = sanitizeCloudUriOrNull(remoteBackendEndpoint)
        ?.takeIf { it.lowercase().startsWith("https://") }
        ?.take(500)
    return mapOf<String, Any?>(
        "sourceLabel" to sourceLabel.trim().ifEmpty { "Video Batch" }.take(200),
        "durationMs" to durationMs.coerceIn(0L, 86_400_000L),
        "status" to status.name,
        "executionMode" to executionMode.name,
        "progressPercent" to progressPercent.toLong().coerceIn(0L, 100L),
        "stageDetail" to stageDetail.trim().take(300),
        "remoteBackendEndpoint" to safeEndpoint,
        "cloudPayloadSummary" to cloudPayloadSummary?.trim()?.takeIf { it.isNotEmpty() }?.take(1500),
        "createdProjectId" to createdProjectId?.takeIf { it >= 0L },
        "generatedClipsCount" to generatedClipsCount.toLong().coerceIn(0L, 50L),
        "exportedClipId" to exportedClipId?.takeIf { it >= 0L },
        "notificationSent" to notificationSent,
        "errorMessage" to errorMessage?.trim()?.takeIf { it.isNotEmpty() }?.take(300),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

internal fun BatchQueueItem.toFirestoreRetryUpdateMap(): Map<String, Any> {
    val safeEndpoint = sanitizeCloudUriOrNull(remoteBackendEndpoint)
        ?.takeIf { it.lowercase().startsWith("https://") }
        ?.take(500)
    return mapOf<String, Any?>(
        "status" to BatchItemStatus.QUEUED.name,
        "executionMode" to executionMode.name,
        "progressPercent" to 0L,
        "stageDetail" to stageDetail.trim().ifEmpty { "Siap diproses ulang di cloud" }.take(300),
        "remoteBackendEndpoint" to safeEndpoint,
        "notificationSent" to false,
        "errorMessage" to "",
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}
