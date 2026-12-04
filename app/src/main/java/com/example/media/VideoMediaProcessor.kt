package com.example.media

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import android.util.LruCache
import androidx.annotation.OptIn
import androidx.core.content.FileProvider
import androidx.media3.common.C
import androidx.media3.common.Effect
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.Metadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.ChannelMixingAudioProcessor
import androidx.media3.common.audio.ChannelMixingMatrix
import androidx.media3.common.util.Clock
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.muxer.MuxerException
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultDecoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExoPlayerAssetLoader
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Muxer
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.example.data.network.UrlSecurityValidator
import com.example.domain.model.AspectRatioPreset
import com.example.domain.model.ClipSegment
import com.example.domain.model.ExportContainerFormat
import com.example.domain.model.ExportQuality
import com.example.domain.model.ExportedClip
import com.example.domain.model.HookOverlayStyle
import com.example.domain.model.SubtitlePosition
import com.example.domain.model.VideoFilterPreset
import com.example.domain.model.VideoMetadata
import com.example.domain.model.VideoTransitionStyle
import com.google.common.collect.ImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.coroutines.coroutineContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class LocalSceneHighlight(
    val startMs: Long,
    val endMs: Long,
    val score: Float
)

data class LocalSceneDetectionResult(
    val highlights: List<LocalSceneHighlight>,
    val usedCenterFallback: Boolean
)

enum class RemoteStreamProbeStatus {
    PLAYABLE,
    UNPLAYABLE_REJECTED,
    NETWORK_UNAVAILABLE
}

class VideoMediaProcessor(private val context: Context) {

    private val thumbnailCache = object : LruCache<String, List<Bitmap>>(12) {}

