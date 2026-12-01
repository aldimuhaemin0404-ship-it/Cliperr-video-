package com.example.data.network

import android.net.Uri
import com.example.domain.model.ResolvedSocialVideo
import com.example.domain.model.SocialSourcePlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

class SocialLinkResolver(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .dns(UrlSecurityValidator.safeDns)
        .addInterceptor(UrlSecurityValidator.safeApplicationInterceptor)
        .addNetworkInterceptor(UrlSecurityValidator.safeNetworkInterceptor)
        .build()
) {
    companion object {
        private const val MOBILE_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

        private val URL_EXTRACT_REGEX = Regex("""https?://[^\s<>"'\]\)]+""", RegexOption.IGNORE_CASE)

        private val DIRECT_VIDEO_EXTENSIONS = listOf(".mp4", ".mov", ".webm", ".mkv", ".m4v", ".m3u8", ".mpd")

        fun buildSafeEmbedUrl(rawUrl: String?): String? {
            val normalized = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(rawUrl) ?: return null
            val uri = runCatching { URI(normalized) }.getOrNull() ?: return null
            val host = uri.host.orEmpty().lowercase(Locale.ROOT)
                .removePrefix("www.")
                .removePrefix("m.")
            val segments = uri.path.orEmpty().trim('/').split('/').filter { it.isNotBlank() }

            val candidate: String? = when {
                host == "youtu.be" -> {
                    val id = segments.firstOrNull()?.takeIf { it.matches(Regex("^[a-zA-Z0-9_-]{6,20}$")) }
                    id?.let { "https://www.youtube.com/embed/$it?playsinline=1&rel=0" }
                }
                host.contains("youtube.com") || host.contains("youtube-nocookie.com") -> {
                    val id = when (segments.firstOrNull()) {
                        "shorts", "embed", "live" -> segments.getOrNull(1)
                        else -> extractQueryParam(uri.rawQuery, "v")
                    }?.takeIf { it.matches(Regex("^[a-zA-Z0-9_-]{6,20}$")) }
                    id?.let { "https://www.youtube.com/embed/$it?playsinline=1&rel=0" }
                }
                host.contains("vimeo.com") -> {
                    val id = segments.lastOrNull()?.takeIf { it.matches(Regex("^[0-9]{5,15}$")) }
                    id?.let { "https://player.vimeo.com/video/$it" }
                }
                host.contains("tiktok.com") -> {
                    val videoIdx = segments.indexOf("video")
                    val id = when {
                        videoIdx >= 0 -> segments.getOrNull(videoIdx + 1)
                        segments.firstOrNull() == "v" -> segments.getOrNull(1)?.substringBefore(".html")
                        else -> null
                    }
                    id?.takeIf { it.matches(Regex("^[0-9]{10,24}$")) }
                        ?.let { "https://www.tiktok.com/embed/v2/$it" }
                }
                host.contains("instagram.com") -> {
                    val kind = segments.firstOrNull()
                    val code = when {
                        kind == "reel" || kind == "reels" || kind == "p" || kind == "tv" -> segments.getOrNull(1)
                        kind == "share" && (segments.getOrNull(1) == "reel" || segments.getOrNull(1) == "p") -> segments.getOrNull(2)
                        else -> null
                    }
                    code?.takeIf { it.matches(Regex("^[a-zA-Z0-9_-]{5,30}$")) }
                        ?.let { "https://www.instagram.com/p/$it/embed" }
                }
                host.contains("facebook.com") || host == "fb.watch" || host == "fb.com" -> {
                    val isVideoPath = host == "fb.watch" ||
                        segments.any { it == "videos" || it == "reel" || it == "reels" || it == "watch" } ||
                        (segments.firstOrNull() == "share" && segments.getOrNull(1) in setOf("v", "r")) ||
                        normalized.contains("watch", ignoreCase = true)
                    if (isVideoPath) {
                        val encodedTarget = URLEncoder.encode(normalized, "UTF-8")
                        "https://www.facebook.com/plugins/video.php?href=$encodedTarget&show_text=false"
                    } else {
                        null
                    }
                }
                host == "x.com" || host.endsWith(".x.com") || host.contains("twitter.com") -> {
                    val statusIdx = segments.indexOf("status")
                    val statusId = if (statusIdx >= 0) segments.getOrNull(statusIdx + 1) else null
                    statusId?.takeIf { it.matches(Regex("^[0-9]{8,25}$")) }
                        ?.let { "https://platform.twitter.com/embed/Tweet.html?id=$it" }
                }
                else -> null
            }

            return candidate?.let { UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(it) }
        }

        private fun extractQueryParam(rawQuery: String?, key: String): String? {
            if (rawQuery.isNullOrBlank()) return null
            return rawQuery.split('&').firstNotNullOfOrNull { pair ->
                val parts = pair.split('=', limit = 2)
                if (parts.firstOrNull() == key) parts.getOrNull(1)?.takeIf { it.isNotBlank() } else null
            }
        }
    }

    fun extractFirstUrl(rawText: String): String? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null
        val match = URL_EXTRACT_REGEX.find(trimmed)?.value
        val candidate = if (match != null) {
            match.trimEnd('.', ',', ';', '!', '?', ')', ']', '"', '\'')
        } else {
            val firstToken = trimmed.split(Regex("""\s+""")).firstOrNull {
                it.contains('.') && !it.contains(':')
            }
            if (firstToken != null) {
                "https://${firstToken.trimEnd('.', ',', ';', '!', '?', ')', ']', '"', '\'')}"
            } else {
                return null
            }
        }
        return UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(candidate)
    }

    fun detectPlatform(url: String): SocialSourcePlatform {
        val rawHost = runCatching { java.net.URI(url).host }.getOrNull()
            ?: runCatching { Uri.parse(url)?.host }.getOrNull()
            ?: ""
        val host = rawHost.lowercase(Locale.ROOT)
            .removePrefix("www.")
            .removePrefix("m.")

        val lowerUrl = url.lowercase(Locale.ROOT)
        return when {
            host.contains("youtube.com") || host.contains("youtu.be") -> SocialSourcePlatform.YOUTUBE
            host.contains("tiktok.com") -> SocialSourcePlatform.TIKTOK
            host.contains("instagram.com") || host.contains("instagr.am") -> SocialSourcePlatform.INSTAGRAM
            host.contains("facebook.com") || host.contains("fb.watch") || host.contains("fb.com") -> SocialSourcePlatform.FACEBOOK
            host == "x.com" || host.endsWith(".x.com") || host.contains("twitter.com") || host == "t.co" -> SocialSourcePlatform.X_TWITTER
            host.contains("threads.net") -> SocialSourcePlatform.THREADS
            host.contains("vimeo.com") -> SocialSourcePlatform.VIMEO
            DIRECT_VIDEO_EXTENSIONS.any { lowerUrl.substringBefore('?').endsWith(it) } -> SocialSourcePlatform.DIRECT_LINK
            else -> SocialSourcePlatform.OTHER_SOCIAL
        }
    }

    suspend fun resolveLink(rawInput: String): ResolvedSocialVideo = withContext(Dispatchers.IO) {
        val extractedUrl = extractFirstUrl(rawInput)
            ?: throw IllegalArgumentException("Masukkan tautan URL video yang valid (YouTube, TikTok, Instagram, Facebook, X, atau URL .mp4/.m3u8).")

        val initialPlatform = detectPlatform(extractedUrl)

        // 1. Check if URL itself is a direct video stream via extension or Content-Type
        val headInfo = inspectUrlHeaders(extractedUrl)
        val finalUrl = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(headInfo.finalUrl)
            ?: extractedUrl
        val resolvedPlatform = detectPlatform(finalUrl).let {
            if (it == SocialSourcePlatform.OTHER_SOCIAL && initialPlatform != SocialSourcePlatform.OTHER_SOCIAL) {
                initialPlatform
            } else {
                it
            }
        }

        if (headInfo.isDirectVideo) {
            val fileName = Uri.parse(finalUrl).lastPathSegment
                ?.substringBefore('?')
                ?.substringBeforeLast('.')
                ?.ifBlank { null }
                ?: "Video_${resolvedPlatform.displayName}"
            return@withContext ResolvedSocialVideo(
                originalUrl = extractedUrl,
                resolvedPageUrl = finalUrl,
                platform = if (resolvedPlatform == SocialSourcePlatform.OTHER_SOCIAL) {
                    SocialSourcePlatform.DIRECT_LINK
                } else {
                    resolvedPlatform
                },
                title = fileName,
                playableStreamUrl = finalUrl,
                statusNote = "Stream video langsung terdeteksi dan siap diputar serta dipotong oleh Media3."
            )
        }

        // 2. Fetch HTML OpenGraph/JSON-LD first (may also follow short-link redirects like vt.tiktok.com / fb.watch)
        val htmlMeta = fetchHtmlMetadata(finalUrl)
        val effectivePageUrl = htmlMeta.resolvedPageUrl
            ?.let { UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(it) }
            ?: finalUrl
        val effectivePlatform = detectPlatform(effectivePageUrl).let {
            if (it == SocialSourcePlatform.OTHER_SOCIAL && resolvedPlatform != SocialSourcePlatform.OTHER_SOCIAL) {
                resolvedPlatform
            } else {
                it
            }
        }
        val oEmbed = fetchOEmbedIfSupported(effectivePageUrl, effectivePlatform)
            ?: if (effectivePageUrl != finalUrl) fetchOEmbedIfSupported(finalUrl, resolvedPlatform) else null

        val candidateStream = htmlMeta.videoStreamUrl
            ?.let { UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(it) }
            ?.takeIf { candidate ->
                verifyPlayableVideoStream(candidate).isDirectVideo
            }

        val cleanedHtmlTitle = htmlMeta.title
            ?.takeIf { it.isNotBlank() }
            ?.takeUnless { raw ->
                val normalized = raw.trim().lowercase(Locale.ROOT)
                normalized == "tiktok - make your day" ||
                    normalized == "tiktok" ||
                    normalized == "instagram" ||
                    normalized == "facebook" ||
                    normalized == "x" ||
                    normalized == "twitter"
            }

        val resolvedTitle = oEmbed?.title?.takeIf { it.isNotBlank() }
            ?: cleanedHtmlTitle
            ?: "Video ${effectivePlatform.displayName}"

        val resolvedAuthor = oEmbed?.authorName?.takeIf { it.isNotBlank() }
            ?: htmlMeta.authorName?.takeIf { it.isNotBlank() }

        val resolvedThumb = oEmbed?.thumbnailUrl
            ?.let { UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(it) }
            ?: htmlMeta.thumbnailUrl?.let { UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(it) }
            ?: extractYoutubeFallbackThumbnail(effectivePageUrl, effectivePlatform)

        val resolvedWidth = oEmbed?.width ?: htmlMeta.width ?: if (effectivePlatform == SocialSourcePlatform.YOUTUBE) 1280 else 1080
        val resolvedHeight = oEmbed?.height ?: htmlMeta.height ?: if (effectivePlatform == SocialSourcePlatform.YOUTUBE) 720 else 1920
        val resolvedDuration = (oEmbed?.durationSec ?: htmlMeta.durationSec)?.let { it * 1000L } ?: 60_000L

        val statusNote = if (candidateStream != null) {
            "Stream video dari ${effectivePlatform.displayName} siap diputar, dipotong, dan diekspor langsung ke Galeri."
        } else {
            "Tautan ${effectivePlatform.displayName} siap dibuka langsung di aplikasi atau browser. Untuk merender & mengekspor ke Galeri, tempel URL video langsung (.mp4 / .m3u8) atau tautkan file video dari galeri HP."
        }

        ResolvedSocialVideo(
            originalUrl = extractedUrl,
            resolvedPageUrl = effectivePageUrl,
            platform = effectivePlatform,
            title = resolvedTitle,
            authorName = resolvedAuthor,
            thumbnailUrl = resolvedThumb,
            playableStreamUrl = candidateStream,
            durationMs = resolvedDuration,
            width = resolvedWidth,
            height = resolvedHeight,
            statusNote = statusNote
        )
    }

    private data class UrlHeaderInfo(
        val finalUrl: String,
        val contentType: String,
        val isDirectVideo: Boolean
    )

    private fun isNonVideoErrorBody(contentType: String): Boolean {
        return contentType.contains("text/html") ||
            contentType.contains("application/xhtml") ||
            contentType.contains("application/json") ||
            contentType.contains("text/plain")
    }

    private fun isDirectVideoHeaderMatch(
        resolvedUrl: String,
        contentType: String,
        contentDisposition: String
    ): Boolean {
        if (isNonVideoErrorBody(contentType)) return false
        val normalizedUrl = resolvedUrl.lowercase(Locale.ROOT).substringBefore('?')
        val normalizedDisp = contentDisposition.lowercase(Locale.ROOT)
        return contentType.startsWith("video/") ||
            contentType.contains("mpegurl") ||
            contentType.contains("dash+xml") ||
            contentType.contains("octet-stream") ||
            DIRECT_VIDEO_EXTENSIONS.any { ext ->
                normalizedUrl.endsWith(ext) || normalizedDisp.contains(ext)
            } ||
            isLikelyPlayableVideoUrl(resolvedUrl)
    }

    private fun inspectUrlHeaders(url: String): UrlHeaderInfo {
        if (!UrlSecurityValidator.isSafeExternalHttpUrl(url)) {
            return UrlHeaderInfo(finalUrl = url, contentType = "", isDirectVideo = false)
        }

        val headResult = runCatching {
            val request = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", MOBILE_USER_AGENT)
                .header("Accept", "*/*")
                .build()
            client.newCall(request).execute().use { response ->
                val resolvedUrl = response.request.url.toString()
                if (!UrlSecurityValidator.isSafeExternalHttpUrl(resolvedUrl)) {
                    return@use null
                }
                val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.ROOT)
                val contentDisposition = response.header("Content-Disposition").orEmpty()
                if (response.isSuccessful) {
                    val isVideo = isDirectVideoHeaderMatch(resolvedUrl, contentType, contentDisposition)
                    UrlHeaderInfo(resolvedUrl, contentType, isVideo)
                } else {
                    null
                }
            }
        }.getOrNull()

        if (headResult != null && headResult.isDirectVideo) return headResult

        return verifyPlayableVideoStream(url)
    }

    private fun verifyPlayableVideoStream(url: String): UrlHeaderInfo {
        if (!UrlSecurityValidator.isSafeExternalHttpUrl(url)) {
            return UrlHeaderInfo(finalUrl = url, contentType = "", isDirectVideo = false)
        }
        return runCatching {
            val rangeRequest = Request.Builder()
                .url(url)
                .get()
                .header("Range", "bytes=0-1023")
                .header("Accept", "*/*")
                .header("Accept-Encoding", "identity")
                .header("User-Agent", MOBILE_USER_AGENT)
                .build()
            client.newCall(rangeRequest).execute().use { response ->
                val resolvedUrl = response.request.url.toString()
                if (!UrlSecurityValidator.isSafeExternalHttpUrl(resolvedUrl)) {
                    return@use UrlHeaderInfo(finalUrl = url, contentType = "", isDirectVideo = false)
                }
                if (!response.isSuccessful) {
                    return@use UrlHeaderInfo(resolvedUrl, response.header("Content-Type").orEmpty(), isDirectVideo = false)
                }
                val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.ROOT)
                val contentDisposition = response.header("Content-Disposition").orEmpty()
                val headerMatch = isDirectVideoHeaderMatch(resolvedUrl, contentType, contentDisposition)
                val bodyPreview = runCatching {
                    val bytes = ByteArray(256)
                    val read = response.body?.byteStream()?.read(bytes) ?: 0
                    if (read > 0) String(bytes, 0, read, Charsets.UTF_8).trimStart().lowercase(Locale.ROOT) else ""
                }.getOrDefault("")
                val looksLikeHtmlOrJson = bodyPreview.startsWith("<!doctype") ||
                    bodyPreview.startsWith("<html") ||
                    bodyPreview.startsWith("{")
                val isVideo = headerMatch && !looksLikeHtmlOrJson
                UrlHeaderInfo(resolvedUrl, contentType, isVideo)
            }
        }.getOrElse {
            UrlHeaderInfo(finalUrl = url, contentType = "", isDirectVideo = false)
        }
    }

    private data class OEmbedInfo(
        val title: String?,
        val authorName: String?,
        val thumbnailUrl: String?,
        val width: Int?,
        val height: Int?,
        val durationSec: Long?
    )

    private fun fetchOEmbedIfSupported(url: String, platform: SocialSourcePlatform): OEmbedInfo? {
        val encoded = URLEncoder.encode(url, "UTF-8")
        val endpoint = when (platform) {
            SocialSourcePlatform.YOUTUBE -> "https://www.youtube.com/oembed?url=$encoded&format=json"
            SocialSourcePlatform.TIKTOK -> "https://www.tiktok.com/oembed?url=$encoded"
            SocialSourcePlatform.X_TWITTER -> "https://publish.twitter.com/oembed?url=$encoded"
            SocialSourcePlatform.VIMEO -> "https://vimeo.com/api/oembed.json?url=$encoded"
            else -> return null
        }

        return runCatching {
            val request = Request.Builder()
                .url(endpoint)
                .get()
                .header("User-Agent", MOBILE_USER_AGENT)
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val json = JSONObject(body)
                val htmlTitleFallback = json.optString("html")
                    .takeIf { it.isNotBlank() }
                    ?.replace(Regex("<[^>]+>"), " ")
                    ?.replace(Regex("\\s+"), " ")
                    ?.trim()
                    ?.take(90)
                    ?.takeIf { it.isNotBlank() }
                OEmbedInfo(
                    title = json.optString("title").takeIf { it.isNotBlank() } ?: htmlTitleFallback,
                    authorName = json.optString("author_name").takeIf { it.isNotBlank() },
                    thumbnailUrl = json.optString("thumbnail_url").takeIf { it.isNotBlank() },
                    width = json.optInt("width").takeIf { it > 0 },
                    height = json.optInt("height").takeIf { it > 0 },
                    durationSec = json.optLong("duration").takeIf { it > 0L }
                )
            }
        }.getOrNull()
    }

    private data class HtmlMetadata(
        val resolvedPageUrl: String? = null,
        val title: String? = null,
        val authorName: String? = null,
        val thumbnailUrl: String? = null,
        val videoStreamUrl: String? = null,
        val width: Int? = null,
        val height: Int? = null,
        val durationSec: Long? = null
    )

    private fun fetchHtmlMetadata(url: String): HtmlMetadata {
        return runCatching {
            val request = Request.Builder()
                .url(url)
                .get()
                .header("User-Agent", MOBILE_USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .build()
            client.newCall(request).execute().use { response ->
                val finalPageUrl = response.request.url.toString()
                    .takeIf { UrlSecurityValidator.isSafeExternalHttpUrl(it) }
                if (!response.isSuccessful) return@use HtmlMetadata(resolvedPageUrl = finalPageUrl)
                val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.ROOT)
                if (!contentType.contains("text/html") && !contentType.contains("application/xhtml")) {
                    return@use HtmlMetadata(resolvedPageUrl = finalPageUrl)
                }
                val rawBytes = response.body?.byteStream()?.use { stream ->
                    val buffer = ByteArray(1024 * 1024)
                    var total = 0
                    while (total < buffer.size) {
                        val read = stream.read(buffer, total, buffer.size - total)
                        if (read <= 0) break
                        total += read
                    }
                    String(buffer, 0, total, Charsets.UTF_8)
                } ?: return@use HtmlMetadata(resolvedPageUrl = finalPageUrl)

                val title = extractMetaContent(rawBytes, "og:title")
                    ?: extractMetaContent(rawBytes, "twitter:title")
                    ?: extractHtmlTitle(rawBytes)
                val author = extractMetaContent(rawBytes, "author")
                    ?: extractMetaContent(rawBytes, "og:site_name")
                val thumbnail = extractMetaContent(rawBytes, "og:image:secure_url")
                    ?: extractMetaContent(rawBytes, "og:image")
                    ?: extractMetaContent(rawBytes, "twitter:image")

                val ogVideo = extractMetaContent(rawBytes, "og:video:secure_url")
                    ?: extractMetaContent(rawBytes, "og:video:url")
                    ?: extractMetaContent(rawBytes, "og:video")
                    ?: extractMetaContent(rawBytes, "twitter:player:stream")
                    ?: extractJsonField(rawBytes, "contentUrl")
                    ?: extractJsonField(rawBytes, "playable_url_quality_hd")
                    ?: extractJsonField(rawBytes, "playable_url")
                    ?: extractJsonField(rawBytes, "playableUrl")
                    ?: extractJsonField(rawBytes, "playbackUrl")
                    ?: extractJsonField(rawBytes, "playAddr")
                    ?: extractJsonField(rawBytes, "downloadAddr")
                    ?: extractJsonField(rawBytes, "video_url")
                    ?: extractJsonField(rawBytes, "videoUrl")
                    ?: extractJsonField(rawBytes, "mp4_url")
                    ?: extractJsonField(rawBytes, "mp4Url")
                    ?: extractJsonField(rawBytes, "hd_src")
                    ?: extractJsonField(rawBytes, "sd_src")
                    ?: extractVideoTagSrc(rawBytes)

                val width = extractMetaContent(rawBytes, "og:video:width")?.toIntOrNull()
                val height = extractMetaContent(rawBytes, "og:video:height")?.toIntOrNull()
                val duration = extractMetaContent(rawBytes, "video:duration")?.toLongOrNull()

                HtmlMetadata(
                    resolvedPageUrl = finalPageUrl,
                    title = title?.let(::decodeHtmlEntities),
                    authorName = author?.let(::decodeHtmlEntities),
                    thumbnailUrl = thumbnail?.let(::decodeHtmlEntities),
                    videoStreamUrl = ogVideo?.let(::decodeHtmlEntities),
                    width = width,
                    height = height,
                    durationSec = duration
                )
            }
        }.getOrDefault(HtmlMetadata())
    }

    private fun extractMetaContent(html: String, key: String): String? {
        val escapedKey = Regex.escape(key)
        val p1 = Regex(
            """<meta[^>]+(?:property|name)\s*=\s*["']$escapedKey["'][^>]+content\s*=\s*["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        val p2 = Regex(
            """<meta[^>]+content\s*=\s*["']([^"']+)["'][^>]+(?:property|name)\s*=\s*["']$escapedKey["']""",
            RegexOption.IGNORE_CASE
        )
        return p1.find(html)?.groupValues?.getOrNull(1)
            ?: p2.find(html)?.groupValues?.getOrNull(1)
    }

    private fun extractHtmlTitle(html: String): String? {
        val regex = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        return regex.find(html)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun extractJsonField(html: String, field: String): String? {
        val regex = Regex(""""$field"\s*:\s*"(https?:[^"]+)"""")
        return regex.find(html)?.groupValues?.getOrNull(1)
            ?.replace("\\/", "/")
            ?.replace("\\u002F", "/")
            ?.replace("\\u002f", "/")
            ?.replace("\\u003D", "=")
            ?.replace("\\u003d", "=")
            ?.replace("\\u003F", "?")
            ?.replace("\\u003f", "?")
            ?.replace("\\u0026", "&")
    }

    private fun extractYoutubeFallbackThumbnail(url: String, platform: SocialSourcePlatform): String? {
        if (platform != SocialSourcePlatform.YOUTUBE) return null
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return null
        val host = uri.host.orEmpty().lowercase(Locale.ROOT)
        val videoId = when {
            host.contains("youtu.be") -> uri.pathSegments.firstOrNull()
            uri.pathSegments.firstOrNull() == "shorts" -> uri.pathSegments.getOrNull(1)
            uri.pathSegments.firstOrNull() == "embed" -> uri.pathSegments.getOrNull(1)
            else -> uri.getQueryParameter("v")
        }?.takeIf { it.matches(Regex("^[a-zA-Z0-9_-]{6,20}$")) } ?: return null
        return "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
    }

    private fun extractVideoTagSrc(html: String): String? {
        val videoRegex = Regex("""<(?:video|source)[^>]+(?:src|data-src)\s*=\s*["'](https?://[^"']+)["']""", RegexOption.IGNORE_CASE)
        return videoRegex.find(html)?.groupValues?.getOrNull(1)
    }

    internal fun isLikelyPlayableVideoUrl(url: String): Boolean {
        val lower = url.lowercase(Locale.ROOT).substringBefore('?')
        if (lower.endsWith(".html") || lower.endsWith(".htm") || lower.contains("/embed/")) {
            return false
        }
        return DIRECT_VIDEO_EXTENSIONS.any { lower.endsWith(it) } ||
            url.contains("mime=video", ignoreCase = true) ||
            url.contains("mime_type=video", ignoreCase = true) ||
            url.contains("content_type=video", ignoreCase = true) ||
            url.contains("type=video/mp4", ignoreCase = true) ||
            url.contains("format=mp4", ignoreCase = true)
    }

    private fun decodeHtmlEntities(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("\\u0026", "&")
            .trim()
    }
}
