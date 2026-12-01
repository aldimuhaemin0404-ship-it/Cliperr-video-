package com.example

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.ClipProjectRepository
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.network.SocialLinkResolver
import com.example.domain.model.AspectRatioPreset
import com.example.domain.model.ClipProject
import com.example.domain.model.ClipSegment
import com.example.domain.model.ExportContainerFormat
import com.example.domain.model.ExportedClip
import com.example.domain.model.SocialSourcePlatform
import com.example.domain.model.SubtitleCue
import com.example.domain.model.SubtitlePosition
import com.example.domain.model.TargetPlatform
import com.example.media.VideoMediaProcessor
import com.example.ui.state.ClipperViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProStudioFeaturesTest {

    private fun waitUntil(timeoutMs: Long = 5_000L, predicate: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            if (predicate()) return
            Thread.sleep(25L)
        }
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue("Condition was not satisfied within ${timeoutMs}ms", predicate())
    }

    @Test
    fun `socialLinkResolver detects and builds embed URLs for YouTube TikTok Instagram Facebook and X`() {
        val resolver = SocialLinkResolver()

        assertEquals(SocialSourcePlatform.YOUTUBE, resolver.detectPlatform("https://youtu.be/dQw4w9WgXcQ"))
        assertEquals(SocialSourcePlatform.TIKTOK, resolver.detectPlatform("https://www.tiktok.com/@user/video/7312345678901234567"))
        assertEquals(SocialSourcePlatform.INSTAGRAM, resolver.detectPlatform("https://www.instagram.com/reel/C9xYz123AbC/"))
        assertEquals(SocialSourcePlatform.FACEBOOK, resolver.detectPlatform("https://fb.watch/abc123XYZ/"))
        assertEquals(SocialSourcePlatform.X_TWITTER, resolver.detectPlatform("https://x.com/creator/status/1840000000000000001"))

        assertEquals(
            "https://www.facebook.com/plugins/video.php?href=https%3A%2F%2Ffb.watch%2Fabc123XYZ%2F&show_text=false",
            SocialLinkResolver.buildSafeEmbedUrl("https://fb.watch/abc123XYZ/")
        )
        assertEquals(
            "https://platform.twitter.com/embed/Tweet.html?id=1840000000000000001",
            SocialLinkResolver.buildSafeEmbedUrl("https://x.com/creator/status/1840000000000000001")
        )
    }

    @Test
    fun `room v10 roundtrip preserves subtitle styling and experimental WebM container format`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ClipProjectRepository(AppDatabase.getInstance(app).clipDao())

        val segment = ClipSegment(
            projectId = 1L,
            title = "Klip WebM Styled",
            hookLine = "Hook Keren",
            viralScore = 94,
            rationale = "Test",
            captionText = "Caption",
            hashtags = "#test",
            startMs = 0L,
            endMs = 12_000L,
            aspectRatio = AspectRatioPreset.SQUARE_1_1,
            subtitleTextColorHex = "#00D4FF",
            subtitleBgColorHex = "#1E103C",
            subtitleBgAlpha = 0.45f,
            subtitlePosition = SubtitlePosition.TOP,
            containerFormat = ExportContainerFormat.WEBM_EXPERIMENTAL
        )
        val roundtrip = segment.toEntity().toDomain()
        assertEquals("#00D4FF", roundtrip.subtitleTextColorHex)
        assertEquals("#1E103C", roundtrip.subtitleBgColorHex)
        assertEquals(0.45f, roundtrip.subtitleBgAlpha, 0.001f)
        assertEquals(SubtitlePosition.TOP, roundtrip.subtitlePosition)
        assertEquals(ExportContainerFormat.WEBM_EXPERIMENTAL, roundtrip.containerFormat)

        val exportId = repo.saveExportedClip(
            ExportedClip(
                projectId = 1L,
                segmentId = 1L,
                title = "Klip WebM Export",
                filePath = "/tmp/test_clip.webm",
                fileSizeBytes = 12_345L,
                durationMs = 12_000L,
                aspectRatio = AspectRatioPreset.LANDSCAPE_16_9,
                containerFormat = ExportContainerFormat.WEBM_EXPERIMENTAL
            )
        )
        val exports = repo.allExportedClips.first()
        val loadedExport = exports.firstOrNull { it.id == exportId }
        assertNotNull(loadedExport)
        assertEquals(ExportContainerFormat.WEBM_EXPERIMENTAL, loadedExport!!.containerFormat)
        repo.deleteExportedClip(exportId)
    }

    @Test
    fun `subtitle studio multi-line editing styling and SRT export work end to end`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ClipProjectRepository(AppDatabase.getInstance(app).clipDao())
        val processor = VideoMediaProcessor(app)

        val projectId = repo.saveProjectWithSegments(
            ClipProject(
                title = "Proyek Subtitle Studio",
                sourceUri = "https://example.com/demo.mp4",
                durationMs = 30_000L,
                width = 1080,
                height = 1920,
                targetPlatform = TargetPlatform.REELS_TIKTOK,
                focusTopic = "Subtitle",
                hasPlayableStream = false
            )
        ) { pid ->
            listOf(
                ClipSegment(
                    projectId = pid,
                    title = "Klip Subtitle",
                    hookLine = "Cek Subtitlenya",
                    viralScore = 90,
                    rationale = "Bagus",
                    captionText = "Caption",
                    hashtags = "#sub",
                    startMs = 0L,
                    endMs = 15_000L,
                    aspectRatio = AspectRatioPreset.VERTICAL_9_16,
                    subtitleCues = listOf(
                        SubtitleCue(0L, 2_500L, "Baris pertama"),
                        SubtitleCue(2_600L, 5_000L, "Baris kedua")
                    )
                )
            )
        }

        val initialSeg = repo.getSegmentsForProject(projectId).first()
        val vm = ClipperViewModel(app)
        vm.loadSegmentForEditor(initialSeg.id)
        waitUntil { vm.editorState.value.segment?.id == initialSeg.id }

        vm.addManualSubtitleCue()
        waitUntil { vm.editorState.value.segment?.subtitleCues?.size == 3 }

        vm.updateSubtitleCueText(2, "Baris ketiga manual")
        vm.shiftSubtitleCueTiming(0, 500L, 500L)
        vm.updateSubtitleTextColorHex("#FACC15")
        vm.updateSubtitleBgColorHex("#082F49")
        vm.updateSubtitleBgAlpha(0.6f)
        vm.updateSubtitlePosition(SubtitlePosition.MIDDLE)
        vm.updateEditorAspectRatio(AspectRatioPreset.LANDSCAPE_16_9)
        vm.updateEditorContainerFormat(ExportContainerFormat.WEBM_EXPERIMENTAL)

        val updated = vm.editorState.value.segment!!
        assertEquals("Baris ketiga manual", updated.subtitleCues[2].text)
        assertEquals(500L, updated.subtitleCues[0].startMs)
        assertEquals(3_000L, updated.subtitleCues[0].endMs)
        assertEquals("#FACC15", updated.subtitleTextColorHex)
        assertEquals("#082F49", updated.subtitleBgColorHex)
        assertEquals(0.6f, updated.subtitleBgAlpha, 0.001f)
        assertEquals(SubtitlePosition.MIDDLE, updated.subtitlePosition)
        assertEquals(AspectRatioPreset.LANDSCAPE_16_9, updated.aspectRatio)
        assertEquals(ExportContainerFormat.WEBM_EXPERIMENTAL, updated.containerFormat)

        assertEquals("00:01:02,045", processor.formatSrtTimestamp(62_045L))
        val srtText = processor.buildSrtContent(updated)
        assertTrue(srtText.contains("1\n00:00:00,500 --> 00:00:03,000\nBaris pertama"))
        assertTrue(srtText.contains("3\n"))
        assertTrue(srtText.contains("Baris ketiga manual"))

        val srtOutFile = File(app.cacheDir, "unit_test_subtitle.srt")
        try {
            val written = processor.writeSrtToUri(updated, Uri.fromFile(srtOutFile))
            assertTrue(written)
            assertTrue(srtOutFile.readText().contains("Baris ketiga manual"))
        } finally {
            srtOutFile.delete()
        }

        vm.removeSubtitleCue(1)
        assertEquals(2, vm.editorState.value.segment!!.subtitleCues.size)

        vm.clearAllSubtitleCues()
        assertTrue(vm.editorState.value.segment!!.subtitleCues.isEmpty())
    }

    @Test
    fun `viewModel supports multi-clip add switch duplicate and delete inside editor`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ClipProjectRepository(AppDatabase.getInstance(app).clipDao())

        val projectId = repo.saveProjectWithSegments(
            ClipProject(
                title = "Proyek Multi Klip Editor",
                sourceUri = "https://example.com/multi.mp4",
                durationMs = 60_000L,
                width = 1080,
                height = 1920,
                targetPlatform = TargetPlatform.REELS_TIKTOK,
                focusTopic = "Multi",
                hasPlayableStream = false
            )
        ) { pid ->
            listOf(
                ClipSegment(
                    projectId = pid,
                    title = "Klip 1",
                    hookLine = "Hook 1",
                    viralScore = 92,
                    rationale = "Awal",
                    captionText = "Cap 1",
                    hashtags = "#1",
                    startMs = 0L,
                    endMs = 10_000L,
                    aspectRatio = AspectRatioPreset.VERTICAL_9_16
                )
            )
        }

        val firstSeg = repo.getSegmentsForProject(projectId).first()
        val vm = ClipperViewModel(app)
        vm.loadSegmentForEditor(firstSeg.id)
        waitUntil { vm.editorState.value.projectSegments.size == 1 }

        vm.addManualClipToActiveProject("Klip Tambahan")
        waitUntil { vm.editorState.value.projectSegments.size == 2 }
        val secondSegId = vm.editorState.value.segment!!.id
        assertFalse(secondSegId == firstSeg.id)

        vm.duplicateActiveClipInProject()
        waitUntil { vm.editorState.value.projectSegments.size == 3 }
        val thirdSegId = vm.editorState.value.segment!!.id

        vm.switchEditorSegment(firstSeg.id)
        waitUntil { vm.editorState.value.segment?.id == firstSeg.id }
        assertEquals(firstSeg.id, vm.editorState.value.segment!!.id)

        vm.deleteClipFromActiveProject(thirdSegId)
        waitUntil { vm.editorState.value.projectSegments.size == 2 }
        assertFalse(vm.editorState.value.projectSegments.any { it.id == thirdSegId })
    }

    @Test
    fun `webm format is promoted to primary VP9 option without experimental flag`() {
        val webm = ExportContainerFormat.WEBM_EXPERIMENTAL
        assertEquals("WebM (VP9)", webm.label)
        assertEquals("WebM VP9", webm.shortLabel)
        assertEquals("webm", webm.extension)
        assertEquals("video/webm", webm.mimeType)
        assertFalse(webm.isExperimental)
    }

    @Test
    fun `probeRemoteStreamStatus rejects non-public and malformed URLs cleanly`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val processor = VideoMediaProcessor(app)

        assertEquals(
            com.example.media.RemoteStreamProbeStatus.UNPLAYABLE_REJECTED,
            processor.probeRemoteStreamStatus("not-a-valid-url")
        )
        assertEquals(
            com.example.media.RemoteStreamProbeStatus.UNPLAYABLE_REJECTED,
            processor.probeRemoteStreamStatus("http://127.0.0.1/video.mp4")
        )
    }

    @Test
    fun `downgradeProjectStreamToWebMode updates Room and clears isLoadingThumbnails`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ClipProjectRepository(AppDatabase.getInstance(app).clipDao())

        val projectId = repo.saveProjectWithSegments(
            ClipProject(
                title = "Proyek TikTok Test",
                sourceUri = "content://stale/missing/video/99999",
                durationMs = 45_000L,
                width = 1080,
                height = 1920,
                targetPlatform = TargetPlatform.REELS_TIKTOK,
                focusTopic = "Hook",
                hasPlayableStream = true
            )
        ) { pid ->
            listOf(
                ClipSegment(
                    projectId = pid,
                    title = "Klip 1",
                    hookLine = "Tes Hook",
                    viralScore = 90,
                    rationale = "Test",
                    captionText = "Cap",
                    hashtags = "#test",
                    startMs = 0L,
                    endMs = 15_000L,
                    aspectRatio = AspectRatioPreset.VERTICAL_9_16
                )
            )
        }

        val seg = repo.getSegmentsForProject(projectId).first()
        val vm = ClipperViewModel(app)
        vm.loadSegmentForEditor(seg.id)
        waitUntil { vm.editorState.value.segment?.id == seg.id && !vm.editorState.value.isLoadingThumbnails }

        vm.downgradeProjectStreamToWebMode(projectId, "Mode Web aktif")
        waitUntil { vm.editorState.value.project?.hasPlayableStream == false }

        val storedProject = repo.getProject(projectId)
        assertNotNull(storedProject)
        assertFalse(storedProject!!.hasPlayableStream)
        assertFalse(vm.editorState.value.isLoadingThumbnails)
    }
}
