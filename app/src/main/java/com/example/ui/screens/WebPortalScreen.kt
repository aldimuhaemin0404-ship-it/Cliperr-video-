package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.util.Base64
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.network.UrlSecurityValidator
import com.example.ui.theme.CosmicBackground
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.FuturisticCyan
import com.example.ui.theme.MonoTimecodeStyle

import androidx.compose.runtime.rememberCoroutineScope
import com.example.media.VideoMediaProcessor
import kotlinx.coroutines.launch
import org.json.JSONObject

private const val LOCAL_WEB_PORTAL_URL = "file:///android_asset/web/index.html"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebPortalScreen(
    onBack: () -> Unit,
    onSwitchToNativeWithUrl: (String?) -> Unit,
    onDownloadFeedback: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mediaProcessor = remember(context) { VideoMediaProcessor(context.applicationContext) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var canGoBackInWeb by remember { mutableStateOf(false) }
    var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris ->
            pendingFileCallback?.onReceiveValue(uris.toTypedArray())
            pendingFileCallback = null
        }
    )

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onBack()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = null
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicBackground)
    ) {
        // Browser-style header showing www.AldiAIClipper.com
        Surface(
            color = CosmicSurface,
            border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.8f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        val wv = webViewRef
                        if (wv != null && wv.canGoBack()) {
                            wv.goBack()
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("web_portal_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali ke Studio Android",
                        tint = Color.White
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Situs Web Aldi AI Clipper",
                            tint = FuturisticCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "www.AldiAIClipper.com",
                            style = MonoTimecodeStyle.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF10B981).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "Cepat",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF6EE7B7),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { webViewRef?.reload() },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("web_portal_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Muat Ulang Halaman Web",
                        tint = FuturisticCyan
                    )
                }
            }
        }

        AnimatedVisibility(visible = loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                color = FuturisticCyan,
                trackColor = CosmicSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("web_portal_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.parseColor("#060814"))
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            cacheMode = WebSettings.LOAD_DEFAULT
                            allowFileAccess = false
                            allowContentAccess = true
                            @Suppress("DEPRECATION")
                            allowFileAccessFromFileURLs = false
                            @Suppress("DEPRECATION")
                            allowUniversalAccessFromFileURLs = false
                            @Suppress("DEPRECATION")
                            saveFormData = false
                            @Suppress("DEPRECATION")
                            setGeolocationEnabled(false)
                            mediaPlaybackRequiresUserGesture = false
                            javaScriptCanOpenWindowsAutomatically = true
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        }
                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun saveBase64Video(base64Payload: String, fileName: String, mimeType: String) {
                                    val cleanBase64 = base64Payload.substringAfter("base64,", base64Payload)
                                    val bytes = runCatching {
                                        Base64.decode(cleanBase64, Base64.DEFAULT)
                                    }.getOrNull() ?: return
                                    scope.launch {
                                        val saved = mediaProcessor.saveWebBlobBytesToDevice(
                                            bytes = bytes,
                                            rawFileName = fileName,
                                            mimeType = mimeType
                                        )
                                        val isSrt = fileName.endsWith(".srt", ignoreCase = true) ||
                                            mimeType.contains("subrip", ignoreCase = true) ||
                                            mimeType.contains("text/plain", ignoreCase = true)
                                        onDownloadFeedback(
                                            if (saved != null) {
                                                if (isSrt) {
                                                    "Subtitle .SRT disimpan ke Downloads/AIClipper!"
                                                } else {
                                                    "Video Web Studio diunduh ke Downloads/AIClipper!"
                                                }
                                            } else {
                                                "Unduhan file perlu dicoba ulang."
                                            }
                                        )
                                    }
                                }
                            },
                            "AndroidWebDownloader"
                        )
                        setDownloadListener { downloadUrl, _, contentDisposition, mimeType, _ ->
                            val cleanUrl = downloadUrl?.trim().orEmpty()
                            if (cleanUrl.startsWith("blob:", ignoreCase = true) ||
                                cleanUrl.startsWith("data:", ignoreCase = true)
                            ) {
                                val guessedName = URLUtil.guessFileName(
                                    cleanUrl,
                                    contentDisposition,
                                    mimeType ?: "video/webm"
                                )
                                val js = """
                                    (function() {
                                      try {
                                        fetch(${JSONObject.quote(cleanUrl)})
                                          .then(function(r) { return r.blob(); })
                                          .then(function(blob) {
                                            var reader = new FileReader();
                                            reader.onloadend = function() {
                                              if (window.AndroidWebDownloader && typeof reader.result === 'string') {
                                                window.AndroidWebDownloader.saveBase64Video(
                                                  reader.result,
                                                  ${JSONObject.quote(guessedName)},
                                                  blob.type || ${JSONObject.quote(mimeType ?: "video/webm")}
                                                );
                                              }
                                            };
                                            reader.readAsDataURL(blob);
                                          });
                                      } catch (e) {}
                                    })();
                                """.trimIndent()
                                post { evaluateJavascript(js, null) }
                            } else {
                                val safeHttp = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(cleanUrl)
                                if (safeHttp != null) {
                                    val guessedName = URLUtil.guessFileName(
                                        safeHttp,
                                        contentDisposition,
                                        mimeType ?: "video/mp4"
                                    )
                                    val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                                    val queued = if (dm != null) {
                                        runCatching {
                                            val req = DownloadManager.Request(Uri.parse(safeHttp)).apply {
                                                setTitle(guessedName)
                                                setDescription("Mengunduh video Aldi AI Clipper")
                                                setMimeType(mimeType ?: "video/mp4")
                                                setNotificationVisibility(
                                                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                                                )
                                                setDestinationInExternalPublicDir(
                                                    Environment.DIRECTORY_DOWNLOADS,
                                                    "AIClipper/$guessedName"
                                                )
                                            }
                                            dm.enqueue(req)
                                            true
                                        }.getOrDefault(false)
                                    } else {
                                        false
                                    }
                                    if (queued) {
                                        onDownloadFeedback("Mengunduh $guessedName ke Downloads/AIClipper…")
                                    } else {
                                        runCatching {
                                            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeHttp)))
                                        }
                                    }
                                }
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return true
                                val scheme = uri.scheme?.lowercase() ?: ""
                                if (uri.toString().startsWith(LOCAL_WEB_PORTAL_URL)) {
                                    return false
                                }
                                if (scheme == "aldiaiclipper") {
                                    val safeUrl = uri.getQueryParameter("url")
                                        ?.let { UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(it) }
                                    onSwitchToNativeWithUrl(safeUrl)
                                    return true
                                }
                                if (scheme == "http" || scheme == "https") {
                                    val safeExternal = UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(uri.toString())
                                    if (safeExternal != null) {
                                        runCatching {
                                            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeExternal)))
                                        }
                                    }
                                    return true
                                }
                                return true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                canGoBackInWeb = view?.canGoBack() == true
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                            }

                            override fun onShowFileChooser(
                                webView: WebView?,
                                filePathCallback: ValueCallback<Array<Uri>>?,
                                fileChooserParams: FileChooserParams?
                            ): Boolean {
                                pendingFileCallback?.onReceiveValue(null)
                                pendingFileCallback = filePathCallback
                                filePickerLauncher.launch(arrayOf("video/*"))
                                return true
                            }
                        }
                        loadUrl(LOCAL_WEB_PORTAL_URL)
                        webViewRef = this
                    }
                }
            )
        }

        // Quick hint bar at bottom if user wants to return to Native Studio anytime
        if (canGoBackInWeb) {
            Surface(
                color = CosmicSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Halaman Web Aldi AI Clipper aktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1)
                    )
                    androidx.compose.material3.TextButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Kembali ke Studio Native", color = FuturisticCyan)
                    }
                }
            }
        }
    }
}
