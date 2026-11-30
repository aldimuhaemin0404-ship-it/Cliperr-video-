package com.example

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.cloud.BatchQueueLocalStore
import com.example.domain.model.BatchExecutionMode
import com.example.domain.model.BatchItemStatus
import com.example.domain.model.BatchQueueItem
import com.example.domain.model.TargetPlatform
import com.example.domain.model.VideoFilterPreset
import com.example.notifications.BatchCompletionNotifier
import com.example.ui.state.ClipperViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BatchQueueViewModelTest {

    @Test
    fun `enqueueGalleryVideos and enqueueSocialLinks populate batch queue with config`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ClipperViewModel(app)

        vm.updateBatchPlatform(TargetPlatform.YOUTUBE_SHORTS)
        vm.updateBatchFilter(VideoFilterPreset.VIVID)
        vm.updateBatchAutoExport(false)
        assertFalse(vm.batchConfig.value.includeWatermark)
        vm.updateBatchWatermark(true)
        assertTrue(vm.batchConfig.value.includeWatermark)

        vm.enqueueGalleryVideos(
            listOf(
                Uri.parse("content://media/external/video/media/101"),
                Uri.parse("content://media/external/video/media/102")
            )
        )
        vm.enqueueSocialLinks(
            "https://youtu.be/abc123\nhttps://vt.tiktok.com/xyz789"
        )

        val queue = vm.batchQueue.value
        assertEquals(4, queue.size)
        assertTrue(queue.all { it.status == BatchItemStatus.QUEUED })
        assertTrue(queue.all { it.targetPlatform == TargetPlatform.YOUTUBE_SHORTS })
        assertTrue(queue.all { it.videoFilter == VideoFilterPreset.VIVID })
        assertTrue(queue.all { it.includeWatermark })
        assertFalse(queue.first().autoExportTopClip)
        assertFalse(queue[0].isSocialLink)
        assertTrue(queue[2].isSocialLink)
    }

    @Test
    fun `removeBatchItem removes queued item cleanly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ClipperViewModel(app)

        vm.enqueueSocialLinks("https://youtu.be/one\nhttps://youtu.be/two")
        val initial = vm.batchQueue.value
        assertEquals(2, initial.size)

        vm.removeBatchItem(initial.first().id)
        val remaining = vm.batchQueue.value
        assertEquals(1, remaining.size)
        assertEquals(initial.last().id, remaining.first().id)
    }

    @Test
    fun `cloud batch execution mode, notifications, and https webhook endpoint validation work`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ClipperViewModel(app)

        assertEquals(BatchExecutionMode.CLOUD_AI_PIPELINE, vm.batchConfig.value.executionMode)
        assertTrue(vm.batchConfig.value.notifyOnCompletion)

        vm.updateBatchNotifyOnCompletion(false)
        assertFalse(vm.batchConfig.value.notifyOnCompletion)

        // Reject cleartext http and localhost SSRF targets
        assertFalse(vm.updateBatchBackendEndpoint("http://example.com/hook"))
        assertFalse(vm.updateBatchBackendEndpoint("https://127.0.0.1/hook"))
        assertFalse(vm.updateBatchBackendEndpoint("https://localhost/hook"))

        // Accept valid public HTTPS backend endpoint
        assertTrue(vm.updateBatchBackendEndpoint("https://api.example.com/v1/batch-analyze"))
        assertEquals(BatchExecutionMode.BACKEND_WEBHOOK, vm.batchConfig.value.executionMode)
        assertEquals("https://api.example.com/v1/batch-analyze", vm.batchConfig.value.remoteBackendEndpoint)

        // Blank string resets back to built-in Cloud Gemini AI
        assertTrue(vm.updateBatchBackendEndpoint(""))
        assertEquals(BatchExecutionMode.CLOUD_AI_PIPELINE, vm.batchConfig.value.executionMode)
        assertEquals("", vm.batchConfig.value.remoteBackendEndpoint)
    }

    @Test
    fun `BatchQueueLocalStore persists queue and normalizes interrupted cloud upload on reload`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = BatchQueueLocalStore(app)
        val sessionKey = "test_user_session"

        val uploadingJob = BatchQueueItem(
            id = "job_upload_1",
            sourceLabel = "clip_one.mp4",
            sourceUri = "content://media/external/video/media/501",
            status = BatchItemStatus.UPLOADING_CLOUD,
            executionMode = BatchExecutionMode.CLOUD_AI_PIPELINE,
            progressPercent = 42,
            stageDetail = "Mengunggah ke cloud..."
        )
        val completedJob = BatchQueueItem(
            id = "job_done_2",
            sourceLabel = "clip_two.mp4",
            sourceUri = "content://media/external/video/media/502",
            status = BatchItemStatus.COMPLETED,
            executionMode = BatchExecutionMode.CLOUD_AI_PIPELINE,
            progressPercent = 100,
            stageDetail = "Selesai",
            generatedClipsCount = 5,
            cloudSynced = true,
            notificationSent = true
        )

        store.saveQueue(sessionKey, listOf(uploadingJob, completedJob))
        val restored = store.loadQueue(sessionKey)
        assertEquals(2, restored.size)
        assertEquals(BatchItemStatus.QUEUED, restored[0].status)
        assertEquals(0, restored[0].progressPercent)
        assertEquals(BatchItemStatus.COMPLETED, restored[1].status)
        assertEquals(100, restored[1].progressPercent)
        assertTrue(restored[1].cloudSynced)
        assertTrue(restored[1].notificationSent)
    }

    @Test
    fun `BatchCompletionNotifier creates notification channel cleanly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        BatchCompletionNotifier.ensureChannel(app)
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertNotNull(manager.getNotificationChannel(BatchCompletionNotifier.CHANNEL_ID))
    }
}
