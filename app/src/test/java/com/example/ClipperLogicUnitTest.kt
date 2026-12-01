package com.example

import com.example.data.ai.PlaceholderAiClipperRepository
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.network.SocialLinkResolver
import com.example.data.network.UrlSecurityValidator
import com.example.domain.model.AspectRatioPreset
import com.example.domain.model.CaptionTone
import com.example.domain.model.ClipSegment
import com.example.domain.model.ExportQuality
import com.example.domain.model.HookOverlayStyle
import com.example.domain.model.MusicMood
import com.example.domain.model.SocialSourcePlatform
import com.example.domain.model.TargetPlatform
import com.example.domain.model.VideoTransitionStyle
import com.example.media.AudioMoodAnalyzer
import com.example.media.RoyaltyFreeMusicCatalog
import com.example.media.VideoTransitionEffects
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipperLogicUnitTest {

    @Test
    fun audioMoodAnalyzerDetectsMoodAndBpm() {
        val summary = AudioMoodAnalyzer.buildSummary(
            telemetry = AudioMoodAnalyzer.RawAudioTelemetry(
                hasAudioTrack = true,
                sampleRateHz = 44100,
                channelCount = 2,
                dynamicVariance = 0.55f
            ),
            clipDurationMs = 10_000L,
            tone = CaptionTone.ENERGETIC,
            targetPlatform = TargetPlatform.REELS_TIKTOK,
            focusTopic = "momen seru"
        )

        assertEquals(MusicMood.UPBEAT, summary.detectedMood)
        assertTrue(summary.estimatedBpm >= 112)
        assertTrue(summary.energyPercent >= 70)
        assertTrue(summary.analysisSummary.contains("44kHz"))
    }

    @Test
    fun royaltyFreeMusicCatalogRanksAndParsesCustomUrl() {
        val topUpbeat = RoyaltyFreeMusicCatalog.rankForMoodAndBpm(MusicMood.UPBEAT, 122).first()
        assertEquals(MusicMood.UPBEAT, topUpbeat.mood)

        val custom = RoyaltyFreeMusicCatalog.buildCustomUrlTrack("example.com/music/my_beat.mp3")
        assertNotNull(custom)
        assertTrue(custom!!.isCustomUrl)
        assertEquals("https://example.com/music/my_beat.mp3", custom.audioUrl)
    }

    @Test
    fun placeholderAiRecommendsMusicTracks() = runBlocking {
        val repo = PlaceholderAiClipperRepository()
        val audioSummary = AudioMoodAnalyzer.buildSummary(
            telemetry = AudioMoodAnalyzer.RawAudioTelemetry(hasAudioTrack = true, dynamicVariance = 0.2f),
            clipDurationMs = 20_000L,
            tone = CaptionTone.EDUCATIONAL,
            targetPlatform = TargetPlatform.YOUTUBE_SHORTS,
            focusTopic = "tips editing"
        )
        val musicResult = repo.recommendMusicForClip(
            audioAnalysis = audioSummary,
            clipTitle = "Tips Editing Cepat",
            focusTopic = "tips editing"
        )
        assertTrue(musicResult.isPlaceholderMode)
        assertTrue(musicResult.recommendedTracks.isNotEmpty())
        assertTrue(musicResult.recommendedTracks.first().rationale.contains("[Sampel AI]"))
    }

    @Test
    fun clipSegmentEntityRoundtripPreservesAllNewFields() {
        val segment = ClipSegment(
            id = 42L,
            projectId = 7L,
            title = "Klip Test",
            hookLine = "Hook 3 Detik Pertama!",
            viralScore = 96,
            rationale = "Top",
            captionText = "Caption",
            hashtags = "#test",
            startMs = 1_000L,
            endMs = 15_000L,
            aspectRatio = AspectRatioPreset.PORTRAIT_4_5,
            showIntroHook = true,
            hookDurationMs = 3_000L,
            hookOverlayStyle = HookOverlayStyle.CYBER_BANNER,
            transitionStyle = VideoTransitionStyle.SLIDE,
            transitionDurationMs = 1_000L,
            selectedMusicTrackId = "rf_neon_pulse",
            selectedMusicTitle = "Neon Horizon Pulse",
            selectedMusicUrl = "synth://rf_neon_pulse",
            musicVolume = 0.45f,
            audioMoodLabel = "Upbeat / Enerjik",
            audioBpm = 124,
            exportQuality = ExportQuality.HD_720P
        )

        val roundtrip = segment.toEntity().toDomain()
        assertEquals(AspectRatioPreset.PORTRAIT_4_5, roundtrip.aspectRatio)
        assertEquals(ExportQuality.HD_720P, roundtrip.exportQuality)
        assertEquals(segment.showIntroHook, roundtrip.showIntroHook)
        assertEquals(segment.hookDurationMs, roundtrip.hookDurationMs)
        assertEquals(segment.hookOverlayStyle, roundtrip.hookOverlayStyle)
        assertEquals(VideoTransitionStyle.SLIDE, roundtrip.transitionStyle)
        assertEquals(1_000L, roundtrip.transitionDurationMs)
        assertEquals(segment.selectedMusicTrackId, roundtrip.selectedMusicTrackId)
        assertEquals(segment.selectedMusicTitle, roundtrip.selectedMusicTitle)
        assertEquals(segment.selectedMusicUrl, roundtrip.selectedMusicUrl)
        assertEquals(segment.musicVolume, roundtrip.musicVolume, 0.001f)
        assertEquals(segment.audioMoodLabel, roundtrip.audioMoodLabel)
        assertEquals(segment.audioBpm, roundtrip.audioBpm)
    }

    @Test
    fun videoTransitionEffectsBuildsExpectedGpuEffects() {
        assertTrue(
            VideoTransitionEffects.buildEffects(
                style = VideoTransitionStyle.NONE,
                transitionDurationMs = 600L,
                clipDurationMs = 8_000L
            ).isEmpty()
        )
        assertEquals(
            1,
            VideoTransitionEffects.buildEffects(
                style = VideoTransitionStyle.FADE,
                transitionDurationMs = 600L,
                clipDurationMs = 8_000L
            ).size
        )
        assertEquals(
            2,
            VideoTransitionEffects.buildEffects(
                style = VideoTransitionStyle.SLIDE,
                transitionDurationMs = 600L,
                clipDurationMs = 8_000L
            ).size
        )
        assertEquals(
            2,
            VideoTransitionEffects.buildEffects(
                style = VideoTransitionStyle.DISSOLVE,
                transitionDurationMs = 600L,
                clipDurationMs = 8_000L
            ).size
        )
    }

    @Test
    fun verticalAspectRatiosAndResolutionsComputeValidDimensions() {
        assertEquals(1080, AspectRatioPreset.VERTICAL_9_16.targetWidth)
        assertEquals(1920, AspectRatioPreset.VERTICAL_9_16.targetHeight)
        assertEquals(1080, AspectRatioPreset.PORTRAIT_4_5.targetWidth)
        assertEquals(1350, AspectRatioPreset.PORTRAIT_4_5.targetHeight)
        assertEquals(1080, ExportQuality.HD_1080P.shortSidePx)
        assertEquals(720, ExportQuality.HD_720P.shortSidePx)
    }

    @Test
    fun socialLinkResolverExtractsUrlsAndValidatesSocialQueryDelimiters() {
        val resolver = SocialLinkResolver()
        val extracted = resolver.extractFirstUrl("Cek video keren ini (https://vt.tiktok.com/ZSexample/)!")
        assertEquals("https://vt.tiktok.com/ZSexample/", extracted)

        val messySocialUrl = "https://www.facebook.com/watch/?v=123456&tracking[0]=abc|def"
        val normalized = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(messySocialUrl)
        assertNotNull(normalized)
        assertTrue(UrlSecurityValidator.isSafeExternalHttpUrl(normalized))
        assertEquals(SocialSourcePlatform.FACEBOOK, resolver.detectPlatform(normalized!!))

        assertEquals(
            SocialSourcePlatform.YOUTUBE,
            resolver.detectPlatform("https://youtu.be/dQw4w9WgXcQ")
        )
        assertEquals(
            SocialSourcePlatform.DIRECT_LINK,
            resolver.detectPlatform("https://cdn.example.com/clip.mp4")
        )
    }

    @Test
    fun urlSecurityValidatorBlocksPrivateLocalMetadataAndUnsafeSchemes() {
        assertNotNull(UrlSecurityValidator.normalizeAndValidateExternalHttpUrl("https://youtu.be/dQw4w9WgXcQ"))
        assertNotNull(UrlSecurityValidator.normalizeAndValidateExternalHttpUrl("example.com/clip.mp4"))

        val blockedInputs = listOf(
            "http://127.0.0.1:8080/admin",
            "http://localhost/secret",
            "http://169.254.169.254/latest/meta-data/",
            "http://10.0.0.5/internal.mp4",
            "http://192.168.1.10/video.mp4",
            "http://172.16.0.1/video.mp4",
            "http://[::1]/video.mp4",
            "http://[::ffff:127.0.0.1]/video.mp4",
            "http://user:pass@example.com/video.mp4",
            "file:///data/user/0/com.aistudio.aiclipper.vkxmqz/databases/clipper.db",
            "javascript:alert(1)",
            "data:text/html,<script>alert(1)</script>"
        )
        blockedInputs.forEach { bad ->
            assertFalse("Expected blocked URL: $bad", UrlSecurityValidator.isSafeExternalHttpUrl(bad))
            assertNull("Expected music track rejection for: $bad", RoyaltyFreeMusicCatalog.buildCustomUrlTrack(bad))
            assertNull("Expected link extractor rejection for: $bad", SocialLinkResolver().extractFirstUrl(bad))
            assertNull("Expected embed rejection for: $bad", SocialLinkResolver.buildSafeEmbedUrl(bad))
        }
    }

    @Test
    fun socialLinkResolverBuildsSafeEmbedUrlsForPopularPlatforms() {
        assertEquals(
            "https://www.youtube.com/embed/dQw4w9WgXcQ?playsinline=1&rel=0",
            SocialLinkResolver.buildSafeEmbedUrl("https://youtu.be/dQw4w9WgXcQ")
        )
        assertEquals(
            "https://www.youtube.com/embed/abcXYZ12345?playsinline=1&rel=0",
            SocialLinkResolver.buildSafeEmbedUrl("https://www.youtube.com/shorts/abcXYZ12345")
        )
        assertEquals(
            "https://www.tiktok.com/embed/v2/7312345678901234567",
            SocialLinkResolver.buildSafeEmbedUrl("https://www.tiktok.com/@creator/video/7312345678901234567")
        )
        assertEquals(
            "https://www.tiktok.com/embed/v2/7312345678901234567",
            SocialLinkResolver.buildSafeEmbedUrl("https://m.tiktok.com/v/7312345678901234567.html")
        )
        assertEquals(
            "https://www.instagram.com/p/C9xYz123AbC/embed",
            SocialLinkResolver.buildSafeEmbedUrl("https://www.instagram.com/reel/C9xYz123AbC/")
        )
        assertEquals(
            "https://www.instagram.com/p/C9xYz123AbC/embed",
            SocialLinkResolver.buildSafeEmbedUrl("https://www.instagram.com/share/reel/C9xYz123AbC/")
        )
        assertNotNull(
            SocialLinkResolver.buildSafeEmbedUrl("https://www.facebook.com/share/r/1AbCdEfGh/")
        )
        assertEquals(
            "https://platform.twitter.com/embed/Tweet.html?id=1890123456789012345",
            SocialLinkResolver.buildSafeEmbedUrl("https://x.com/i/status/1890123456789012345")
        )
        assertEquals(
            "https://player.vimeo.com/video/987654321",
            SocialLinkResolver.buildSafeEmbedUrl("https://vimeo.com/987654321")
        )
    }

    @Test
    fun socialLinkResolverDetectsPlayableVideoStreamsAndRejectsHtmlPages() {
        val resolver = SocialLinkResolver()
        assertTrue(resolver.isLikelyPlayableVideoUrl("https://cdn.example.com/reel/clip.mp4?token=abc"))
        assertTrue(resolver.isLikelyPlayableVideoUrl("https://cdn.example.com/hls/playlist.m3u8"))
        assertTrue(resolver.isLikelyPlayableVideoUrl("https://cdn.example.com/video.m4v"))
        assertTrue(resolver.isLikelyPlayableVideoUrl("https://cdn.example.com/stream?mime_type=video_mp4"))
        assertTrue(resolver.isLikelyPlayableVideoUrl("https://cdn.example.com/download?format=mp4"))
        assertFalse(resolver.isLikelyPlayableVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ"))
        assertFalse(resolver.isLikelyPlayableVideoUrl("https://example.com/watch.html"))
    }

    @Test
    fun popularVideosCatalogCloudMergeFiltersUnsafeUrls() {
        val merged = com.example.data.network.PopularVideosCatalog.updateCloudCatalog(
            listOf(
                com.example.domain.model.PopularVideoItem(
                    id = "cloud_valid",
                    title = "Klip Cloud Terbaru",
                    author = "@CloudHub",
                    viewsLabel = "500K • Baru",
                    durationMs = 20_000L,
                    width = 1080,
                    height = 1920,
                    platform = SocialSourcePlatform.DIRECT_LINK,
                    streamUrl = "https://cdn.example.com/cloud_video.mp4",
                    thumbnailUrl = "https://cdn.example.com/cloud_thumb.jpg"
                ),
                com.example.domain.model.PopularVideoItem(
                    id = "cloud_unsafe",
                    title = "Unsafe Localhost",
                    author = "@Bad",
                    viewsLabel = "0",
                    durationMs = 10_000L,
                    width = 720,
                    height = 1280,
                    platform = SocialSourcePlatform.DIRECT_LINK,
                    streamUrl = "http://127.0.0.1/secret.mp4",
                    thumbnailUrl = ""
                )
            )
        )
        assertTrue(merged.any { it.id == "cloud_valid" })
        assertFalse(merged.any { it.id == "cloud_unsafe" })
        assertTrue(merged.size >= com.example.data.network.PopularVideosCatalog.defaultItems.size + 1)
    }
}