    private val sourceDownloadClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .dns(UrlSecurityValidator.safeDns)
            .addInterceptor(UrlSecurityValidator.safeApplicationInterceptor)
            .addNetworkInterceptor(UrlSecurityValidator.safeNetworkInterceptor)
            .build()
    }

    fun isLocalMediaUriReadable(uri: Uri): Boolean {
        val scheme = uri.scheme?.lowercase()
        return when (scheme) {
            "file" -> {
                val path = uri.path
                !path.isNullOrBlank() && runCatching {
                    val f = File(path)
                    f.exists() && f.canRead() && f.length() > 0L
                }.getOrDefault(false)
            }
            "android.resource" -> {
                runCatching {
                    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
                }.getOrDefault(false) || runCatching {
                    context.contentResolver.openInputStream(uri)?.use { true } ?: false
                }.getOrDefault(false)
            }
            "content" -> {
                runCatching {
                    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                        afd.length != 0L
                    } ?: false
                }.getOrDefault(false) || runCatching {
                    context.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false
                }.getOrDefault(false) || runCatching {
                    context.contentResolver.openInputStream(uri)?.use { true } ?: false
                }.getOrDefault(false)
            }
            else -> false
        }
    }

    fun isPlayableUriAccessible(uriString: String?): Boolean {
        if (uriString.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase()
        return if (scheme == "http" || scheme == "https") {
            UrlSecurityValidator.isSafeExternalHttpUrl(uriString)
        } else {
            isLocalMediaUriReadable(uri)
        }
    }

    fun isDefinitelyStaleLocalUri(uriString: String?): Boolean {
        if (uriString.isNullOrBlank()) return true
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return true
        val scheme = uri.scheme?.lowercase()
        if (scheme == "http" || scheme == "https") {
            return !UrlSecurityValidator.isSafeExternalHttpUrl(uriString)
        }
        if (scheme == "file") {
            return !isLocalMediaUriReadable(uri)
        }
        if (scheme == "content") {
            return try {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.close()
                false
            } catch (_: SecurityException) {
                true
            } catch (_: Throwable) {
                false
            }
        }
        return false
    }

    suspend fun probeRemoteStreamStatus(uriString: String): RemoteStreamProbeStatus = withContext(Dispatchers.IO) {
        val safeUrl = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(uriString)
            ?: return@withContext RemoteStreamProbeStatus.UNPLAYABLE_REJECTED
        runCatching {
            val request = Request.Builder()
                .url(safeUrl)
                .get()
                .header("Range", "bytes=0-1023")
                .header("Accept", "*/*")
                .header("Accept-Encoding", "identity")
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                )
                .build()
            sourceDownloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@use RemoteStreamProbeStatus.UNPLAYABLE_REJECTED
                }
                val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.ROOT)
                if (contentType.contains("text/html") ||
                    contentType.contains("application/xhtml") ||
                    contentType.contains("application/json") ||
                    contentType.contains("text/plain")
                ) {
                    return@use RemoteStreamProbeStatus.UNPLAYABLE_REJECTED
                }
                val previewBytes = ByteArray(256)
                val read = response.body?.byteStream()?.read(previewBytes) ?: 0
                val previewText = if (read > 0) {
                    String(previewBytes, 0, read, Charsets.UTF_8).trimStart().lowercase(Locale.ROOT)
                } else {
                    ""
                }
                if (previewText.startsWith("<!doctype") ||
                    previewText.startsWith("<html") ||
                    previewText.startsWith("{")
                ) {
                    RemoteStreamProbeStatus.UNPLAYABLE_REJECTED
                } else {
                    RemoteStreamProbeStatus.PLAYABLE
                }
            }
        }.getOrElse {
            RemoteStreamProbeStatus.NETWORK_UNAVAILABLE
        }
    }

    suspend fun resolveDurableLocalUri(uri: Uri): Uri = withContext(Dispatchers.IO) {
        val scheme = uri.scheme?.lowercase()
        if (scheme == "file" || scheme == "android.resource") return@withContext uri
        if (scheme != "content") return@withContext uri

        val persistableGranted = runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            true
        }.getOrDefault(false)

        val authority = uri.authority.orEmpty().lowercase()
        val isTempPickerUri = authority.contains("picker") || authority.contains("photopicker")
        if (persistableGranted && !isTempPickerUri && isLocalMediaUriReadable(uri)) {
            return@withContext uri
        }

        val reportedSize = queryOpenableSize(context.contentResolver, uri)
        val maxImportBytes = 450L * 1024L * 1024L
        if (reportedSize != null && reportedSize > maxImportBytes) {
            return@withContext uri
        }

        val importsDir = File(context.filesDir, "imports").apply {
            if (!exists()) mkdirs()
        }.canonicalFile
        pruneDirectoryBySize(importsDir, maxTotalBytes = 600L * 1024L * 1024L)

        val rawName = queryDisplayName(context.contentResolver, uri) ?: "video_${System.currentTimeMillis()}.mp4"
        val safeName = rawName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_").take(48).ifBlank { "video.mp4" }
        val ext = if (safeName.contains('.')) "" else ".mp4"
        val destFile = File(importsDir, "${System.currentTimeMillis()}_${safeName}$ext").canonicalFile
        if (!destFile.path.startsWith(importsDir.path + File.separator)) {
            return@withContext uri
        }

        val copied = runCatching {
            val openedStream = context.contentResolver.openInputStream(uri)
                ?: context.contentResolver.openAssetFileDescriptor(uri, "r")?.createInputStream()
            openedStream?.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > maxImportBytes) {
                            throw IllegalStateException("File video melebihi batas impor.")
                        }
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            }
            destFile.exists() && destFile.length() > 128L
        }.getOrDefault(false)

        if (copied) {
            Uri.fromFile(destFile)
        } else {
            runCatching { if (destFile.exists()) destFile.delete() }
            uri
        }
    }

    suspend fun saveRawSourceDirectlyToGallery(
        sourceUri: Uri,
        segment: ClipSegment,
        onProgress: (Int) -> Unit = {}
    ): ExportedClip? = withContext(Dispatchers.IO) {
        onProgress(15)
        val localSourceUri = when (sourceUri.scheme?.lowercase()) {
            "http", "https" -> downloadRemoteVideoForExport(sourceUri) ?: return@withContext null
            else -> resolveDurableLocalUri(sourceUri)
        }
        onProgress(55)

        val clipsDir = File(context.filesDir, "clips").apply {
            if (!exists()) mkdirs()
        }
        val safeTitle = segment.title
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(28)
            .ifBlank { "clip" }
        val outputFile = File(clipsDir, "${safeTitle}_${System.currentTimeMillis()}.mp4")

        val copied = runCatching {
            val scheme = localSourceUri.scheme?.lowercase()
            if (scheme == "file" && !localSourceUri.path.isNullOrBlank()) {
                File(localSourceUri.path!!).inputStream().use { input ->
                    FileOutputStream(outputFile).use { output ->
                        input.copyTo(output)
                    }
                }
            } else {
                context.contentResolver.openInputStream(localSourceUri)?.use { input ->
                    FileOutputStream(outputFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }
            outputFile.exists() && outputFile.length() > 4096L
        }.getOrDefault(false)

        if (!copied) {
            runCatching { if (outputFile.exists()) outputFile.delete() }
            return@withContext null
        }

        val retriever = MediaMetadataRetriever()
        val verifiedVideo = runCatching {
            retriever.setDataSource(outputFile.absolutePath)
            val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
            val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            (hasVideo == "yes" || dur > 0L) to dur
        }.getOrNull()
        runCatching { retriever.release() }

        if (verifiedVideo == null || !verifiedVideo.first) {
            runCatching { if (outputFile.exists()) outputFile.delete() }
            return@withContext null
        }

        val effectiveDurationMs = verifiedVideo.second.takeIf { it > 0L } ?: segment.durationMs
        onProgress(85)
        val galleryUri = saveFileToGallery(outputFile, effectiveDurationMs)
            ?: return@withContext null
        onProgress(100)

        ExportedClip(
            projectId = segment.projectId,
            segmentId = segment.id,
            title = segment.title,
            filePath = outputFile.absolutePath,
            durationMs = effectiveDurationMs,
            fileSizeBytes = outputFile.length(),
            aspectRatio = segment.aspectRatio,
            galleryUri = galleryUri.toString(),
            exportedAtMs = System.currentTimeMillis()
        )
    }

    private suspend fun downloadRemoteVideoForExport(uri: Uri): Uri? = withContext(Dispatchers.IO) {
        val safeUrl = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(uri.toString())
            ?: return@withContext null
        val cacheDir = File(context.cacheDir, "export_sources").apply {
            if (!exists()) mkdirs()
        }.canonicalFile
        pruneDirectoryBySize(cacheDir, maxTotalBytes = 180L * 1024L * 1024L)

        val targetFile = File(cacheDir, "src_${safeUrl.hashCode().toUInt()}.mp4").canonicalFile
        if (!targetFile.path.startsWith(cacheDir.path + File.separator)) return@withContext null
        if (targetFile.exists() && targetFile.length() > 8192L) {
            return@withContext Uri.fromFile(targetFile)
        }

        val maxRemoteBytes = 120L * 1024L * 1024L
        val success = runCatching {
            val request = Request.Builder()
                .url(safeUrl)
                .get()
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                )
                .build()
            sourceDownloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use false
                val body = response.body ?: return@use false
                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            total += read
                            if (total > maxRemoteBytes) {
                                throw IllegalStateException("Ukuran stream remote melebihi 120MB")
                            }
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                }
                targetFile.exists() && targetFile.length() > 4096L
            }
        }.getOrDefault(false)

        if (success) {
            Uri.fromFile(targetFile)
        } else {
            runCatching { if (targetFile.exists()) targetFile.delete() }
            null
        }
    }

    private fun pruneDirectoryBySize(dir: File, maxTotalBytes: Long) {
        val files = dir.listFiles()?.filter { it.isFile }?.sortedBy { it.lastModified() } ?: return
        var total = files.sumOf { it.length() }
        for (file in files) {
            if (total <= maxTotalBytes) break
            val size = file.length()
            if (file.delete()) {
                total -= size
            }
        }
    }

    fun getCachedThumbnails(uri: Uri, count: Int = 8): List<Bitmap>? =
        thumbnailCache.get("${uri}|$count")

    suspend fun extractMetadata(uri: Uri): VideoMetadata = withContext(Dispatchers.IO) {
        val displayName = queryDisplayName(context.contentResolver, uri)
            ?: uri.lastPathSegment?.substringBefore('?')?.ifBlank { null }
            ?: "Video_Klip"
        val cleanTitle = displayName.substringBeforeLast('.').ifBlank { displayName }
        val scheme = uri.scheme?.lowercase()
        val isHttp = scheme == "http" || scheme == "https"

        var durationMs = 0L
        var width = 0
        var height = 0
        var rotation = 0
        var lastError: Throwable? = null

        val retriever = MediaMetadataRetriever()
        try {
            setRetrieverSource(retriever, uri)
            durationMs = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L
            width = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
            )?.toIntOrNull() ?: 0
            height = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
            )?.toIntOrNull() ?: 0
            rotation = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION
            )?.toIntOrNull() ?: 0
        } catch (t: Throwable) {
            lastError = t
            Log.w("VideoMediaProcessor", "MediaMetadataRetriever failed for $uri, trying MediaExtractor fallback", t)
        } finally {
            runCatching { retriever.release() }
        }

        if (durationMs <= 0L || width <= 0 || height <= 0) {
            val extracted = runCatching { extractMetadataWithExtractor(uri) }
                .onFailure { if (lastError == null) lastError = it }
                .getOrNull()
            if (extracted != null) {
                if (durationMs <= 0L && extracted.durationMs > 0L) durationMs = extracted.durationMs
                if (width <= 0 && extracted.width > 0) width = extracted.width
                if (height <= 0 && extracted.height > 0) height = extracted.height
                if (rotation == 0 && extracted.rotation != 0) rotation = extracted.rotation
            }
        }

        if ((durationMs <= 0L || width <= 0 || height <= 0) && !isHttp && !isLocalMediaUriReadable(uri)) {
            throw IllegalStateException(
                "File video tidak dapat diakses dari perangkat. Pastikan file masih ada atau pilih ulang.",
                lastError
            )
        }

        val resolvedW = if (width > 0) width else 1080
        val resolvedH = if (height > 0) height else 1920
        val (effectiveW, effectiveH) = if (rotation == 90 || rotation == 270) {
            resolvedH to resolvedW
        } else {
            resolvedW to resolvedH
        }
        val effectiveDuration = if (durationMs > 0L) max(durationMs, 1_000L) else 30_000L

        VideoMetadata(
            uriString = uri.toString(),
            title = cleanTitle,
            durationMs = effectiveDuration,
            width = effectiveW,
            height = effectiveH
        )
    }

    private data class ExtractorMetrics(
        val durationMs: Long,
        val width: Int,
        val height: Int,
        val rotation: Int
    )

    private fun extractMetadataWithExtractor(uri: Uri): ExtractorMetrics {
        val extractor = MediaExtractor()
        try {
            val scheme = uri.scheme?.lowercase()
            if (scheme == "http" || scheme == "https") {
                val safeUrl = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(uri.toString())
                    ?: throw SecurityException("URL stream tidak valid.")
                extractor.setDataSource(safeUrl, emptyMap())
            } else if (scheme == "file" && !uri.path.isNullOrBlank()) {
                extractor.setDataSource(uri.path!!)
            } else {
                val setViaContext = runCatching {
                    extractor.setDataSource(context, uri, null)
                    true
                }.getOrDefault(false)
                if (!setViaContext) {
                    val afd = context.contentResolver.openAssetFileDescriptor(uri, "r")
                        ?: throw IllegalStateException("URI video tidak terbuka.")
                    afd.use {
                        if (it.length >= 0L) {
                            extractor.setDataSource(it.fileDescriptor, it.startOffset, it.length)
                        } else {
                            extractor.setDataSource(it.fileDescriptor)
                        }
                    }
                }
            }

            var durationMs = 0L
            var width = 0
            var height = 0
            var rotation = 0
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (format.containsKey(MediaFormat.KEY_DURATION)) {
                    val trackDurMs = format.getLong(MediaFormat.KEY_DURATION) / 1000L
                    if (trackDurMs > durationMs) durationMs = trackDurMs
                }
                if (mime.startsWith("video/") && width <= 0) {
                    if (format.containsKey(MediaFormat.KEY_WIDTH)) {
                        width = format.getInteger(MediaFormat.KEY_WIDTH)
                    }
                    if (format.containsKey(MediaFormat.KEY_HEIGHT)) {
                        height = format.getInteger(MediaFormat.KEY_HEIGHT)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                        format.containsKey(MediaFormat.KEY_ROTATION)
                    ) {
                        rotation = format.getInteger(MediaFormat.KEY_ROTATION)
                    }
                }
            }
            return ExtractorMetrics(durationMs, width, height, rotation)
        } finally {
            runCatching { extractor.release() }
        }
    }

    suspend fun extractThumbnails(
        uri: Uri,
        durationMs: Long,
        count: Int = 8
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        if (count <= 0 || durationMs <= 0L) return@withContext emptyList()
        val cacheKey = "${uri}|$count"
        thumbnailCache.get(cacheKey)?.let { cached ->
            if (cached.isNotEmpty()) return@withContext cached
        }
        val retriever = MediaMetadataRetriever()
        val bitmaps = mutableListOf<Bitmap>()
        try {
            setRetrieverSource(retriever, uri)
            val stepUs = (durationMs * 1000L) / (count + 1)
            for (i in 1..count) {
                val timeUs = stepUs * i
                val frame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    retriever.getScaledFrameAtTime(
                        timeUs,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        160,
                        160
                    )
                } else {
                    retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }
                if (frame != null) {
                    bitmaps.add(frame)
                }
            }
        } catch (_: Exception) {
            // Gracefully return any frames extracted so far
        } finally {
            runCatching { retriever.release() }
        }
        if (bitmaps.isNotEmpty()) {
            thumbnailCache.put(cacheKey, bitmaps.toList())
        }
        bitmaps
    }

    suspend fun extractClipWindowFrames(
        uri: Uri,
        startMs: Long,
        endMs: Long,
        count: Int = 4
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        val windowDuration = (endMs - startMs).coerceAtLeast(1_000L)
        if (count <= 0) return@withContext emptyList()
        val retriever = MediaMetadataRetriever()
        val bitmaps = mutableListOf<Bitmap>()
        try {
            setRetrieverSource(retriever, uri)
            val stepUs = (windowDuration * 1000L) / (count + 1)
            val startUs = startMs.coerceAtLeast(0L) * 1000L
            for (i in 1..count) {
                val timeUs = startUs + stepUs * i
                val frame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    retriever.getScaledFrameAtTime(
                        timeUs,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        240,
                        240
                    )
                } else {
                    retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }
                if (frame != null) {
                    bitmaps.add(frame)
                }
            }
        } catch (_: Exception) {
            // Gracefully return any extracted frames
        } finally {
            runCatching { retriever.release() }
        }
        bitmaps
    }

    suspend fun detectLocalSceneHighlights(
        uri: Uri,
        durationMs: Long
    ): LocalSceneDetectionResult = withContext(Dispatchers.IO) {
        val safeDurationMs = durationMs.coerceAtLeast(1_000L)
        val durationSec = safeDurationMs / 1000.0
        val stepSec = max(1.0, min(3.0, durationSec / 90.0))
        val stepMs = (stepSec * 1000.0).toLong().coerceAtLeast(500L)

        data class SamplePoint(val timeMs: Long, val score: Float)
        val samples = mutableListOf<SamplePoint>()
        var previousPixels: IntArray? = null

        val retriever = MediaMetadataRetriever()
        try {
            setRetrieverSource(retriever, uri)
            val totalWidth = 96
            val totalHeight = 54
            var tMs = 0L
            while (tMs < safeDurationMs) {
                val sampleTimeUs = min(tMs, (safeDurationMs - 50L).coerceAtLeast(0L)) * 1000L
                val rawFrame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    retriever.getScaledFrameAtTime(
                        sampleTimeUs,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        totalWidth,
                        totalHeight
                    )
                } else {
                    retriever.getFrameAtTime(sampleTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }
                if (rawFrame != null) {
                    val scaled = if (rawFrame.width == totalWidth && rawFrame.height == totalHeight) {
                        rawFrame
                    } else {
                        Bitmap.createScaledBitmap(rawFrame, totalWidth, totalHeight, false).also {
                            if (it !== rawFrame) rawFrame.recycle()
                        }
                    }
                    val pixels = IntArray(totalWidth * totalHeight)
                    scaled.getPixels(pixels, 0, totalWidth, 0, 0, totalWidth, totalHeight)
                    scaled.recycle()

                    val prev = previousPixels
                    val diffScore = if (prev != null) {
                        var sum = 0L
                        var count = 0
                        var idx = 0
                        while (idx < pixels.size) {
                            val c1 = pixels[idx]
                            val c2 = prev[idx]
                            val dr = abs(((c1 shr 16) and 0xFF) - ((c2 shr 16) and 0xFF))
                            val dg = abs(((c1 shr 8) and 0xFF) - ((c2 shr 8) and 0xFF))
                            val db = abs((c1 and 0xFF) - (c2 and 0xFF))
                            sum += (dr + dg + db)
                            count++
                            idx += 4
                        }
                        if (count > 0) sum.toFloat() / (count * 3f * 255f) else 0f
                    } else {
                        0f
                    }
                    samples += SamplePoint(tMs, diffScore)
                    previousPixels = pixels
                }
                tMs += stepMs
            }
        } catch (t: Throwable) {
            Log.w("VideoMediaProcessor", "Local scene highlight sampling fallback triggered for $uri", t)
        } finally {
            runCatching { retriever.release() }
        }

        val peaks = samples.mapIndexedNotNull { index, s ->
            if (index > 0 &&
                index < samples.lastIndex &&
                s.score > 0.16f &&
                s.score >= samples[index - 1].score &&
                s.score >= samples[index + 1].score
            ) {
                s
            } else {
                null
            }
        }.sortedByDescending { it.score }

        val minSeparationMs = max(5_000L, stepMs * 3L)
        val picks = mutableListOf<SamplePoint>()
        for (p in peaks) {
            if (picks.all { abs(it.timeMs - p.timeMs) > minSeparationMs }) {
                picks += p
            }
            if (picks.size >= 5) break
        }

        val detected = picks.sortedBy { it.timeMs }.map { p ->
            val start = (p.timeMs - 4_000L).coerceAtLeast(0L)
            val end = (p.timeMs + 6_000L).coerceAtMost(safeDurationMs)
            LocalSceneHighlight(
                startMs = start,
                endMs = end.coerceAtLeast((start + 1_000L).coerceAtMost(safeDurationMs)),
                score = p.score
            )
        }

        if (detected.isNotEmpty()) {
            LocalSceneDetectionResult(highlights = detected, usedCenterFallback = false)
        } else {
            val midStart = (safeDurationMs / 2L - 5_000L).coerceAtLeast(0L)
            val midEnd = (midStart + 10_000L).coerceAtMost(safeDurationMs)
                .coerceAtLeast((midStart + 1_000L).coerceAtMost(safeDurationMs))
            LocalSceneDetectionResult(
                highlights = listOf(LocalSceneHighlight(startMs = midStart, endMs = midEnd, score = 0f)),
                usedCenterFallback = true
            )
        }
    }

    private fun setRetrieverSource(retriever: MediaMetadataRetriever, uri: Uri) {
        val scheme = uri.scheme?.lowercase()
        if (scheme == "http" || scheme == "https") {
            val safeUrl = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(uri.toString())
                ?: throw SecurityException("URL stream tidak valid atau mengarah ke jaringan lokal.")
            retriever.setDataSource(safeUrl, HashMap())
            return
        }
        if (scheme == "file" && !uri.path.isNullOrBlank()) {
            val pathOk = runCatching {
                retriever.setDataSource(uri.path!!)
                true
            }.getOrDefault(false)
            if (pathOk) return
        }
        val contextOk = runCatching {
            retriever.setDataSource(context, uri)
            true
        }.getOrDefault(false)
        if (contextOk) return

        val afd = context.contentResolver.openAssetFileDescriptor(uri, "r")
        if (afd != null) {
            val afdOk = afd.use { descriptor ->
                runCatching {
                    if (descriptor.length >= 0L) {
                        retriever.setDataSource(
                            descriptor.fileDescriptor,
                            descriptor.startOffset,
                            descriptor.length
                        )
                    } else {
                        retriever.setDataSource(descriptor.fileDescriptor)
                    }
                    true
                }.getOrDefault(false)
            }
            if (afdOk) return
        }

        val pfd = context.contentResolver.openFileDescriptor(uri, "r")
            ?: throw IllegalStateException("Sumber video lokal tidak dapat dibuka.")
        pfd.use { descriptor ->
            retriever.setDataSource(descriptor.fileDescriptor)
        }
    }

    @OptIn(UnstableApi::class)
    private fun buildClipEditedMediaItem(
        targetUri: Uri,
        segment: ClipSegment,
        qualityOverride: ExportQuality = segment.exportQuality,
        includeFiltersAndTransitions: Boolean = true,
        includeOverlay: Boolean = true
    ): EditedMediaItem {
        val clippingConfig = MediaItem.ClippingConfiguration.Builder()
            .setStartPositionMs(segment.startMs.coerceAtLeast(0L))
            .setEndPositionMs(segment.endMs.coerceAtLeast(segment.startMs + 500L))
            .build()

        val inputMediaItem = MediaItem.Builder()
            .setUri(targetUri)
            .setClippingConfiguration(clippingConfig)
            .build()

        val overlayEffect = if (includeOverlay) CaptionOverlayEffects.buildOverlayEffect(segment) else null
        val transitionEffects = if (includeFiltersAndTransitions) {
            VideoTransitionEffects.buildEffects(
                style = segment.transitionStyle,
                transitionDurationMs = segment.transitionDurationMs,
                clipDurationMs = segment.durationMs
            )
        } else {
            emptyList()
        }
        val filterEffects = if (includeFiltersAndTransitions) {
            VideoFilterEffects.buildEffects(segment.videoFilter, segment.brightness)
        } else {
            emptyList()
        }

        val videoEffects: List<Effect> = buildAspectRatioEffects(segment.aspectRatio, qualityOverride) +
            filterEffects +
            transitionEffects +
            listOfNotNull(overlayEffect)

        return EditedMediaItem.Builder(inputMediaItem)
            .setRemoveAudio(!segment.includeAudio)
            .setEffects(Effects(emptyList(), videoEffects))
            .build()
    }

    @OptIn(UnstableApi::class)
    private suspend fun executeSingleClipRenderTiers(
        targetUri: Uri,
        segment: ClipSegment,
        resolvedMusicUri: Uri?,
        outputFile: File,
        onProgress: (Int) -> Unit,
        onTransformerCreated: (Transformer) -> Unit
    ) {
        val container = segment.containerFormat
        val isWebm = container == ExportContainerFormat.WEBM_EXPERIMENTAL
        val primaryVideoMime = if (isWebm) MimeTypes.VIDEO_VP9 else null
        val primaryAudioMime = if (isWebm) MimeTypes.AUDIO_OPUS else null
        val fullItem = buildClipEditedMediaItem(
            targetUri = targetUri,
            segment = segment,
            qualityOverride = segment.exportQuality,
            includeFiltersAndTransitions = true,
            includeOverlay = true
        )

        var lastException: Throwable? = null

        // Tier 1: Full effects + music mix (VP9 + Opus when WebM)
        if (resolvedMusicUri != null) {
            val musicComposition = buildMusicMixComposition(
                videoItem = fullItem,
                musicUri = resolvedMusicUri,
                musicVolume = segment.musicVolume
            )
            try {
                runTransformer(
                    outputFile = outputFile,
                    containerFormat = container,
                    videoMimeOverride = primaryVideoMime,
                    audioMimeOverride = primaryAudioMime,
                    onProgress = onProgress,
                    onTransformerCreated = onTransformerCreated
                ) { transformer ->
                    transformer.start(musicComposition, outputFile.absolutePath)
                }
                return
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                lastException = t
                if (outputFile.exists()) outputFile.delete()
            }
        }

        // Tier 2: Full effects without background music mix (VP9 primary for WebM)
        try {
            runTransformer(
                outputFile = outputFile,
                containerFormat = container,
                videoMimeOverride = primaryVideoMime,
                audioMimeOverride = if (isWebm) MimeTypes.AUDIO_VORBIS else null,
                onProgress = onProgress,
                onTransformerCreated = onTransformerCreated
            ) { transformer ->
                transformer.start(fullItem, outputFile.absolutePath)
            }
            return
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            lastException = t
            if (outputFile.exists()) outputFile.delete()
        }

        // Tier 3 (WebM VP9 Primary Surface Engine): Native MediaRecorder (WEBM + VideoEncoder.VP9 + Canvas overlays)
        if (isWebm) {
            try {
                renderSingleClipWithMediaRecorderVp9(
                    targetUri = targetUri,
                    segment = segment,
                    outputFile = outputFile,
                    onProgress = onProgress
                )
                return
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                lastException = t
                Log.w("VideoMediaProcessor", "MediaRecorder VP9 surface tier fell back", t)
                if (outputFile.exists()) outputFile.delete()
            }
        }

        // Tier 4: Safe 720p + overlay without heavy GL filters/transitions
        val safeOverlayItem = buildClipEditedMediaItem(
            targetUri = targetUri,
            segment = segment,
            qualityOverride = if (segment.exportQuality == ExportQuality.HD_1080P) {
                ExportQuality.HD_720P
            } else {
                segment.exportQuality
            },
            includeFiltersAndTransitions = false,
            includeOverlay = true
        )
        try {
            runTransformer(
                outputFile = outputFile,
                containerFormat = container,
                videoMimeOverride = if (isWebm) MimeTypes.VIDEO_VP9 else null,
                audioMimeOverride = if (isWebm) MimeTypes.AUDIO_OPUS else null,
                onProgress = onProgress,
                onTransformerCreated = onTransformerCreated
            ) { transformer ->
                transformer.start(safeOverlayItem, outputFile.absolutePath)
            }
            return
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            lastException = t
            if (outputFile.exists()) outputFile.delete()
        }

        // Tier 5: Bare minimum trim + crop without overlays or GL shaders (and VP8 / video-only fallback for WebM)
        val basicItem = buildClipEditedMediaItem(
            targetUri = targetUri,
            segment = if (isWebm) {
                segment.copy(includeAudio = false)
            } else {
                segment
            },
            qualityOverride = ExportQuality.HD_720P,
            includeFiltersAndTransitions = false,
            includeOverlay = false
        )
        try {
            runTransformer(
                outputFile = outputFile,
                containerFormat = container,
                videoMimeOverride = if (isWebm) MimeTypes.VIDEO_VP8 else null,
                audioMimeOverride = if (isWebm) MimeTypes.AUDIO_VORBIS else null,
                onProgress = onProgress,
                onTransformerCreated = onTransformerCreated
            ) { transformer ->
                transformer.start(basicItem, outputFile.absolutePath)
            }
            return
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            if (outputFile.exists()) outputFile.delete()
            throw lastException
        }
    }

    @OptIn(UnstableApi::class)
    suspend fun exportTrimmedClip(
        sourceUri: Uri,
        segment: ClipSegment,
        onProgress: (Int) -> Unit,
        onTransformerCreated: (Transformer) -> Unit = {}
    ): ExportedClip {
        val resolvedMusicUri = if (!segment.selectedMusicUrl.isNullOrBlank()) {
            runCatching {
                RoyaltyFreeMusicCatalog.resolvePlayableAudioUri(
                    context = context,
                    audioUrl = segment.selectedMusicUrl,
                    trackId = segment.selectedMusicTrackId,
                    minDurationMs = segment.durationMs.coerceAtLeast(5_000L)
                )
            }.getOrNull()
        } else {
            null
        }

        return withContext(Dispatchers.Main) {
            val clipsDir = File(context.filesDir, "clips").apply {
                if (!exists()) mkdirs()
            }
            val safeTitle = segment.title
                .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                .take(28)
                .ifBlank { "clip" }
            val ext = segment.containerFormat.extension
            val outputFile = File(clipsDir, "${safeTitle}_${System.currentTimeMillis()}.$ext")

            try {
                try {
                    executeSingleClipRenderTiers(
                        targetUri = sourceUri,
                        segment = segment,
                        resolvedMusicUri = resolvedMusicUri,
                        outputFile = outputFile,
                        onProgress = onProgress,
                        onTransformerCreated = onTransformerCreated
                    )
                } catch (primaryThrowable: Throwable) {
                    if (primaryThrowable is CancellationException) throw primaryThrowable
                    val scheme = sourceUri.scheme?.lowercase()
                    val downloadedLocalUri = if (scheme == "http" || scheme == "https") {
                        downloadRemoteVideoForExport(sourceUri)
                    } else {
                        null
                    }
                    if (downloadedLocalUri != null) {
                        if (outputFile.exists()) outputFile.delete()
                        executeSingleClipRenderTiers(
                            targetUri = downloadedLocalUri,
                            segment = segment,
                            resolvedMusicUri = resolvedMusicUri,
                            outputFile = outputFile,
                            onProgress = onProgress,
                            onTransformerCreated = onTransformerCreated
                        )
                    } else {
                        throw primaryThrowable
                    }
                }

                val galleryUri = runCatching {
                    saveFileToGallery(
                        file = outputFile,
                        durationMs = segment.durationMs,
                        mimeType = segment.containerFormat.mimeType
                    )
                }.onFailure { err ->
                    Log.e("VideoMediaProcessor", "Gallery save skipped or needs retry", err)
                }.getOrNull()

                ExportedClip(
                    projectId = segment.projectId,
                    segmentId = segment.id,
                    title = segment.title,
                    filePath = outputFile.absolutePath,
                    durationMs = segment.durationMs,
                    fileSizeBytes = outputFile.length(),
                    aspectRatio = segment.aspectRatio,
                    galleryUri = galleryUri?.toString(),
                    containerFormat = segment.containerFormat,
                    exportedAtMs = System.currentTimeMillis()
                )
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                if (outputFile.exists()) outputFile.delete()
                val codeInfo = (t as? ExportException)?.errorCodeName ?: t.javaClass.simpleName
                Log.e("VideoMediaProcessor", "Export clipped render halted ($codeInfo)", t)
                val formatLabel = segment.containerFormat.shortLabel
                throw IllegalStateException(
                    "Ekspor klip $formatLabel perlu disesuaikan ($codeInfo). Coba kualitas 720p atau format MP4 Standar.",
                    t
                )
            }
        }
    }

    @OptIn(UnstableApi::class)
    suspend fun exportCombinedClipsWithTransitions(
        sourceUri: Uri,
        projectTitle: String,
        segments: List<ClipSegment>,
        onProgress: (Int) -> Unit,
        onTransformerCreated: (Transformer) -> Unit = {}
    ): ExportedClip {
        require(segments.isNotEmpty()) { "Minimal 1 klip diperlukan untuk menggabungkan transisi." }
        val lead = segments.first()
        val container = lead.containerFormat
        val isWebm = container == ExportContainerFormat.WEBM_EXPERIMENTAL
        val webmMime = if (isWebm) MimeTypes.VIDEO_VP9 else null
        val webmAudioMime = if (isWebm) MimeTypes.AUDIO_OPUS else null
        val totalDurationMs = segments.sumOf { it.durationMs }.coerceAtLeast(1_000L)

        val resolvedMusicUri = if (!lead.selectedMusicUrl.isNullOrBlank()) {
            runCatching {
                RoyaltyFreeMusicCatalog.resolvePlayableAudioUri(
                    context = context,
                    audioUrl = lead.selectedMusicUrl,
                    trackId = lead.selectedMusicTrackId,
                    minDurationMs = totalDurationMs
                )
            }.getOrNull()
        } else {
            null
        }

        return withContext(Dispatchers.Main) {
            val clipsDir = File(context.filesDir, "clips").apply {
                if (!exists()) mkdirs()
            }
            val safeTitle = projectTitle
                .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                .take(24)
                .ifBlank { "kompilasi" }
            val ext = container.extension
            val outputFile = File(clipsDir, "${safeTitle}_reel_${System.currentTimeMillis()}.$ext")

            suspend fun runCombinedForUri(targetUri: Uri) {
                val editedItems = segments.map { seg ->
                    buildClipEditedMediaItem(
                        targetUri = targetUri,
                        segment = seg,
                        qualityOverride = lead.exportQuality,
                        includeFiltersAndTransitions = true,
                        includeOverlay = true
                    )
                }

                val videoSequence = EditedMediaItemSequence.Builder(editedItems).build()
                if (resolvedMusicUri != null) {
                    val vol = lead.musicVolume.coerceIn(0.05f, 1.0f)
                    val volumeProcessor = ChannelMixingAudioProcessor().apply {
                        putChannelMixingMatrix(ChannelMixingMatrix.create(2, 2).scaleBy(vol))
                        putChannelMixingMatrix(ChannelMixingMatrix.create(1, 2).scaleBy(vol))
                    }
                    val musicItem = EditedMediaItem.Builder(MediaItem.fromUri(resolvedMusicUri))
                        .setRemoveVideo(true)
                        .setEffects(Effects(listOf(volumeProcessor), emptyList()))
                        .build()
                    val musicSeq = EditedMediaItemSequence.Builder(listOf(musicItem))
                        .setIsLooping(true)
                        .build()
                    val compositionWithMusic = Composition.Builder(listOf(videoSequence, musicSeq)).build()
                    try {
                        runTransformer(outputFile, container, webmMime, webmAudioMime, onProgress, onTransformerCreated) { transformer ->
                            transformer.start(compositionWithMusic, outputFile.absolutePath)
                        }
                        return
                    } catch (musicEx: Throwable) {
                        if (musicEx is CancellationException) throw musicEx
                        if (outputFile.exists()) outputFile.delete()
                    }
                }

                val videoOnlyComp = Composition.Builder(listOf(videoSequence)).build()
                try {
                    runTransformer(
                        outputFile,
                        container,
                        webmMime,
                        if (isWebm) MimeTypes.AUDIO_VORBIS else null,
                        onProgress,
                        onTransformerCreated
                    ) { transformer ->
                        transformer.start(videoOnlyComp, outputFile.absolutePath)
                    }
                    return
                } catch (fullEx: Throwable) {
                    if (fullEx is CancellationException) throw fullEx
                    if (outputFile.exists()) outputFile.delete()
                }

                if (isWebm) {
                    try {
                        renderCombinedClipsWithMediaRecorderVp9(
                            targetUri = targetUri,
                            segments = segments,
                            outputFile = outputFile,
                            onProgress = onProgress
                        )
                        return
                    } catch (recorderEx: Throwable) {
                        if (recorderEx is CancellationException) throw recorderEx
                        if (outputFile.exists()) outputFile.delete()
                    }
                }

                val safeItems = segments.map { seg ->
                    buildClipEditedMediaItem(
                        targetUri = targetUri,
                        segment = if (isWebm) {
                            seg.copy(includeAudio = false)
                        } else {
                            seg
                        },
                        qualityOverride = ExportQuality.HD_720P,
                        includeFiltersAndTransitions = false,
                        includeOverlay = false
                    )
                }
                val fallbackComp = Composition.Builder(
                    listOf(EditedMediaItemSequence.Builder(safeItems).build())
                ).build()
                runTransformer(
                    outputFile,
                    container,
                    if (isWebm) MimeTypes.VIDEO_VP8 else null,
                    if (isWebm) MimeTypes.AUDIO_VORBIS else null,
                    onProgress,
                    onTransformerCreated
                ) { transformer ->
                    transformer.start(fallbackComp, outputFile.absolutePath)
                }
            }

            try {
                try {
                    runCombinedForUri(sourceUri)
                } catch (primaryThrowable: Throwable) {
                    if (primaryThrowable is CancellationException) throw primaryThrowable
                    val scheme = sourceUri.scheme?.lowercase()
                    val downloadedLocalUri = if (scheme == "http" || scheme == "https") {
                        downloadRemoteVideoForExport(sourceUri)
                    } else {
                        null
                    }
                    if (downloadedLocalUri != null) {
                        if (outputFile.exists()) outputFile.delete()
                        runCombinedForUri(downloadedLocalUri)
                    } else {
                        throw primaryThrowable
                    }
                }

                val galleryUri = runCatching {
                    saveFileToGallery(
                        file = outputFile,
                        durationMs = totalDurationMs,
                        mimeType = container.mimeType
                    )
                }.onFailure { err ->
                    Log.e("VideoMediaProcessor", "Combined gallery save skipped or needs retry", err)
                }.getOrNull()

                ExportedClip(
                    projectId = lead.projectId,
                    segmentId = lead.id,
                    title = "$projectTitle (Gabungan ${segments.size} Klip)",
                    filePath = outputFile.absolutePath,
                    durationMs = totalDurationMs,
                    fileSizeBytes = outputFile.length(),
                    aspectRatio = lead.aspectRatio,
                    galleryUri = galleryUri?.toString(),
                    containerFormat = container,
                    exportedAtMs = System.currentTimeMillis()
                )
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                if (outputFile.exists()) outputFile.delete()
                val codeInfo = (t as? ExportException)?.errorCodeName ?: t.javaClass.simpleName
                Log.e("VideoMediaProcessor", "Combined export halted ($codeInfo)", t)
                throw IllegalStateException(
                    "Penggabungan klip ${container.shortLabel} perlu disesuaikan ($codeInfo). Coba kualitas 720p atau format MP4.",
                    t
                )
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun buildMusicMixComposition(
        videoItem: EditedMediaItem,
        musicUri: Uri,
        musicVolume: Float
    ): Composition {
        val vol = musicVolume.coerceIn(0.05f, 1.0f)
        val volumeProcessor = ChannelMixingAudioProcessor().apply {
            putChannelMixingMatrix(ChannelMixingMatrix.create(2, 2).scaleBy(vol))
            putChannelMixingMatrix(ChannelMixingMatrix.create(1, 2).scaleBy(vol))
        }
        val audioProcessors: List<AudioProcessor> = listOf(volumeProcessor)
        val musicItem = EditedMediaItem.Builder(MediaItem.fromUri(musicUri))
            .setRemoveVideo(true)
            .setEffects(Effects(audioProcessors, emptyList()))
            .build()

        val videoSequence = EditedMediaItemSequence.Builder(listOf(videoItem)).build()
        val musicSequence = EditedMediaItemSequence.Builder(listOf(musicItem))
            .setIsLooping(true)
            .build()

        return Composition.Builder(listOf(videoSequence, musicSequence)).build()
    }

    @OptIn(UnstableApi::class)
    private suspend fun runTransformer(
        outputFile: File,
        containerFormat: ExportContainerFormat = ExportContainerFormat.MP4,
        videoMimeOverride: String? = null,
        audioMimeOverride: String? = null,
        onProgress: (Int) -> Unit,
        onTransformerCreated: (Transformer) -> Unit,
        startBlock: (Transformer) -> Unit
    ): ExportResult {
        val mainHandler = Handler(Looper.getMainLooper())
        var progressRunnable: Runnable? = null

        return suspendCancellableCoroutine { continuation ->
            val listener = object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    progressRunnable?.let { mainHandler.removeCallbacks(it) }
                    onProgress(100)
                    if (continuation.isActive) continuation.resume(exportResult)
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    progressRunnable?.let { mainHandler.removeCallbacks(it) }
                    if (continuation.isActive) continuation.resumeWithException(exportException)
                }
            }

            val assetLoaderFactory = ExoPlayerAssetLoader.Factory(
                context,
                DefaultDecoderFactory.Builder(context)
                    .setEnableDecoderFallback(true)
                    .build(),
                Clock.DEFAULT,
                MediaPlaybackCache.buildDirectMediaSourceFactory(context)
            )

            val builder = Transformer.Builder(context)
                .setAssetLoaderFactory(assetLoaderFactory)
                .addListener(listener)

            if (containerFormat == ExportContainerFormat.WEBM_EXPERIMENTAL) {
                builder.setMuxerFactory(WebmFrameworkMuxerFactory())
                builder.setVideoMimeType(videoMimeOverride ?: MimeTypes.VIDEO_VP9)
                builder.setAudioMimeType(audioMimeOverride ?: MimeTypes.AUDIO_OPUS)
            } else if (!videoMimeOverride.isNullOrBlank()) {
                builder.setVideoMimeType(videoMimeOverride)
            }

            val transformer = builder.build()

            onTransformerCreated(transformer)
            startBlock(transformer)

            val progressHolder = ProgressHolder()
            val runnable = object : Runnable {
                override fun run() {
                    val state = transformer.getProgress(progressHolder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onProgress(progressHolder.progress.coerceIn(0, 99))
                    }
                    if (state != Transformer.PROGRESS_STATE_NOT_STARTED && continuation.isActive) {
                        mainHandler.postDelayed(this, 250L)
                    }
                }
            }
            progressRunnable = runnable
            mainHandler.post(runnable)

            continuation.invokeOnCancellation {
                mainHandler.removeCallbacks(runnable)
                transformer.cancel()
                if (outputFile.exists()) outputFile.delete()
            }
        }
    }

    /**
     * Primary MediaRecorder Surface Canvas render engine for WebM (VP9 codec).
     * Encodes video frames cropped to the selected aspect ratio with color filters,
     * brightness, transitions, 3-second hook intro card, timed subtitles, and watermark.
     */
    private suspend fun renderSingleClipWithMediaRecorderVp9(
        targetUri: Uri,
        segment: ClipSegment,
        outputFile: File,
        onProgress: (Int) -> Unit
    ) = renderCombinedClipsWithMediaRecorderVp9(
        targetUri = targetUri,
        segments = listOf(segment),
        outputFile = outputFile,
        onProgress = onProgress
    )

    private suspend fun renderCombinedClipsWithMediaRecorderVp9(
        targetUri: Uri,
        segments: List<ClipSegment>,
        outputFile: File,
        onProgress: (Int) -> Unit
    ) = withContext(Dispatchers.IO) {
        require(segments.isNotEmpty()) { "Minimal 1 klip diperlukan untuk render WebM VP9." }
        val lead = segments.first()
        val qualityTiers = listOfNotNull(
            lead.exportQuality,
            ExportQuality.HD_720P.takeIf { it != lead.exportQuality },
            ExportQuality.SD_480P.takeIf { it != lead.exportQuality }
        )

        var lastRenderError: Throwable? = null
        for (quality in qualityTiers) {
            coroutineContext.ensureActive()
            if (outputFile.exists()) outputFile.delete()
            try {
                executeMediaRecorderVp9Pass(
                    targetUri = targetUri,
                    segments = segments,
                    quality = quality,
                    outputFile = outputFile,
                    onProgress = onProgress
                )
                return@withContext
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                lastRenderError = t
                if (outputFile.exists()) outputFile.delete()
            }
        }
        throw lastRenderError ?: IllegalStateException("Render WebM VP9 belum dapat diselesaikan pada perangkat ini.")
    }

    private suspend fun executeMediaRecorderVp9Pass(
        targetUri: Uri,
        segments: List<ClipSegment>,
        quality: ExportQuality,
        outputFile: File,
        onProgress: (Int) -> Unit
    ) {
        val lead = segments.first()
        val (targetW, targetH) = resolveTargetDimensions(lead.aspectRatio, quality)
        val totalDurationMs = segments.sumOf { it.durationMs.coerceAtLeast(500L) }.coerceAtLeast(1_000L)
        val fps = if (totalDurationMs <= 25_000L) 20 else 15
        val frameIntervalMs = (1000L / fps).coerceAtLeast(40L)
        val bitrate = when (quality) {
            ExportQuality.HD_1080P -> 4_500_000
            ExportQuality.HD_720P -> 2_600_000
            ExportQuality.SD_480P -> 1_400_000
        }

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        val retriever = MediaMetadataRetriever()
        var started = false

        try {
            recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.WEBM)
            val videoEncoder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                MediaRecorder.VideoEncoder.VP9
            } else {
                MediaRecorder.VideoEncoder.VP8
            }
            recorder.setVideoEncoder(videoEncoder)
            recorder.setVideoSize(targetW, targetH)
            recorder.setVideoFrameRate(fps)
            recorder.setVideoEncodingBitRate(bitrate)
            recorder.setOutputFile(outputFile.absolutePath)
            recorder.prepare()

            val recordSurface = recorder.surface
            setRetrieverSource(retriever, targetUri)

            recorder.start()
            started = true
            onProgress(5)

            var globalElapsedMs = 0L
            for (segment in segments) {
                val segStartMs = segment.startMs.coerceAtLeast(0L)
                val segDurationMs = segment.durationMs.coerceAtLeast(500L)
                val segEndMs = segStartMs + segDurationMs
                val videoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = buildCanvasColorFilter(segment.videoFilter, segment.brightness)
                }

                var relativeMs = 0L
                while (relativeMs < segDurationMs) {
                    coroutineContext.ensureActive()
                    val sampleTimeUs = (segStartMs + relativeMs).coerceAtMost(segEndMs) * 1000L
                    val frameBitmap = retriever.getFrameAtTime(
                        sampleTimeUs,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                    )

                    val canvas: Canvas = try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            recordSurface.lockHardwareCanvas()
                        } else {
                            recordSurface.lockCanvas(null)
                        }
                    } catch (_: Throwable) {
                        recordSurface.lockCanvas(null)
                    }

                    try {
                        drawSegmentFrameOnCanvas(
                            canvas = canvas,
                            width = targetW,
                            height = targetH,
                            frameBitmap = frameBitmap,
                            videoPaint = videoPaint,
                            segment = segment,
                            relativeMs = relativeMs,
                            segmentDurationMs = segDurationMs
                        )
                    } finally {
                        recordSurface.unlockCanvasAndPost(canvas)
                        frameBitmap?.recycle()
                    }

                    val overallPct = (5 + ((globalElapsedMs + relativeMs).toFloat() / totalDurationMs.toFloat()) * 90f)
                        .toInt()
                        .coerceIn(5, 96)
                    onProgress(overallPct)

                    relativeMs += frameIntervalMs
                    delay(frameIntervalMs)
                }
                globalElapsedMs += segDurationMs
            }

            if (started) {
                recorder.stop()
                started = false
            }
            onProgress(100)

            if (!outputFile.exists() || outputFile.length() < 1024L) {
                throw IllegalStateException("File WebM VP9 belum selesai ditulis.")
            }
        } finally {
            if (started) {
                runCatching { recorder.stop() }
            }
            runCatching { recorder.reset() }
            runCatching { recorder.release() }
            runCatching { retriever.release() }
        }
    }

    private fun resolveTargetDimensions(
        aspectRatio: AspectRatioPreset,
        quality: ExportQuality
    ): Pair<Int, Int> {
        val shortSide = quality.shortSidePx
        return when (aspectRatio) {
            AspectRatioPreset.VERTICAL_9_16 -> shortSide to ((shortSide * 16f / 9f).toInt() and 0xFFFE)
            AspectRatioPreset.PORTRAIT_4_5 -> shortSide to ((shortSide * 5f / 4f).toInt() and 0xFFFE)
            AspectRatioPreset.SQUARE_1_1 -> shortSide to shortSide
            AspectRatioPreset.LANDSCAPE_16_9 -> ((shortSide * 16f / 9f).toInt() and 0xFFFE) to shortSide
        }
    }

    private fun buildCanvasColorFilter(
        preset: VideoFilterPreset,
        brightness: Float
    ): ColorMatrixColorFilter? {
        val safeBrightness = brightness.coerceIn(-0.5f, 0.5f)
        if (preset == VideoFilterPreset.NONE && abs(safeBrightness) < 0.01f) {
            return null
        }
        val matrix = ColorMatrix()
        when (preset) {
            VideoFilterPreset.NONE -> Unit
            VideoFilterPreset.GRAYSCALE -> matrix.setSaturation(0f)
            VideoFilterPreset.SEPIA -> {
                matrix.set(
                    floatArrayOf(
                        0.393f, 0.769f, 0.189f, 0f, 0f,
                        0.349f, 0.686f, 0.168f, 0f, 0f,
                        0.272f, 0.534f, 0.131f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            VideoFilterPreset.VIVID -> {
                matrix.setSaturation(1.38f)
                val c = 1.15f
                val t = (1f - c) * 128f
                val contrastMatrix = ColorMatrix(
                    floatArrayOf(
                        c, 0f, 0f, 0f, t,
                        0f, c, 0f, 0f, t,
                        0f, 0f, c, 0f, t,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                matrix.postConcat(contrastMatrix)
            }
            VideoFilterPreset.WARM -> matrix.setScale(1.16f, 1.03f, 0.84f, 1f)
            VideoFilterPreset.COOL -> matrix.setScale(0.84f, 1.02f, 1.18f, 1f)
        }
        if (abs(safeBrightness) >= 0.01f) {
            val delta = safeBrightness * 255f
            val brightnessMatrix = ColorMatrix(
                floatArrayOf(
                    1f, 0f, 0f, 0f, delta,
                    0f, 1f, 0f, 0f, delta,
                    0f, 0f, 1f, 0f, delta,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            matrix.postConcat(brightnessMatrix)
        }
        return ColorMatrixColorFilter(matrix)
    }

    private fun drawSegmentFrameOnCanvas(
        canvas: Canvas,
        width: Int,
        height: Int,
        frameBitmap: Bitmap?,
        videoPaint: Paint,
        segment: ClipSegment,
        relativeMs: Long,
        segmentDurationMs: Long
    ) {
        canvas.drawColor(Color.BLACK)

        if (frameBitmap != null && frameBitmap.width > 0 && frameBitmap.height > 0) {
            val srcW = frameBitmap.width.toFloat()
            val srcH = frameBitmap.height.toFloat()
            val targetRatio = width.toFloat() / height.toFloat()
            val srcRatio = srcW / srcH

            val srcRect = if (srcRatio > targetRatio) {
                val cropW = (srcH * targetRatio).toInt().coerceAtLeast(1)
                val left = ((frameBitmap.width - cropW) / 2).coerceAtLeast(0)
                Rect(left, 0, left + cropW, frameBitmap.height)
            } else {
                val cropH = (srcW / targetRatio).toInt().coerceAtLeast(1)
                val top = ((frameBitmap.height - cropH) / 2).coerceAtLeast(0)
                Rect(0, top, frameBitmap.width, top + cropH)
            }

            val slideOffsetX = if (segment.transitionStyle == VideoTransitionStyle.SLIDE &&
                relativeMs < segment.transitionDurationMs
            ) {
                val frac = 1f - (relativeMs.toFloat() / segment.transitionDurationMs.coerceAtLeast(1L).toFloat())
                width * frac
            } else {
                0f
            }

            val dstRect = RectF(slideOffsetX, 0f, width + slideOffsetX, height.toFloat())
            canvas.drawBitmap(frameBitmap, srcRect, dstRect, videoPaint)
        }

        // Transition Fade / Dissolve
        val transMs = segment.transitionDurationMs.coerceAtLeast(250L)
        if (segment.transitionStyle == VideoTransitionStyle.FADE ||
            segment.transitionStyle == VideoTransitionStyle.DISSOLVE
        ) {
            val fadeAlpha = when {
                relativeMs < transMs -> 1f - (relativeMs.toFloat() / transMs.toFloat())
                segmentDurationMs - relativeMs < transMs ->
                    1f - ((segmentDurationMs - relativeMs).coerceAtLeast(0L).toFloat() / transMs.toFloat())
                else -> 0f
            }.coerceIn(0f, 1f)
            if (fadeAlpha > 0.02f) {
                val maxDark = if (segment.transitionStyle == VideoTransitionStyle.DISSOLVE) 180 else 255
                canvas.drawColor(Color.argb((fadeAlpha * maxDark).toInt(), 0, 0, 0))
            }
        }

        val minDim = min(width, height).toFloat()

        // Intro Hook 0-3s
        if (segment.showIntroHook && segment.hookLine.isNotBlank() && relativeMs <= segment.hookDurationMs) {
            drawCanvasHookCard(canvas, width, height, minDim, segment)
        }

        // Timed Subtitles
        if (segment.showSubtitles) {
            val cueText = if (segment.subtitleCues.isNotEmpty()) {
                segment.subtitleCues.firstOrNull { relativeMs in it.startMs..it.endMs }?.text
                    ?: segment.subtitleCues.lastOrNull { it.startMs <= relativeMs }?.text
                    ?: segment.subtitleCues.firstOrNull()?.text
            } else if (!segment.showIntroHook && segment.hookLine.isNotBlank()) {
                segment.hookLine
            } else {
                null
            }
            if (!cueText.isNullOrBlank()) {
                drawCanvasSubtitlePill(canvas, width, height, minDim, segment, cueText.trim())
            }
        }

        // Watermark badge
        if (segment.includeWatermark) {
            drawCanvasWatermark(canvas, width, height, minDim)
        }
    }

    private fun drawCanvasHookCard(
        canvas: Canvas,
        frameWidth: Int,
        frameHeight: Int,
        minDim: Float,
        segment: ClipSegment
    ) {
        val textSizePx = (minDim * 0.046f).coerceIn(22f, 56f)
        val badgeTextSize = (textSizePx * 0.56f).coerceIn(13f, 28f)
        val hPad = (textSizePx * 0.78f).toInt().coerceAtLeast(16)
        val vPad = (textSizePx * 0.50f).toInt().coerceAtLeast(10)
        val maxContentW = ((frameWidth * 0.84f).toInt() - hPad * 2).coerceAtLeast(140)

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 2f, Color.argb(180, 0, 0, 0))
        }
        val badgeText = "HOOK 0-${(segment.hookDurationMs / 1000L).coerceAtLeast(1L)}S"
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (segment.hookOverlayStyle) {
                HookOverlayStyle.NEON_BADGE -> Color.rgb(0, 229, 255)
                HookOverlayStyle.CYBER_BANNER -> Color.rgb(255, 214, 102)
                HookOverlayStyle.MINIMAL_BOLD -> Color.rgb(244, 114, 182)
            }
            textSize = badgeTextSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val layout = createVp9StaticLayout(segment.hookLine.trim(), textPaint, maxContentW)
        var maxW = badgePaint.measureText(badgeText)
        for (i in 0 until layout.lineCount) {
            maxW = max(maxW, layout.getLineWidth(i))
        }
        val badgeH = (badgeTextSize * 1.35f).toInt()
        val boxW = (maxW.toInt() + hPad * 2).coerceIn(150, (frameWidth * 0.9f).toInt())
        val boxH = (layout.height + badgeH + vPad * 2 + 8).coerceAtMost((frameHeight * 0.36f).toInt())
        val left = (frameWidth - boxW) / 2f
        val top = frameHeight * 0.14f
        val rect = RectF(left, top, left + boxW, top + boxH)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(228, 20, 14, 48)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(230, 0, 229, 255)
        }
        canvas.drawRoundRect(rect, 20f, 20f, bgPaint)
        canvas.drawRoundRect(rect, 20f, 20f, borderPaint)

        val badgeW = badgePaint.measureText(badgeText)
        canvas.drawText(badgeText, left + (boxW - badgeW) / 2f, top + vPad + badgeTextSize, badgePaint)

        canvas.save()
        canvas.translate(left + (boxW - layout.width) / 2f, top + vPad + badgeH + 6f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawCanvasSubtitlePill(
        canvas: Canvas,
        frameWidth: Int,
        frameHeight: Int,
        minDim: Float,
        segment: ClipSegment,
        text: String
    ) {
        val textSizePx = (minDim * 0.044f).coerceIn(20f, 52f)
        val hPad = (textSizePx * 0.72f).toInt().coerceAtLeast(14)
        val vPad = (textSizePx * 0.44f).toInt().coerceAtLeast(10)
        val maxContentW = ((frameWidth * 0.86f).toInt() - hPad * 2).coerceAtLeast(140)

        val resolvedTextColor = runCatching { Color.parseColor(segment.subtitleTextColorHex) }
            .getOrDefault(Color.WHITE)
        val baseBgColor = runCatching { Color.parseColor(segment.subtitleBgColorHex) }
            .getOrDefault(Color.rgb(11, 14, 20))
        val bgAlphaInt = (segment.subtitleBgAlpha.coerceIn(0f, 1f) * 255f).toInt().coerceIn(0, 255)

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolvedTextColor
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 2f, Color.argb(210, 0, 0, 0))
        }
        val layout = createVp9StaticLayout(text, textPaint, maxContentW)
        var maxLineW = 0f
        for (i in 0 until layout.lineCount) {
            maxLineW = max(maxLineW, layout.getLineWidth(i))
        }
        val pillW = (maxLineW.toInt() + hPad * 2).coerceIn(110, (frameWidth * 0.9f).toInt())
        val pillH = (layout.height + vPad * 2).coerceAtMost((frameHeight * 0.34f).toInt())
        val left = (frameWidth - pillW) / 2f
        val top = when (segment.subtitlePosition) {
            SubtitlePosition.TOP -> frameHeight * 0.08f
            SubtitlePosition.MIDDLE -> (frameHeight - pillH) / 2f
            SubtitlePosition.BOTTOM -> frameHeight * 0.86f - pillH
        }.coerceIn(16f, (frameHeight - pillH - 16).toFloat().coerceAtLeast(16f))

        val rect = RectF(left, top, left + pillW, top + pillH)
        if (bgAlphaInt >= 10) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.argb(
                    bgAlphaInt,
                    Color.red(baseBgColor),
                    Color.green(baseBgColor),
                    Color.blue(baseBgColor)
                )
            }
            canvas.drawRoundRect(rect, 18f, 18f, bgPaint)
        }

        canvas.save()
        canvas.translate(left + (pillW - layout.width) / 2f, top + (pillH - layout.height) / 2f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawCanvasWatermark(
        canvas: Canvas,
        frameWidth: Int,
        frameHeight: Int,
        minDim: Float
    ) {
        val label = "Aldi AI Clipper"
        val textSizePx = (minDim * 0.028f).coerceIn(14f, 30f)
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val textW = textPaint.measureText(label)
        val fm = textPaint.fontMetrics
        val hPad = 16
        val vPad = 8
        val pillW = textW + hPad * 2
        val pillH = (fm.descent - fm.ascent) + vPad * 2
        val left = frameWidth - pillW - 20f
        val top = frameHeight - pillH - 20f
        val rect = RectF(left, top, left + pillW, top + pillH)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(190, 11, 14, 20)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(200, 6, 182, 212)
        }
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, bgPaint)
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, borderPaint)
        canvas.drawText(label, left + hPad, top + (pillH - (fm.descent + fm.ascent)) / 2f, textPaint)
    }

    private fun createVp9StaticLayout(
        text: String,
        textPaint: TextPaint,
        maxContentWidth: Int
    ): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder
                .obtain(text, 0, text.length, textPaint, maxContentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0f, 1.15f)
                .setIncludePad(false)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, textPaint, maxContentWidth, Layout.Alignment.ALIGN_CENTER, 1.15f, 0f, false)
        }
    }

    @OptIn(UnstableApi::class)
    private class WebmFrameworkMuxerFactory : Muxer.Factory {
        override fun create(path: String): Muxer {
            return try {
                val nativeMuxer = MediaMuxer(path, MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM)
                WebmFrameworkMuxer(nativeMuxer)
            } catch (t: Throwable) {
                throw MuxerException("Belum dapat membuka muxer WebM VP9 di $path", t)
            }
        }

        override fun getSupportedSampleMimeTypes(trackType: Int): ImmutableList<String> {
            return when (trackType) {
                C.TRACK_TYPE_VIDEO -> ImmutableList.of(MimeTypes.VIDEO_VP9, MimeTypes.VIDEO_VP8)
                C.TRACK_TYPE_AUDIO -> ImmutableList.of(MimeTypes.AUDIO_OPUS, MimeTypes.AUDIO_VORBIS)
                else -> ImmutableList.of()
            }
        }
    }

    @OptIn(UnstableApi::class)
    private class WebmFrameworkMuxer(
        private val mediaMuxer: MediaMuxer
    ) : Muxer {
        private var started = false

        override fun addTrack(format: Format): Int {
            val mime = format.sampleMimeType
                ?: throw MuxerException("Format track WebM belum memiliki MIME type.", IllegalArgumentException("null mime"))
            return try {
                val androidFormat = buildAndroidMediaFormat(format, mime)
                mediaMuxer.addTrack(androidFormat)
            } catch (t: Throwable) {
                throw MuxerException("Track $mime belum didukung muxer WebM.", t)
            }
        }

        override fun writeSampleData(
            trackToken: Int,
            byteBuf: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            try {
                if (!started) {
                    mediaMuxer.start()
                    started = true
                }
                mediaMuxer.writeSampleData(trackToken, byteBuf, bufferInfo)
            } catch (t: Throwable) {
                throw MuxerException("Menulis sample data ke WebM perlu diulang.", t)
            }
        }

        override fun addMetadataEntry(metadataEntry: Metadata.Entry) {
            // WebM muxer does not persist arbitrary MP4 metadata atoms
        }

        override fun close() {
            try {
                if (started) {
                    mediaMuxer.stop()
                }
            } catch (t: Throwable) {
                throw MuxerException("Menutup muxer WebM belum selesai.", t)
            } finally {
                started = false
                runCatching { mediaMuxer.release() }
            }
        }

        private fun buildAndroidMediaFormat(format: Format, mime: String): MediaFormat {
            val mf = if (MimeTypes.isVideo(mime)) {
                MediaFormat.createVideoFormat(
                    mime,
                    format.width.coerceAtLeast(2),
                    format.height.coerceAtLeast(2)
                ).apply {
                    if (format.frameRate > 0f) {
                        setFloat(MediaFormat.KEY_FRAME_RATE, format.frameRate)
                    }
                    if (format.bitrate > 0) {
                        setInteger(MediaFormat.KEY_BIT_RATE, format.bitrate)
                    }
                }
            } else {
                MediaFormat.createAudioFormat(
                    mime,
                    format.sampleRate.coerceAtLeast(8_000),
                    format.channelCount.coerceAtLeast(1)
                ).apply {
                    if (format.bitrate > 0) {
                        setInteger(MediaFormat.KEY_BIT_RATE, format.bitrate)
                    }
                }
            }
            format.initializationData.forEachIndexed { idx, bytes ->
                mf.setByteBuffer("csd-$idx", ByteBuffer.wrap(bytes))
            }
            return mf
        }
    }

    @OptIn(UnstableApi::class)
    private fun buildAspectRatioEffects(
        aspectRatio: AspectRatioPreset,
        quality: com.example.domain.model.ExportQuality
    ): List<Effect> {
        val shortSide = quality.shortSidePx
        val (targetW, targetH) = when (aspectRatio) {
            AspectRatioPreset.VERTICAL_9_16 -> shortSide to ((shortSide * 16f / 9f).toInt() and 0xFFFE)
            AspectRatioPreset.PORTRAIT_4_5 -> shortSide to ((shortSide * 5f / 4f).toInt() and 0xFFFE)
            AspectRatioPreset.SQUARE_1_1 -> shortSide to shortSide
            AspectRatioPreset.LANDSCAPE_16_9 -> ((shortSide * 16f / 9f).toInt() and 0xFFFE) to shortSide
        }
        val presentation = Presentation.createForWidthAndHeight(
            targetW,
            targetH,
            Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
        )
        return listOf(presentation)
    }

    private fun resolveOwnedExportFile(rawPath: String): File? {
        if (rawPath.isBlank()) return null
        val candidate = runCatching { File(rawPath).canonicalFile }.getOrNull() ?: return null
        val clipsDir = File(context.filesDir, "clips").canonicalFile
        val exportsDir = File(context.filesDir, "exports").canonicalFile
        val insideClips = candidate.path.startsWith(clipsDir.path + File.separator)
        val insideExports = candidate.path.startsWith(exportsDir.path + File.separator)
        return if (insideClips || insideExports) candidate else null
    }

    fun deleteExportFileIfOwned(exportedClip: ExportedClip): Boolean {
        val ownedFile = resolveOwnedExportFile(exportedClip.filePath) ?: return false
        return runCatching { ownedFile.exists() && ownedFile.delete() }.getOrDefault(false)
    }

    fun isGalleryUriAccessible(uriString: String?): Boolean {
        if (uriString.isNullOrBlank()) return false
        return runCatching {
            val uri = Uri.parse(uriString)
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
        }.getOrDefault(false)
    }

    suspend fun saveClipToGallery(exportedClip: ExportedClip): Uri? {
        val mime = exportedClip.containerFormat.mimeType
        val ownedFile = resolveOwnedExportFile(exportedClip.filePath)
        if (ownedFile != null && ownedFile.exists() && ownedFile.length() > 0L) {
            return saveFileToGallery(ownedFile, exportedClip.durationMs, mime)
        }
        val rawFile = exportedClip.filePath.takeIf { it.isNotBlank() }?.let { File(it) }
        if (rawFile != null && rawFile.exists() && rawFile.length() > 0L) {
            return saveFileToGallery(rawFile, exportedClip.durationMs, mime)
        }
        if (isGalleryUriAccessible(exportedClip.galleryUri)) {
            return Uri.parse(exportedClip.galleryUri)
        }
        return null
    }

    private suspend fun saveFileToGallery(
        file: File,
        durationMs: Long,
        mimeType: String = "video/mp4"
    ): Uri? = withContext(Dispatchers.IO) {
        if (!file.exists() || file.length() <= 0L) return@withContext null

        val nowMs = System.currentTimeMillis()
        val nowSec = nowMs / 1000L
        val fileSize = file.length()
        val ext = if (mimeType.contains("webm")) "webm" else "mp4"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            fun buildValues(displayName: String): ContentValues = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Video.Media.MIME_TYPE, mimeType)
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AIClipper")
                put(MediaStore.Video.Media.DATE_ADDED, nowSec)
                put(MediaStore.Video.Media.DATE_MODIFIED, nowSec)
                put(MediaStore.Video.Media.DATE_TAKEN, nowMs)
                put(MediaStore.Video.Media.SIZE, fileSize)
                if (durationMs > 0L) {
                    put(MediaStore.Video.Media.DURATION, durationMs)
                }
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }

            val insertedUri = runCatching {
                val primaryValues = buildValues(file.name)
                resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, primaryValues)
                    ?: resolver.insert(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        buildValues("${file.nameWithoutExtension}_${System.currentTimeMillis()}.$ext")
                    )
            }.getOrNull()

            if (insertedUri != null) {
                val savedMediaStore = runCatching {
                    val outStream = resolver.openOutputStream(insertedUri)
                        ?: throw IllegalStateException("Penyimpanan Galeri sedang tidak tersedia. Coba lagi.")
                    outStream.use { out ->
                        FileInputStream(file).use { input ->
                            input.copyTo(out)
                            out.flush()
                        }
                    }
                    val finishValues = ContentValues().apply {
                        put(MediaStore.Video.Media.IS_PENDING, 0)
                        put(MediaStore.Video.Media.DATE_MODIFIED, System.currentTimeMillis() / 1000L)
                        put(MediaStore.Video.Media.SIZE, fileSize)
                    }
                    resolver.update(insertedUri, finishValues, null, null)
                    runCatching { resolver.notifyChange(insertedUri, null) }
                    insertedUri
                }.onFailure {
                    runCatching { resolver.delete(insertedUri, null, null) }
                }.getOrNull()
                if (savedMediaStore != null) return@withContext savedMediaStore
            }

            // Fallback to Downloads/AIClipper when OEM MediaStore rejects experimental MIME types (e.g. video/webm)
            return@withContext saveStreamToDownloads(
                displayName = file.name,
                mimeType = mimeType,
                sizeBytes = fileSize
            ) { out ->
                FileInputStream(file).use { input ->
                    input.copyTo(out)
                }
            }
        } else {
            val moviesDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                ?: return@withContext null
            if (!moviesDir.exists()) moviesDir.mkdirs()
            val dest = File(moviesDir, file.name)
            file.copyTo(dest, overwrite = true)
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(dest.absolutePath),
                arrayOf(mimeType),
                null
            )
            Uri.fromFile(dest)
        }
    }

    suspend fun saveClipToDownloads(exportedClip: ExportedClip): Uri? = withContext(Dispatchers.IO) {
        val format = exportedClip.containerFormat
        val file = resolveOwnedExportFile(exportedClip.filePath)
            ?: exportedClip.filePath.takeIf { it.isNotBlank() }?.let { File(it) }
        val safeBase = exportedClip.title
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(32)
            .ifBlank { "Aldi_AI_Clip" }
        val displayName = "${safeBase}_${System.currentTimeMillis() % 100_000}.${format.extension}"

        if (file != null && file.exists() && file.length() > 0L) {
            return@withContext saveStreamToDownloads(
                displayName = displayName,
                mimeType = format.mimeType,
                sizeBytes = file.length()
            ) { out ->
                FileInputStream(file).use { input ->
                    input.copyTo(out)
                }
            }
        }
        val galleryUri = exportedClip.galleryUri?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
            ?: return@withContext null
        return@withContext saveStreamToDownloads(
            displayName = displayName,
            mimeType = format.mimeType,
            sizeBytes = exportedClip.fileSizeBytes.takeIf { it > 0L }
        ) { out ->
            context.contentResolver.openInputStream(galleryUri)?.use { input ->
                input.copyTo(out)
            } ?: throw IllegalStateException("Sumber video belum dapat diakses.")
        }
    }

    suspend fun copyClipToUri(exportedClip: ExportedClip, destinationUri: Uri): Boolean = withContext(Dispatchers.IO) {
        val file = resolveOwnedExportFile(exportedClip.filePath)
            ?: exportedClip.filePath.takeIf { it.isNotBlank() }?.let { File(it) }
        runCatching {
            val out = context.contentResolver.openOutputStream(destinationUri) ?: return@runCatching false
            out.use { dest ->
                if (file != null && file.exists() && file.length() > 0L) {
                    FileInputStream(file).use { input ->
                        input.copyTo(dest)
                    }
                } else {
                    val galleryUri = exportedClip.galleryUri?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
                        ?: return@runCatching false
                    context.contentResolver.openInputStream(galleryUri)?.use { input ->
                        input.copyTo(dest)
                    } ?: return@runCatching false
                }
                dest.flush()
            }
            true
        }.getOrDefault(false)
    }

    suspend fun saveWebBlobBytesToDevice(
        bytes: ByteArray,
        rawFileName: String,
        mimeType: String
    ): Uri? = withContext(Dispatchers.IO) {
        if (bytes.isEmpty()) return@withContext null
        val cleanMime = mimeType.substringBefore(';').trim().ifBlank { "video/webm" }
        val defaultExt = when {
            cleanMime.contains("mp4") -> ".mp4"
            cleanMime.contains("subrip") || cleanMime.contains("text/plain") -> ".srt"
            else -> ".webm"
        }
        val cleanName = rawFileName
            .replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
            .take(48)
            .ifBlank { "aldi_ai_clip_${System.currentTimeMillis()}$defaultExt" }
        val finalName = if (cleanName.contains('.')) cleanName else "$cleanName$defaultExt"

        saveStreamToDownloads(
            displayName = finalName,
            mimeType = cleanMime,
            sizeBytes = bytes.size.toLong()
        ) { out ->
            out.write(bytes)
        }
    }

    private fun saveStreamToDownloads(
        displayName: String,
        mimeType: String,
        sizeBytes: Long?,
        writer: (java.io.OutputStream) -> Unit
    ): Uri? {
        val nowSec = System.currentTimeMillis() / 1000L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val mediaStoreUri = runCatching {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AIClipper")
                    put(MediaStore.Downloads.DATE_ADDED, nowSec)
                    put(MediaStore.Downloads.DATE_MODIFIED, nowSec)
                    if (sizeBytes != null && sizeBytes > 0L) {
                        put(MediaStore.Downloads.SIZE, sizeBytes)
                    }
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return@runCatching null
                try {
                    val out = resolver.openOutputStream(uri)
                        ?: throw IllegalStateException("Folder Downloads sedang tidak tersedia.")
                    out.use { stream ->
                        writer(stream)
                        stream.flush()
                    }
                    val finishValues = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                        put(MediaStore.Downloads.DATE_MODIFIED, System.currentTimeMillis() / 1000L)
                    }
                    resolver.update(uri, finishValues, null, null)
                    runCatching { resolver.notifyChange(uri, null) }
                    uri
                } catch (t: Throwable) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw t
                }
            }.getOrNull()
            if (mediaStoreUri != null) {
                return mediaStoreUri
            }
        }

        val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads")
        if (!downloadsDir.exists()) downloadsDir.mkdirs()
        val dest = File(downloadsDir, displayName)
        return runCatching {
            FileOutputStream(dest).use { stream ->
                writer(stream)
                stream.flush()
            }
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(dest.absolutePath),
                arrayOf(mimeType),
                null
            )
            Uri.fromFile(dest)
        }.getOrNull()
    }

    fun formatSrtTimestamp(ms: Long): String {
        val safeMs = ms.coerceAtLeast(0L)
        val hours = safeMs / 3_600_000L
        val minutes = (safeMs % 3_600_000L) / 60_000L
        val seconds = (safeMs % 60_000L) / 1_000L
        val millis = safeMs % 1_000L
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, minutes, seconds, millis)
    }

    fun buildSrtContent(segment: ClipSegment): String {
        val cues = if (segment.subtitleCues.isNotEmpty()) {
            segment.subtitleCues
        } else {
            val fallbackText = segment.hookLine.trim()
                .ifBlank { segment.captionText.trim() }
                .ifBlank { segment.title.trim() }
            listOf(
                com.example.domain.model.SubtitleCue(
                    startMs = 0L,
                    endMs = segment.durationMs.coerceAtLeast(2_000L),
                    text = fallbackText
                )
            )
        }
        return buildString {
            cues.forEachIndexed { idx, cue ->
                val start = cue.startMs.coerceAtLeast(0L)
                val end = cue.endMs.coerceAtLeast(start + 300L)
                append(idx + 1).append('\n')
                append(formatSrtTimestamp(start))
                append(" --> ")
                append(formatSrtTimestamp(end))
                append('\n')
                append(cue.text.trim().ifBlank { "…" }).append("\n\n")
            }
        }
    }

    suspend fun saveSubtitleSrtToDownloads(segment: ClipSegment): Uri? = withContext(Dispatchers.IO) {
        val srtText = buildSrtContent(segment)
        val bytes = srtText.toByteArray(Charsets.UTF_8)
        val safeBase = segment.title
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(32)
            .ifBlank { "subtitle" }
        val fileName = "${safeBase}_${System.currentTimeMillis() % 100_000}.srt"
        saveStreamToDownloads(
            displayName = fileName,
            mimeType = "application/x-subrip",
            sizeBytes = bytes.size.toLong()
        ) { out ->
            out.write(bytes)
        }
    }

    suspend fun writeSrtToUri(segment: ClipSegment, destinationUri: Uri): Boolean = withContext(Dispatchers.IO) {
        val bytes = buildSrtContent(segment).toByteArray(Charsets.UTF_8)
        runCatching {
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: return@runCatching false
            true
        }.getOrDefault(false)
    }

    fun getShareableSrtUri(segment: ClipSegment): Uri? {
        return runCatching {
            val clipsDir = File(context.filesDir, "clips").apply {
                if (!exists()) mkdirs()
            }
            val safeBase = segment.title
                .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                .take(28)
                .ifBlank { "subtitle" }
            val srtFile = File(clipsDir, "${safeBase}.srt")
            srtFile.writeText(buildSrtContent(segment), Charsets.UTF_8)
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                srtFile
            )
        }.getOrNull()
    }

    fun getShareableUri(exportedClip: ExportedClip): Uri? {
        val file = resolveOwnedExportFile(exportedClip.filePath) ?: return null
        if (!file.exists()) return null
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun resolveDisplayName(uri: Uri): String {
        val raw = queryDisplayName(context.contentResolver, uri)
            ?: uri.lastPathSegment?.substringBefore('?')?.ifBlank { null }
            ?: "Video_Klip"
        return raw.substringBeforeLast('.').ifBlank { raw }
    }

    private fun queryDisplayName(resolver: ContentResolver, uri: Uri): String? {
        return runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull()
    }

    private fun queryOpenableSize(resolver: ContentResolver, uri: Uri): Long? {
        return runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getLong(idx) else null
            }
        }.getOrNull()?.takeIf { it > 0L }
    }
}
