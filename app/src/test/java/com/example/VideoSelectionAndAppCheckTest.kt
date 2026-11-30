package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.firebase.configureAppCheck
import com.example.data.network.SocialLinkResolver
import com.example.media.VideoMediaProcessor
import com.example.ui.auth.AuthErrorLogger
import com.example.ui.auth.AuthFailureCategory
import com.example.ui.auth.AuthStage
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseOptions
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VideoSelectionAndAppCheckTest {

    @Test
    fun `VideoMediaProcessor validates local file readability and extracts fallback metadata`() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val processor = VideoMediaProcessor(context)

        val tempFile = File(context.cacheDir, "sample_clip_test.mp4").apply {
            writeBytes(ByteArray(512) { 0x1A })
        }
        try {
            val fileUri = Uri.fromFile(tempFile)
            assertTrue(processor.isLocalMediaUriReadable(fileUri))
            assertTrue(processor.isPlayableUriAccessible(fileUri.toString()))

            val metadata = processor.extractMetadata(fileUri)
            assertEquals("sample_clip_test", metadata.title)
            assertEquals(30_000L, metadata.durationMs)
            assertEquals(1080, metadata.width)
            assertEquals(1920, metadata.height)
            assertEquals(fileUri.toString(), metadata.uriString)
        } finally {
            tempFile.delete()
        }

        val missingUri = Uri.fromFile(File(context.cacheDir, "nonexistent_clip_999.mp4"))
        assertFalse(processor.isLocalMediaUriReadable(missingUri))
        assertFalse(processor.isPlayableUriAccessible(missingUri.toString()))

        val failure = runCatching { processor.extractMetadata(missingUri) }.exceptionOrNull()
        assertNotNull(failure)
        assertTrue(failure is IllegalStateException)
    }

    @Test
    fun `SocialLinkResolver builds embed URLs for canonical and short YouTube links`() {
        val watchEmbed = SocialLinkResolver.buildSafeEmbedUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        assertEquals("https://www.youtube.com/embed/dQw4w9WgXcQ?playsinline=1&rel=0", watchEmbed)

        val shortsEmbed = SocialLinkResolver.buildSafeEmbedUrl("https://youtube.com/shorts/AbCdEf12345")
        assertEquals("https://www.youtube.com/embed/AbCdEf12345?playsinline=1&rel=0", shortsEmbed)

        val shortUrlEmbed = SocialLinkResolver.buildSafeEmbedUrl("https://youtu.be/XyZ98765432")
        assertEquals("https://www.youtube.com/embed/XyZ98765432?playsinline=1&rel=0", shortUrlEmbed)

        assertNull(SocialLinkResolver.buildSafeEmbedUrl("javascript:alert(1)"))
    }

    @Test
    fun `AuthErrorLogger classifies App Check invalid token cleanly without forbidden UI words`() {
        val ex = FirebaseException("Firebase App Check token is invalid.")
        val detail = AuthErrorLogger.classifyAuthException(ex, AuthStage.FIREBASE_CREDENTIAL_SIGN_IN)

        assertEquals(AuthFailureCategory.APP_CHECK_INVALID, detail.category)
        assertEquals("FIREBASE_APP_CHECK_TOKEN_INVALID", detail.authCode)
        assertTrue(detail.headline.contains("App Check", ignoreCase = true))

        val uiText = "${detail.headline} ${detail.recoveryHint}".lowercase()
        assertFalse(uiText.contains("error"))
        assertFalse(uiText.contains("gagal"))
        assertFalse(uiText.contains("buffering"))
    }

    @Test
    fun `configureAppCheck persists debug token extra into SharedPreferences synchronously`() {
        val context = RuntimeEnvironment.getApplication()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:1234567890:android:abcdef123456")
                    .setApiKey("test-api-key")
                    .setProjectId("gen-lang-client-0253143601")
                    .build()
            )
        }

        val expectedToken = "debug-token-unit-test-1234"
        val launchIntent = Intent().putExtra("FIREBASE_APPCHECK_DEBUG_TOKEN", expectedToken)
        configureAppCheck(context, launchIntent)

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs = context.getSharedPreferences(
            "com.google.firebase.appcheck.debug.store.$persistenceKey",
            Context.MODE_PRIVATE
        )
        assertEquals(
            expectedToken,
            prefs.getString("com.google.firebase.appcheck.debug.DEBUG_SECRET", null)
        )
    }
}
