package com.example.data.cloud

import android.graphics.Bitmap
import android.util.Base64
import com.example.data.network.UrlSecurityValidator
import com.example.domain.model.AiAnalysisResult
import com.example.domain.model.CaptionTone
import com.example.domain.model.ClipSegment
import com.example.domain.model.TargetPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min

sealed interface BackendDispatchOutcome {
    data class Completed(val analysisResult: AiAnalysisResult) : BackendDispatchOutcome
    data class AsyncAccepted(val statusNote: String, val pollUrl: String? = null) : BackendDispatchOutcome
    data class Unavailable(val reason: String) : BackendDispatchOutcome
}

class CloudBatchBackendClient {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .dns(UrlSecurityValidator.safeDns)
        .addInterceptor(UrlSecurityValidator.safeApplicationInterceptor)
        .addNetworkInterceptor(UrlSecurityValidator.safeNetworkInterceptor)
        .build()

    suspend fun dispatchBackendAnalysis(
        endpointUrl: String,
        userId: String?,
        jobId: String,
        videoTitle: String,
        sourceUri: String,
        durationMs: Long,
        width: Int,
        height: Int,
        targetPlatform: TargetPlatform,
        sampleFrames: List<Bitmap>
    ): BackendDispatchOutcome = withContext(Dispatchers.IO) {
        val safeEndpoint = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(endpointUrl)
            ?.takeIf { it.lowercase().startsWith("https://") }
            ?: return@withContext BackendDispatchOutcome.Unavailable(
                "Endpoint backend tidak memakai HTTPS publik yang valid."
            )

        val encodedFrames = JSONArray().apply {
            sampleFrames.take(3).forEach { bmp ->
                val compact = scaleBitmapForCloudUpload(bmp)
                val out = ByteArrayOutputStream()
                compact.compress(Bitmap.CompressFormat.JPEG, 65, out)
                put(Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP))
            }
        }

        val payload = JSONObject().apply {
            put("jobId", jobId)
            if (!userId.isNullOrBlank()) {
                put("userId", userId)
            }
            put("videoTitle", videoTitle.take(200))
            put("sourceUri", sourceUri.take(1000))
            put("durationMs", durationMs)
            put("width", width)
            put("height", height)
            put("targetPlatform", targetPlatform.name)
            put("framesBase64", encodedFrames)
        }

