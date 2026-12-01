package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.firebase.configureAppCheck
import com.example.data.network.SocialLinkResolver
import com.example.data.network.UrlSecurityValidator
import com.example.notifications.BatchCompletionNotifier
import com.example.ui.navigation.AiClipperApp
import com.example.ui.theme.AiClipperTheme

class MainActivity : ComponentActivity() {

    private var pendingSharedLink by mutableStateOf<String?>(null)
    private var openBatchQueueRequested by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        BatchCompletionNotifier.ensureChannel(this)
        enableEdgeToEdge()
        extractSharedText(intent)?.let { pendingSharedLink = it }
        if (intent?.getBooleanExtra(BatchCompletionNotifier.EXTRA_OPEN_BATCH_QUEUE, false) == true) {
            openBatchQueueRequested = true
        }

        setContent {
            AiClipperTheme {
                Surface {
                    AiClipperApp(
                        sharedLinkText = pendingSharedLink,
                        onSharedLinkConsumed = { pendingSharedLink = null },
                        openBatchQueueRequested = openBatchQueueRequested,
                        onOpenBatchQueueConsumed = { openBatchQueueRequested = false }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasExtra("FIREBASE_APPCHECK_DEBUG_TOKEN")) {
            configureAppCheck(this, intent)
        }
        extractSharedText(intent)?.let { pendingSharedLink = it }
        if (intent.getBooleanExtra(BatchCompletionNotifier.EXTRA_OPEN_BATCH_QUEUE, false)) {
            openBatchQueueRequested = true
        }
    }

    private fun extractSharedText(intent: Intent?): String? {
        if (intent == null) return null
        if (intent.action == Intent.ACTION_SEND && (intent.type == null || intent.type?.startsWith("text/") == true)) {
            val rawText = intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() } ?: return null
            return SocialLinkResolver().extractFirstUrl(rawText)
        }
        if (intent.action == Intent.ACTION_VIEW) {
            val dataUri = intent.data ?: return null
            val embeddedUrl = dataUri.getQueryParameter("url")
            if (!embeddedUrl.isNullOrBlank()) {
                return UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(embeddedUrl)
            }
            val scheme = dataUri.scheme?.lowercase()
            if (scheme == "http" || scheme == "https") {
                val urlStr = dataUri.toString()
                if (!urlStr.contains("asia-northeast1.run.app")) {
                    return UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(urlStr)
                }
            }
        }
        return null
    }
}
