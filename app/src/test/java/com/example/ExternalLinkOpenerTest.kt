package com.example

import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.network.ExternalLinkOpener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExternalLinkOpenerTest {

    @Test
    fun openExternalUrlLaunchesBrowsableActionViewForValidSocialUrl() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val result = ExternalLinkOpener.openExternalUrl(app, "https://vt.tiktok.com/ZSexample/")

        assertTrue(result.opened)
        val launched = Shadows.shadowOf(app).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, launched.action)
        assertEquals("https://vt.tiktok.com/ZSexample/", launched.dataString)
        assertTrue(launched.categories.contains(Intent.CATEGORY_BROWSABLE))
        assertTrue((launched.flags and Intent.FLAG_ACTIVITY_NEW_TASK) != 0)
    }

    @Test
    fun openExternalUrlRejectsUnsafeOrLocalUrls() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertFalse(ExternalLinkOpener.openExternalUrl(app, "http://127.0.0.1/secret").opened)
        assertFalse(ExternalLinkOpener.openExternalUrl(app, "javascript:alert(1)").opened)
        assertNull(Shadows.shadowOf(app).nextStartedActivity)
    }

    @Test
    fun extractSafeBrowserFallbackHandlesIntentRedirectsAndBlocksPrivateFallbacks() {
        val safeIntent =
            "intent://www.tiktok.com/@user/video/7312345678901234567#Intent;scheme=https;S.browser_fallback_url=https%3A%2F%2Fwww.tiktok.com%2F%40user%2Fvideo%2F7312345678901234567;end"
        assertEquals(
            "https://www.tiktok.com/@user/video/7312345678901234567",
            ExternalLinkOpener.extractSafeBrowserFallbackFromIntentUrl(safeIntent)
        )

        val unsafeIntent =
            "intent://internal#Intent;S.browser_fallback_url=http%3A%2F%2F192.168.1.1%2Fadmin;end"
        assertNull(ExternalLinkOpener.extractSafeBrowserFallbackFromIntentUrl(unsafeIntent))
    }
}
