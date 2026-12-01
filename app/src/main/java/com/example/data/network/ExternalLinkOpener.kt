package com.example.data.network

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

data class ExternalOpenResult(
    val opened: Boolean,
    val message: String? = null
)

object ExternalLinkOpener {

    /**
     * Opens an external social/video URL safely in the target native app or browser.
     * Falls back to a system chooser if no default handler resolves directly, and returns
     * clear status feedback instead of silently dropping failures.
     */
    fun openExternalUrl(
        context: Context,
        rawUrl: String?,
        chooserTitle: String = "Buka tautan dengan"
    ): ExternalOpenResult {
        val safeUrl = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(rawUrl)
            ?: return ExternalOpenResult(
                opened = false,
                message = "Tautan tidak valid atau tidak diizinkan."
            )

        val baseIntent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(baseIntent)
            ExternalOpenResult(opened = true)
        } catch (_: ActivityNotFoundException) {
            try {
                val chooser = Intent.createChooser(baseIntent, chooserTitle).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                ExternalOpenResult(opened = true)
            } catch (_: Throwable) {
                ExternalOpenResult(
                    opened = false,
                    message = "Tidak ditemukan aplikasi browser untuk membuka tautan ini."
                )
            }
        } catch (_: SecurityException) {
            try {
                val chooser = Intent.createChooser(baseIntent, chooserTitle).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                ExternalOpenResult(opened = true)
            } catch (_: Throwable) {
                ExternalOpenResult(
                    opened = false,
                    message = "Aplikasi tujuan menolak pembukaan tautan secara langsung."
                )
            }
        } catch (_: Throwable) {
            ExternalOpenResult(
                opened = false,
                message = "Tautan belum dapat dibuka di luar aplikasi. Gunakan pemutar web di dalam aplikasi."
            )
        }
    }

    /**
     * Extracts an HTTP/HTTPS `browser_fallback_url` from an Android `intent://` redirect URI
     * when a social platform tries to bounce out of an embedded WebView.
     */
    fun extractSafeBrowserFallbackFromIntentUrl(intentUrl: String?): String? {
        if (intentUrl.isNullOrBlank()) return null
        if (!intentUrl.startsWith("intent://", ignoreCase = true)) return null
        val fallbackMatch = Regex("""(?:^|[;#])S\.browser_fallback_url=([^;#]+)""")
            .find(intentUrl)
            ?.groupValues
            ?.getOrNull(1)
            ?: return null
        val decoded = runCatching { Uri.decode(fallbackMatch) }.getOrNull() ?: return null
        return UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(decoded)
    }

    fun openExternalUrlWithToast(context: Context, rawUrl: String?): Boolean {
        val result = openExternalUrl(context, rawUrl)
        if (!result.opened && !result.message.isNullOrBlank()) {
            Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
        }
        return result.opened
    }
}