        runCatching {
            val request = Request.Builder()
                .url(safeEndpoint)
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .header("Accept", "application/json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string()?.take(512_000).orEmpty()
                if (response.code == 202) {
                    val json = runCatching { JSONObject(rawBody) }.getOrNull()
                    val statusNote = json?.optString("message")
                        ?.takeIf { it.isNotBlank() }
                        ?: "Video diunggah ke server backend & sedang dianalisis…"
                    val pollUrl = json?.optString("statusUrl")
                        ?.let { UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(it) }
                        ?.takeIf { it.lowercase().startsWith("https://") }
                    return@use BackendDispatchOutcome.AsyncAccepted(
                        statusNote = statusNote,
                        pollUrl = pollUrl
                    )
                }

                if (!response.isSuccessful) {
                    return@use BackendDispatchOutcome.Unavailable(
                        "Server backend mengembalikan status ${response.code}; beralih ke Cloud Gemini AI."
                    )
                }

                val json = JSONObject(rawBody)
                val parsedClips = parseClipsFromJson(
                    clipsArray = json.optJSONArray("clips"),
                    videoTitle = videoTitle,
                    durationMs = durationMs,
                    targetPlatform = targetPlatform
                )
                if (parsedClips != null) {
                    BackendDispatchOutcome.Completed(parsedClips)
                } else {
                    val statusValue = json.optString("status").lowercase()
                    if (statusValue == "accepted" || statusValue == "queued" || statusValue == "processing" || statusValue == "analyzing") {
                        val pollUrl = json.optString("statusUrl")
                            .let { UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(it) }
                            ?.takeIf { it.lowercase().startsWith("https://") }
                        BackendDispatchOutcome.AsyncAccepted(
                            statusNote = json.optString("message")
                                .ifBlank { "Backend cloud sedang memproses video ini…" },
                            pollUrl = pollUrl
                        )
                    } else {
                        BackendDispatchOutcome.Unavailable(
                            "Respons backend tidak berisi daftar klip; beralih ke Cloud Gemini AI."
                        )
                    }
                }
            }
        }.getOrElse {
            BackendDispatchOutcome.Unavailable(
                "Backend webhook belum merespons; melanjutkan via Cloud Gemini AI."
            )
        }
    }

    suspend fun pollBackendStatus(
        pollUrl: String,
        videoTitle: String,
        durationMs: Long,
        targetPlatform: TargetPlatform
    ): BackendDispatchOutcome = withContext(Dispatchers.IO) {
        val safeUrl = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(pollUrl)
            ?.takeIf { it.lowercase().startsWith("https://") }
            ?: return@withContext BackendDispatchOutcome.Unavailable("URL status backend tidak valid.")

        runCatching {
            val request = Request.Builder()
                .url(safeUrl)
                .get()
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@use BackendDispatchOutcome.Unavailable("Status backend HTTP ${response.code}.")
                }
                val json = JSONObject(response.body?.string()?.take(512_000).orEmpty())
                val parsed = parseClipsFromJson(
                    clipsArray = json.optJSONArray("clips"),
                    videoTitle = videoTitle,
                    durationMs = durationMs,
                    targetPlatform = targetPlatform
                )
                if (parsed != null) {
                    BackendDispatchOutcome.Completed(parsed)
                } else {
                    val status = json.optString("status").lowercase()
                    if (status == "failed") {
                        BackendDispatchOutcome.Unavailable(
                            json.optString("message").ifBlank { "Backend membutuhkan proses ulang." }
                        )
                    } else {
                        BackendDispatchOutcome.AsyncAccepted(
                            statusNote = json.optString("message")
                                .ifBlank { "Menunggu hasil analisis AI dari backend…" },
                            pollUrl = safeUrl
                        )
                    }
                }
            }
        }.getOrElse {
            BackendDispatchOutcome.AsyncAccepted(
                statusNote = "Menunggu pembaruan backend cloud…",
                pollUrl = safeUrl
            )
        }
    }

    private fun parseClipsFromJson(
        clipsArray: JSONArray?,
        videoTitle: String,
        durationMs: Long,
        targetPlatform: TargetPlatform
    ): AiAnalysisResult? {
        if (clipsArray == null || clipsArray.length() == 0) return null
        val safeDuration = max(durationMs, 6_000L)
        val maxClipMs = targetPlatform.maxRecommendedSec * 1000L
        val segments = mutableListOf<ClipSegment>()
        for (i in 0 until minOf(clipsArray.length(), 10)) {
            val obj = clipsArray.optJSONObject(i) ?: continue
            val rawStart = obj.optLong("startMs", 0L).coerceIn(0L, (safeDuration - 2_000L).coerceAtLeast(0L))
            val rawEnd = obj.optLong("endMs", min(safeDuration, rawStart + maxClipMs))
            val clampedEnd = rawEnd
                .coerceAtLeast(min(safeDuration, rawStart + 2_500L))
                .coerceAtMost(min(safeDuration, rawStart + maxClipMs))
            segments += ClipSegment(
                projectId = 0L,
                title = obj.optString("title").ifBlank { "Klip Cloud #${i + 1}" },
                hookLine = obj.optString("hookLine").ifBlank { "Sorotan utama dari $videoTitle" },
                viralScore = obj.optInt("viralScore", 90).coerceIn(60, 99),
                rationale = obj.optString("rationale").ifBlank { "Dianalisis oleh backend Cloud AI." },
                captionText = obj.optString("captionText").ifBlank { "Momen terbaik dari $videoTitle." },
                hashtags = obj.optString("hashtags").ifBlank { "#AldiAIClipper #Shorts #Reels" },
                startMs = rawStart,
                endMs = clampedEnd,
                aspectRatio = targetPlatform.defaultRatio,
                tone = CaptionTone.ENERGETIC,
                showSubtitles = true,
                isPlaceholderAi = false
            )
        }
        if (segments.isEmpty()) return null
        return AiAnalysisResult(
            isPlaceholderMode = false,
            noticeMessage = "Analisis backend Cloud selesai: ${segments.size} klip ditemukan.",
            detectedClips = segments.sortedByDescending { it.viralScore }
        )
    }

    private fun scaleBitmapForCloudUpload(bmp: Bitmap): Bitmap {
        val maxDim = max(bmp.width, bmp.height)
        if (maxDim <= 360) return bmp
        val scale = 360f / maxDim.toFloat()
        return Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * scale).toInt().coerceAtLeast(1),
            (bmp.height * scale).toInt().coerceAtLeast(1),
            true
        )
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
