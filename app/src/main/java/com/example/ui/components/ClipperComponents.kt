package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.network.ExternalLinkOpener
import com.example.data.network.SocialLinkResolver
import com.example.data.network.UrlSecurityValidator
import com.example.domain.model.AspectRatioPreset
import com.example.domain.model.AudioAnalysisSummary
import com.example.domain.model.ClipSegment
import com.example.domain.model.ExportJobStatus
import com.example.domain.model.ExportProgressState
import com.example.domain.model.ExportRenderJob
import com.example.domain.model.HookOverlayStyle
import com.example.domain.model.SubtitleCue
import com.example.domain.model.SubtitlePosition
import com.example.domain.model.UndoHistoryUiState
import com.example.domain.model.VideoFilterPreset
import com.example.domain.model.VideoTransitionStyle
import com.example.media.MediaPlaybackCache
import com.example.media.VideoFilterEffects
import com.example.media.VideoTransitionEffects
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.FuturisticBlue
import com.example.ui.theme.FuturisticCyan
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioAmberContainer
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioEmeraldContainer
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private fun loadSocialWebUrl(webView: WebView, targetUrl: String) {
    val headers = when {
        targetUrl.contains("youtube.com", ignoreCase = true) ||
            targetUrl.contains("youtube-nocookie.com", ignoreCase = true) ->
            mapOf("Referer" to "https://www.youtube.com/")
        targetUrl.contains("tiktok.com", ignoreCase = true) ->
            mapOf("Referer" to "https://www.tiktok.com/")
        targetUrl.contains("instagram.com", ignoreCase = true) ->
            mapOf("Referer" to "https://www.instagram.com/")
        targetUrl.contains("facebook.com", ignoreCase = true) ->
            mapOf("Referer" to "https://www.facebook.com/")
        else -> emptyMap()
    }
    if (headers.isNotEmpty()) {
        webView.loadUrl(targetUrl, headers)
    } else {
        webView.loadUrl(targetUrl)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SocialLinkPreviewCard(
    title: String,
    platformName: String,
    authorName: String?,
    thumbnailUrl: String?,
    statusNote: String?,
    onAttachLocalVideo: () -> Unit,
    modifier: Modifier = Modifier,
    originalUrl: String? = null,
    resolvedUrl: String? = null,
    playTriggerNonce: Long = 0L
) {
    val context = LocalContext.current
    val safePageUrl = remember(resolvedUrl, originalUrl) {
        UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(resolvedUrl)
            ?: UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(originalUrl)
    }
    val safeOriginalUrl = remember(originalUrl, safePageUrl) {
        UrlSecurityValidator.normalizeAndValidateExternalHttpUrl(originalUrl) ?: safePageUrl
    }
    val embedPlayerUrl = remember(resolvedUrl, originalUrl) {
        SocialLinkResolver.buildSafeEmbedUrl(resolvedUrl)
            ?: SocialLinkResolver.buildSafeEmbedUrl(originalUrl)
    }
    var useFullWebPage by remember(embedPlayerUrl, safePageUrl) {
        mutableStateOf(embedPlayerUrl == null)
    }
    val activeWebUrl = if (!useFullWebPage && embedPlayerUrl != null) embedPlayerUrl else safePageUrl
    var showEmbeddedPlayer by remember(safePageUrl, embedPlayerUrl) { mutableStateOf(false) }
    var embedNotice by remember(activeWebUrl) { mutableStateOf<String?>(null) }
    var webLoadProgress by remember(activeWebUrl) { mutableIntStateOf(0) }
    var customFullscreenView by remember(safePageUrl, embedPlayerUrl) { mutableStateOf<View?>(null) }
    var customViewCallback by remember(safePageUrl, embedPlayerUrl) { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    LaunchedEffect(playTriggerNonce) {
        if (playTriggerNonce > 0L && activeWebUrl != null) {
            showEmbeddedPlayer = true
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("social_link_preview_card"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showEmbeddedPlayer && activeWebUrl != null) {
                var webViewRef by remember(safePageUrl, embedPlayerUrl) { mutableStateOf<WebView?>(null) }
                var loadedTargetUrl by remember(safePageUrl, embedPlayerUrl) { mutableStateOf<String?>(null) }

                DisposableEffect(safePageUrl, embedPlayerUrl) {
                    onDispose {
                        runCatching { customViewCallback?.onCustomViewHidden() }
                        customViewCallback = null
                        customFullscreenView = null
                        webViewRef?.apply {
                            stopLoading()
                            loadUrl("about:blank")
                            destroy()
                        }
                        webViewRef = null
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (useFullWebPage) 360.dp else 250.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(Color.Black)
                        .testTag("social_link_embedded_player")
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                val currentWebView = this
                                CookieManager.getInstance().apply {
                                    setAcceptCookie(true)
                                    setAcceptThirdPartyCookies(currentWebView, true)
                                }
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.javaScriptCanOpenWindowsAutomatically = true
                                settings.userAgentString =
                                    "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        webLoadProgress = newProgress
                                    }

                                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                        if (view == null) {
                                            callback?.onCustomViewHidden()
                                            return
                                        }
                                        customViewCallback?.onCustomViewHidden()
                                        customFullscreenView = view
                                        customViewCallback = callback
                                    }

                                    override fun onHideCustomView() {
                                        customFullscreenView = null
                                        customViewCallback?.onCustomViewHidden()
                                        customViewCallback = null
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val target = request?.url?.toString()
                                        if (UrlSecurityValidator.isSafeExternalHttpUrl(target)) {
                                            return false
                                        }
                                        val fallbackHttp = ExternalLinkOpener.extractSafeBrowserFallbackFromIntentUrl(target)
                                        if (fallbackHttp != null && view != null) {
                                            loadSocialWebUrl(view, fallbackHttp)
                                        }
                                        return true
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            Log.w("SocialLinkPreviewCard", "Embed load issue: ${error?.description}")
                                            embedNotice = "Pemutar web sementara belum termuat. Coba Mode Halaman Web atau buka di browser/aplikasi."
                                        }
                                    }

                                    override fun onReceivedHttpError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        errorResponse: WebResourceResponse?
                                    ) {
                                        val status = errorResponse?.statusCode ?: 0
                                        if (request?.isForMainFrame == true && status >= 400) {
                                            Log.w("SocialLinkPreviewCard", "Embed HTTP status: $status")
                                            embedNotice = "Sematan platform membatasi tampilan ($status). Ketuk 'Halaman Web' atau 'Buka Luar'."
                                        }
                                    }
                                }
                                webViewRef = this
                                loadedTargetUrl = activeWebUrl
                                loadSocialWebUrl(this, activeWebUrl)
                            }
                        },
                        update = { view ->
                            if (loadedTargetUrl != activeWebUrl) {
                                embedNotice = null
                                webLoadProgress = 0
                                loadedTargetUrl = activeWebUrl
                                loadSocialWebUrl(view, activeWebUrl)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    customFullscreenView?.let { fsView ->
                        AndroidView(
                            factory = { ctx ->
                                FrameLayout(ctx).apply {
                                    (fsView.parent as? ViewGroup)?.removeView(fsView)
                                    addView(
                                        fsView,
                                        FrameLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                        )
                    }

                    if (webLoadProgress in 1..99) {
                        LinearProgressIndicator(
                            progress = { webLoadProgress / 100f },
                            color = FuturisticCyan,
                            trackColor = Color.Black.copy(alpha = 0.35f),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(3.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (embedPlayerUrl != null && safePageUrl != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC0A0F24),
                                border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        embedNotice = null
                                        useFullWebPage = !useFullWebPage
                                    }
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_social_web_mode_button")
                            ) {
                                Text(
                                    text = if (useFullWebPage) "Mode Embed" else "Halaman Web",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FuturisticCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                embedNotice = null
                                webLoadProgress = 0
                                webViewRef?.let { loadSocialWebUrl(it, activeWebUrl) }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.72f))
                                .minimumInteractiveComponentSize()
                                .testTag("reload_social_embed_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Muat ulang tautan",
                                tint = FuturisticCyan
                            )
                        }

                        if (safeOriginalUrl != null) {
                            IconButton(
                                onClick = { ExternalLinkOpener.openExternalUrlWithToast(context, safeOriginalUrl) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_external_social_player_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Buka di browser atau aplikasi",
                                    tint = Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                runCatching { customViewCallback?.onCustomViewHidden() }
                                customViewCallback = null
                                customFullscreenView = null
                                showEmbeddedPlayer = false
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.72f))
                                .minimumInteractiveComponentSize()
                                .testTag("close_social_embed_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Tutup pemutar",
                                tint = Color.White
                            )
                        }
                    }

                    if (embedNotice != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xE80B0F1E),
                            border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = embedNotice.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!useFullWebPage && safePageUrl != null) {
                                        TextButton(
                                            onClick = {
                                                embedNotice = null
                                                useFullWebPage = true
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text("Buka Halaman Web", color = FuturisticCyan)
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            embedNotice = null
                                            webViewRef?.let { loadSocialWebUrl(it, activeWebUrl) }
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Muat Ulang", color = Color.White)
                                    }
                                    if (safeOriginalUrl != null) {
                                        TextButton(
                                            onClick = { ExternalLinkOpener.openExternalUrlWithToast(context, safeOriginalUrl) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text("Buka Luar", color = FuturisticCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .background(Color(0xFF0E131D))
                        .then(
                            if (activeWebUrl != null) {
                                Modifier.clickable { showEmbeddedPlayer = true }
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (!thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = thumbnailUrl,
                            contentDescription = title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x33000000),
                                            Color(0xCC0B0E14)
                                        )
                                    )
                                )
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    if (activeWebUrl != null) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xD8151C38))
                                .border(1.5.dp, FuturisticCyan.copy(alpha = 0.75f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Buka & putar tautan di aplikasi",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = platformName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!authorName.isNullOrBlank()) {
                            Text(
                                text = authorName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!statusNote.isNullOrBlank()) {
                    Text(
                        text = statusNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (activeWebUrl != null && !showEmbeddedPlayer) {
                    Button(
                        onClick = { showEmbeddedPlayer = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonPurple,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("play_social_embed_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            if (embedPlayerUrl != null) {
                                "Putar Video di Aplikasi"
                            } else {
                                "Buka & Putar Link di Aplikasi"
                            }
                        )
                    }
                }
                if (safeOriginalUrl != null) {
                    OutlinedButton(
                        onClick = { ExternalLinkOpener.openExternalUrlWithToast(context, safeOriginalUrl) },
                        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("open_original_social_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = FuturisticCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Buka Link di $platformName / Browser", color = Color.White)
                    }
                }
                Button(
                    onClick = onAttachLocalVideo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeWebUrl != null && !showEmbeddedPlayer) {
                            CosmicSurfaceElevated
                        } else {
                            NeonPurple
                        },
                        contentColor = Color.White
                    ),
                    border = if (activeWebUrl != null && !showEmbeddedPlayer) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    } else {
                        null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("attach_local_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideoLibrary,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(stringResource(R.string.studio_link_attach_local))
                }
            }
        }
    }
}

@Composable
fun AiDemoNoticeBanner(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_demo_notice_banner"),
        shape = RoundedCornerShape(14.dp),
        color = StudioEmeraldContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, StudioEmerald.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 11.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = stringResource(R.string.ai_demo_notice_title),
                tint = StudioEmerald,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.ai_demo_notice_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = StudioEmerald
                )
                Text(
                    text = stringResource(R.string.ai_demo_notice_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun ViralScoreBadge(
    score: Int,
    modifier: Modifier = Modifier
) {
    val (accent, bg) = when {
        score >= 90 -> StudioEmerald to StudioEmeraldContainer
        score >= 82 -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
        else -> StudioAmber to StudioAmberContainer
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "$score/100",
                style = MonoTimecodeStyle.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun FilmstripTimelineBar(
    thumbnails: List<Bitmap>,
    totalDurationMs: Long,
    startMs: Long? = null,
    endMs: Long? = null,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalDurationMs.coerceAtLeast(1L).toFloat()
    val highlightColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
    ) {
        if (thumbnails.isEmpty() && isLoading) {
            val shimmerTransition = rememberInfiniteTransition(label = "filmstripShimmer")
            val shimmerX by shimmerTransition.animateFloat(
                initialValue = -0.35f,
                targetValue = 1.35f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "filmstripShimmerX"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                (shimmerX - 0.35f).coerceIn(0f, 1f) to CosmicSurface,
                                shimmerX.coerceIn(0f, 1f) to NeonPurple.copy(alpha = 0.25f),
                                (shimmerX + 0.35f).coerceIn(0f, 1f) to CosmicSurface
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Menyiapkan filmstrip HD…",
                    style = MaterialTheme.typography.labelMedium,
                    color = FuturisticCyan.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else if (thumbnails.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CosmicSurface,
                                Color(0xFF141834),
                                CosmicSurface
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val slotCount = 12
                    val slotW = size.width / slotCount
                    for (i in 1 until slotCount) {
                        val x = i * slotW
                        drawLine(
                            color = FuturisticCyan.copy(alpha = if (i % 3 == 0) 0.28f else 0.12f),
                            start = Offset(x, 6.dp.toPx()),
                            end = Offset(x, size.height - 6.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }
                Text(
                    text = "Timeline Siap",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                thumbnails.forEach { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        if (startMs != null && endMs != null) {
            val startFrac = (startMs / safeTotal).coerceIn(0f, 1f)
            val endFrac = (endMs / safeTotal).coerceIn(startFrac, 1f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftPx = size.width * startFrac
                val rightPx = size.width * endFrac
                val dimColor = Color.Black.copy(alpha = 0.56f)

                if (leftPx > 0f) {
                    drawRect(
                        color = dimColor,
                        topLeft = Offset.Zero,
                        size = Size(leftPx, size.height)
                    )
                }
                if (rightPx < size.width) {
                    drawRect(
                        color = dimColor,
                        topLeft = Offset(rightPx, 0f),
                        size = Size(size.width - rightPx, size.height)
                    )
                }
                drawRoundRect(
                    color = highlightColor,
                    topLeft = Offset(leftPx, 1.5.dp.toPx()),
                    size = Size((rightPx - leftPx).coerceAtLeast(4.dp.toPx()), size.height - 3.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }
    }
}

fun parseSubtitleHexColor(hex: String, fallback: Color): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}

fun formatSmpteTimecode(ms: Long): String {
    val safeMs = ms.coerceAtLeast(0L)
    val totalSeconds = safeMs / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    val frames = ((safeMs % 1000L) * 30L) / 1000L
    return String.format(Locale.US, "%02d:%02d:%02d:%02d", hours, minutes, seconds, frames)
}

@OptIn(UnstableApi::class)
@Composable
fun VideoClipPlayerPreview(
    videoUri: Uri,
    aspectRatio: AspectRatioPreset,
    startMs: Long = 0L,
    endMs: Long? = null,
    videoFilter: VideoFilterPreset = VideoFilterPreset.NONE,
    brightness: Float = 0f,
    overlayHook: String? = null,
    subtitleCues: List<SubtitleCue> = emptyList(),
    showCaptionOverlay: Boolean = false,
    subtitleTextColorHex: String = "#FFFFFF",
    subtitleBgColorHex: String = "#0B0E14",
    subtitleBgAlpha: Float = 0.82f,
    subtitlePosition: SubtitlePosition = SubtitlePosition.BOTTOM,
    showIntroHook: Boolean = true,
    hookDurationMs: Long = 3_000L,
    hookOverlayStyle: HookOverlayStyle = HookOverlayStyle.NEON_BADGE,
    transitionStyle: VideoTransitionStyle = VideoTransitionStyle.FADE,
    transitionDurationMs: Long = 600L,
    selectedMusicTitle: String? = null,
    includeWatermark: Boolean = false,
    autoPlay: Boolean = false,
    showProTransportBar: Boolean = false,
    onPickLocalVideo: (() -> Unit)? = null,
    onSwitchToWebMode: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember(videoUri) { mutableStateOf(false) }
    var isBuffering by remember(videoUri) { mutableStateOf(false) }
    var playbackNotice by remember(videoUri) { mutableStateOf<String?>(null) }
    var hasRetriedDirect by remember(videoUri) { mutableStateOf(false) }
    var hasAttachedEffects by remember(videoUri) { mutableStateOf(false) }
    var pendingSeekMs by remember(videoUri) { mutableStateOf<Long?>(null) }
    var currentPosMs by remember(videoUri) { mutableLongStateOf(0L) }
    var showOverlayOnPlay by remember { mutableStateOf(false) }

    val latestStartMs by rememberUpdatedState(startMs.coerceAtLeast(0L))
    val latestEndMs by rememberUpdatedState(endMs)

    val exoPlayer = remember(videoUri) {
        MediaPlaybackCache.buildFastExoPlayer(context, videoUri).apply {
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = autoPlay
        }
    }

    val retryPlayback: () -> Unit = {
        playbackNotice = null
        if (hasAttachedEffects) {
            runCatching { exoPlayer.setVideoEffects(emptyList()) }
            hasAttachedEffects = false
        }
        pendingSeekMs = latestStartMs.takeIf { it > 0L }
        val directSource = MediaPlaybackCache.buildDirectMediaSourceFactory(context)
            .createMediaSource(MediaItem.fromUri(videoUri))
        exoPlayer.setMediaSource(directSource)
        exoPlayer.playWhenReady = true
        exoPlayer.prepare()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playbackNotice = null
                    val deferred = pendingSeekMs
                    if (deferred != null) {
                        pendingSeekMs = null
                        exoPlayer.seekTo(deferred)
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!playing) {
                    showOverlayOnPlay = false
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("VideoClipPlayerPreview", "Clip preview playback failed (${error.errorCodeName}) for $videoUri", error)
                if (!hasRetriedDirect) {
                    hasRetriedDirect = true
                    playbackNotice = null
                    val shouldKeepPlaying = exoPlayer.playWhenReady || exoPlayer.isPlaying
                    if (hasAttachedEffects) {
                        runCatching { exoPlayer.setVideoEffects(emptyList()) }
                        hasAttachedEffects = false
                    }
                    pendingSeekMs = latestStartMs.takeIf { it > 0L }
                    val directSource = MediaPlaybackCache.buildDirectMediaSourceFactory(context)
                        .createMediaSource(MediaItem.fromUri(videoUri))
                    exoPlayer.setMediaSource(directSource)
                    exoPlayer.playWhenReady = shouldKeepPlaying
                    exoPlayer.prepare()
                    return
                }
                isBuffering = false
                isPlaying = false
                val isHttp = videoUri.scheme.equals("http", ignoreCase = true) ||
                    videoUri.scheme.equals("https", ignoreCase = true)
                playbackNotice = if (isHttp) {
                    "Stream tautan belum merespons langsung."
                } else {
                    "Pratinjau video siap dimuat ulang."
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Prepare media ONLY when videoUri changes so trim drags never reset buffer!
    LaunchedEffect(videoUri) {
        playbackNotice = null
        pendingSeekMs = latestStartMs.takeIf { it > 0L }
        exoPlayer.playWhenReady = autoPlay
        exoPlayer.setMediaItem(MediaItem.fromUri(videoUri))
        exoPlayer.prepare()
    }

    // Smooth debounced seek on trim handle adjustment without re-preparing ExoPlayer
    LaunchedEffect(startMs) {
        delay(90L)
        val safeStart = startMs.coerceAtLeast(0L)
        if (exoPlayer.playbackState == Player.STATE_READY || exoPlayer.playbackState == Player.STATE_ENDED) {
            if (!exoPlayer.isPlaying || abs(exoPlayer.currentPosition - safeStart) > 400L) {
                exoPlayer.seekTo(safeStart)
                currentPosMs = 0L
            }
        } else {
            pendingSeekMs = safeStart
        }
    }

    LaunchedEffect(exoPlayer, videoUri, videoFilter, brightness) {
        val effects = VideoFilterEffects.buildEffects(videoFilter, brightness)
        if (effects.isNotEmpty() || hasAttachedEffects) {
            val applied = runCatching {
                exoPlayer.setVideoEffects(effects)
            }.isSuccess
            if (applied) {
                hasAttachedEffects = effects.isNotEmpty()
            } else if (hasAttachedEffects) {
                runCatching { exoPlayer.setVideoEffects(emptyList()) }
                hasAttachedEffects = false
            }
        }
    }

    LaunchedEffect(isPlaying, showOverlayOnPlay) {
        if (isPlaying && showOverlayOnPlay) {
            delay(1_500L)
            showOverlayOnPlay = false
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            val rawPos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val startLimit = latestStartMs
            val endLimit = latestEndMs
            if (endLimit != null && endLimit > startLimit + 500L && exoPlayer.isPlaying) {
                if (rawPos >= endLimit || rawPos + 250L < startLimit) {
                    exoPlayer.seekTo(startLimit)
                }
            }
            currentPosMs = (rawPos - startLimit).coerceAtLeast(0L)
            delay(if (exoPlayer.isPlaying) 100L else 220L)
        }
    }

    val overlayAlpha by animateFloatAsState(
        targetValue = if (!isPlaying || showOverlayOnPlay || isBuffering) 1f else 0f,
        label = "clipPreviewOverlayAlpha"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val maxFrameHeight = 360.dp
        val ratio = aspectRatio.ratioFloat
        val frameModifier = if (ratio < 1f) {
            Modifier
                .heightIn(max = maxFrameHeight)
                .aspectRatio(ratio)
        } else {
            Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .aspectRatio(ratio)
        }

        Box(
            modifier = frameModifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                .clickable {
                    if (playbackNotice != null) {
                        retryPlayback()
                    } else if (exoPlayer.isPlaying) {
                        exoPlayer.pause()
                        showOverlayOnPlay = true
                    } else {
                        val endLimit = latestEndMs
                        if (exoPlayer.currentPosition < latestStartMs ||
                            (endLimit != null && exoPlayer.currentPosition >= endLimit)
                        ) {
                            exoPlayer.seekTo(latestStartMs)
                        }
                        exoPlayer.play()
                        showOverlayOnPlay = true
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    (LayoutInflater.from(ctx).inflate(R.layout.player_view_texture, null, false) as PlayerView).apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        setKeepContentOnPlayerReset(true)
                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { view ->
                    view.player = exoPlayer
                    view.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                },
                modifier = Modifier.fillMaxSize()
            )

            // Top-start active filter badge
            if (videoFilter != VideoFilterPreset.NONE || abs(brightness) >= 0.01f) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    val filterTag = buildString {
                        if (videoFilter != VideoFilterPreset.NONE) append(videoFilter.label) else append("Terang")
                        if (abs(brightness) >= 0.01f) {
                            val pct = (brightness * 200f).toInt()
                            val sign = if (pct > 0) "+" else ""
                            append(" $sign$pct%")
                        }
                    }
                    Text(
                        text = filterTag,
                        style = MonoTimecodeStyle,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Top-right aspect ratio & active transition badges
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = aspectRatio.label,
                        style = MonoTimecodeStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (transitionStyle != VideoTransitionStyle.NONE) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = "${transitionStyle.label} ${transitionDurationMs}ms",
                            style = MonoTimecodeStyle,
                            color = FuturisticCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Center Play/Pause or Loading/Retry overlay
            if (playbackNotice != null) {
                val isHttpSource = videoUri.scheme.equals("http", ignoreCase = true) ||
                    videoUri.scheme.equals("https", ignoreCase = true)
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xE00E1328),
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = playbackNotice ?: "Pratinjau video siap dimuat ulang.",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        TextButton(
                            onClick = retryPlayback,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("clip_preview_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = FuturisticCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Muat Ulang Video",
                                color = FuturisticCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (onPickLocalVideo != null) {
                            TextButton(
                                onClick = onPickLocalVideo,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clip_preview_pick_local_button")
                            ) {
                                Text(
                                    text = "Pilih Video Lokal",
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isHttpSource && onSwitchToWebMode != null) {
                            TextButton(
                                onClick = onSwitchToWebMode,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clip_preview_switch_web_button")
                            ) {
                                Text(
                                    text = "Buka Mode Web",
                                    color = NeonPurple,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .alpha(overlayAlpha)
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = if (isPlaying) 0.42f else 0.68f))
                        .border(1.dp, FuturisticCyan.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            color = FuturisticCyan,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Jeda video" else "Putar video",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            // First 3-seconds AI Visual Hook Intro Overlay (cleared cleanly below top-right ratio/transition stack)
            val showHookNow = showIntroHook &&
                !overlayHook.isNullOrBlank() &&
                currentPosMs in 0L..hookDurationMs

            val hookTopPadding = when {
                transitionStyle != VideoTransitionStyle.NONE && !selectedMusicTitle.isNullOrBlank() -> 110.dp
                transitionStyle != VideoTransitionStyle.NONE || !selectedMusicTitle.isNullOrBlank() -> 92.dp
                else -> 58.dp
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showHookNow && playbackNotice == null,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut() + scaleOut(targetScale = 0.96f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = hookTopPadding, start = 14.dp, end = 14.dp)
            ) {
                val (hookBg, hookBorder, hookAccent) = when (hookOverlayStyle) {
                    HookOverlayStyle.NEON_BADGE -> Triple(
                        Color(0xE0180C36),
                        NeonPurple,
                        FuturisticCyan
                    )
                    HookOverlayStyle.CYBER_BANNER -> Triple(
                        Color(0xE0081C38),
                        FuturisticCyan,
                        StudioAmber
                    )
                    HookOverlayStyle.MINIMAL_BOLD -> Triple(
                        Color(0xDC0C0E16),
                        NeonMagenta,
                        NeonMagenta
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = hookBg,
                    border = BorderStroke(1.5.dp, hookBorder),
                    modifier = Modifier.testTag("preview_intro_hook_overlay")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "HOOK 0-${(hookDurationMs / 1000L).coerceAtLeast(1L)} DETIK",
                            style = MonoTimecodeStyle.copy(fontWeight = FontWeight.Bold),
                            color = hookAccent
                        )
                        Text(
                            text = overlayHook.orEmpty(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Selected background music pill (bottom-top above subtitles when selected)
            if (!selectedMusicTitle.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                        .testTag("preview_music_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = FuturisticCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = selectedMusicTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 140.dp)
                        )
                    }
                }
            }

            // Optional Timed Subtitle preview overlay with custom colors, transparency & position
            val activeCue = remember(currentPosMs, subtitleCues) {
                subtitleCues.firstOrNull { cue ->
                    currentPosMs in cue.startMs..cue.endMs
                } ?: subtitleCues.firstOrNull()
            }
            val displayOverlayText = activeCue?.text?.takeIf { it.isNotBlank() }
                ?: if (!showIntroHook) overlayHook else null

            val subtitleAlignment = when (subtitlePosition) {
                SubtitlePosition.TOP -> Alignment.TopCenter
                SubtitlePosition.MIDDLE -> Alignment.Center
                SubtitlePosition.BOTTOM -> Alignment.BottomCenter
            }
            val parsedTextColor = remember(subtitleTextColorHex) {
                parseSubtitleHexColor(subtitleTextColorHex, Color.White)
            }
            val parsedBgColor = remember(subtitleBgColorHex, subtitleBgAlpha) {
                parseSubtitleHexColor(subtitleBgColorHex, Color(0xFF0B0E14))
                    .copy(alpha = subtitleBgAlpha.coerceIn(0f, 1f))
            }

            if (showProTransportBar) {
                // Signature Neon AI Orb badge (matches futuristic cosmic studio reference)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    FuturisticCyan.copy(alpha = 0.45f),
                                    NeonPurple.copy(alpha = 0.35f),
                                    Color(0xBB070914)
                                )
                            )
                        )
                        .border(1.2.dp, FuturisticCyan.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AI",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }

            if (showCaptionOverlay && !displayOverlayText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(subtitleAlignment)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = parsedBgColor,
                        border = BorderStroke(
                            width = if (subtitleBgAlpha > 0.08f) 1.dp else 0.dp,
                            color = if (subtitleBgAlpha > 0.08f) {
                                FuturisticCyan.copy(alpha = 0.55f)
                            } else {
                                Color.Transparent
                            }
                        ),
                        modifier = Modifier.testTag("preview_subtitle_overlay_box")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (activeCue != null) {
                                Text(
                                    text = "${formatTimecode(activeCue.startMs)} – ${formatTimecode(activeCue.endMs)}",
                                    style = MonoTimecodeStyle,
                                    color = FuturisticCyan
                                )
                            }
                            Text(
                                text = displayOverlayText,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = parsedTextColor,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (includeWatermark) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            end = 12.dp,
                            bottom = if (showCaptionOverlay && !displayOverlayText.isNullOrBlank() && subtitlePosition == SubtitlePosition.BOTTOM) 74.dp else 12.dp
                        )
                        .testTag("preview_watermark_badge")
                ) {
                    Text(
                        text = "Aldi AI Clipper",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    if (showProTransportBar) {
        val clipDurationLabel = latestEndMs?.let { end ->
            formatDurationShort((end - latestStartMs).coerceAtLeast(0L))
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CosmicSurface,
            border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.85f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pro_transport_bar")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) FuturisticCyan else NeonPurple)
                        )
                        Text(
                            text = formatSmpteTimecode(currentPosMs),
                            style = MonoTimecodeStyle.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("pro_transport_timecode")
                        )
                    }
                    if (clipDurationLabel != null) {
                        Text(
                            text = "Klip $clipDurationLabel",
                            style = MonoTimecodeStyle,
                            color = FuturisticCyan.copy(alpha = 0.85f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(
                        onClick = {
                            exoPlayer.seekTo(latestStartMs)
                            currentPosMs = 0L
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pro_transport_start")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "Ke awal klip",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val target = (exoPlayer.currentPosition - 1_000L).coerceAtLeast(latestStartMs)
                            exoPlayer.seekTo(target)
                            currentPosMs = (target - latestStartMs).coerceAtLeast(0L)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pro_transport_back")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FastRewind,
                            contentDescription = "Mundur 1 detik",
                            tint = FuturisticCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = NeonPurple.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (exoPlayer.isPlaying) {
                                    exoPlayer.pause()
                                } else {
                                    val endLimit = latestEndMs
                                    if (exoPlayer.currentPosition < latestStartMs ||
                                        (endLimit != null && exoPlayer.currentPosition >= endLimit)
                                    ) {
                                        exoPlayer.seekTo(latestStartMs)
                                    }
                                    exoPlayer.play()
                                }
                            }
                            .testTag("pro_transport_play_pause")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Jeda" else "Putar",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            val endCap = latestEndMs ?: exoPlayer.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
                            val target = (exoPlayer.currentPosition + 1_000L).coerceAtMost(endCap)
                            exoPlayer.seekTo(target)
                            currentPosMs = (target - latestStartMs).coerceAtLeast(0L)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pro_transport_forward")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FastForward,
                            contentDescription = "Maju 1 detik",
                            tint = FuturisticCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val endCap = (latestEndMs ?: exoPlayer.duration.takeIf { it > 0L } ?: latestStartMs)
                            val target = (endCap - 600L).coerceAtLeast(latestStartMs)
                            exoPlayer.seekTo(target)
                            currentPosMs = (target - latestStartMs).coerceAtLeast(0L)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pro_transport_end")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Ke akhir klip",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
fun ExportProgressBanner(
    state: ExportProgressState,
    onCancel: () -> Unit,
    onOpenExports: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = state !is ExportProgressState.Idle,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            when (state) {
                is ExportProgressState.Exporting -> {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Merender: ${state.clipTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${state.progressPercent}%",
                                style = MonoTimecodeStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { state.progressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onCancel,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(stringResource(R.string.editor_cancel_export))
                            }
                        }
                    }
                }

                is ExportProgressState.Completed -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = StudioEmerald
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.exportedClip.galleryUri != null) {
                                    "Tersimpan di Galeri (${state.exportedClip.containerFormat.shortLabel})"
                                } else {
                                    "Ekspor ${state.exportedClip.containerFormat.shortLabel} Selesai"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioEmerald
                            )
                            Text(
                                text = "${state.exportedClip.title} • ${formatFileSize(state.exportedClip.fileSizeBytes)}",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenExports()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Lihat")
                        }
                    }
                }

                is ExportProgressState.Error -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Tutup"
                            )
                        }
                    }
                }

                ExportProgressState.Idle -> Unit
            }
        }
    }
}

@Composable
fun GlobalUndoRedoControls(
    undoState: UndoHistoryUiState,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    showActionLabel: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = CosmicSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (undoState.canUndo || undoState.canRedo) {
                FuturisticCyan.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = onUndo,
                enabled = undoState.canUndo,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("global_undo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = if (undoState.undoLabel != null) {
                        "${stringResource(R.string.action_undo)}: ${undoState.undoLabel}"
                    } else {
                        stringResource(R.string.action_undo)
                    },
                    tint = if (undoState.canUndo) FuturisticCyan else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(20.dp)
                )
            }

            if (showActionLabel) {
                val labelText = when {
                    undoState.undoLabel != null -> undoState.undoLabel
                    undoState.redoLabel != null -> "Redo: ${undoState.redoLabel}"
                    else -> stringResource(R.string.undo_history_empty)
                }
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (undoState.canUndo || undoState.canRedo) {
                        Color.White.copy(alpha = 0.9f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .widthIn(max = 148.dp)
                        .padding(horizontal = 2.dp)
                )
            }

            IconButton(
                onClick = onRedo,
                enabled = undoState.canRedo,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("global_redo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = if (undoState.redoLabel != null) {
                        "${stringResource(R.string.action_redo)}: ${undoState.redoLabel}"
                    } else {
                        stringResource(R.string.action_redo)
                    },
                    tint = if (undoState.canRedo) NeonPurple else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun BackgroundRenderQueueStrip(
    jobs: List<ExportRenderJob>,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOrPending = jobs.filter { it.isPendingOrActive }
    val activeJob = activeOrPending.firstOrNull { it.status == ExportJobStatus.RENDERING }
        ?: activeOrPending.firstOrNull()
    val completedCount = jobs.count { it.status == ExportJobStatus.COMPLETED }

    AnimatedVisibility(visible = activeOrPending.isNotEmpty()) {
        val currentJob = activeJob ?: return@AnimatedVisibility
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CosmicSurfaceElevated,
            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f)),
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenQueue)
                .testTag("background_render_queue_strip")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.QueuePlayNext,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${stringResource(R.string.export_queue_banner_title)} (${completedCount}/${jobs.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentJob.segmentSnapshot.title} • ${currentJob.progressPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = FuturisticCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(
                        onClick = onOpenQueue,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("background_render_queue_view_button")
                    ) {
                        Text(
                            text = stringResource(R.string.export_queue_view_action),
                            color = FuturisticCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (currentJob.progressPercent / 100f).coerceIn(0f, 1f) },
                    color = FuturisticCyan,
                    trackColor = CosmicSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
fun AiColorGradingCard(
    selectedFilter: VideoFilterPreset,
    brightness: Float,
    onFilterSelected: (VideoFilterPreset) -> Unit,
    onBrightnessChanged: (Float) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wheelShift = remember(selectedFilter, brightness) {
        when (selectedFilter) {
            VideoFilterPreset.NONE -> Offset(0f, -brightness * 0.6f)
            VideoFilterPreset.WARM -> Offset(0.32f, -0.18f - brightness * 0.4f)
            VideoFilterPreset.COOL -> Offset(-0.34f, 0.16f - brightness * 0.4f)
            VideoFilterPreset.VIVID -> Offset(0.22f, 0.28f - brightness * 0.4f)
            VideoFilterPreset.SEPIA -> Offset(0.28f, -0.25f)
            VideoFilterPreset.GRAYSCALE -> Offset(0f, 0f)
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_color_grading_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "AI Color",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                TextButton(
                    onClick = onResetFilters,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = stringResource(R.string.editor_filter_reset),
                        color = FuturisticCyan
                    )
                }
            }

            // 3 Futuristic Color Wheels: Shadows, Midtones, Highlights
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(
                    Triple("Shadows", wheelShift * 0.7f, Color(0xFF6366F1)),
                    Triple("Midtones", wheelShift, FuturisticCyan),
                    Triple("Highlights", wheelShift * -0.55f, NeonMagenta)
                ).forEach { (wheelLabel, offsetVec, accent) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(
                            modifier = Modifier.size(56.dp)
                        ) {
                            val r = size.minDimension / 2f
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        FuturisticCyan,
                                        NeonPurple,
                                        NeonMagenta,
                                        StudioAmber,
                                        StudioEmerald,
                                        FuturisticCyan
                                    )
                                ),
                                radius = r,
                                style = Stroke(width = 8.dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFF0A0F22),
                                radius = r - 7.dp.toPx()
                            )
                            val cx = center.x + (offsetVec.x.coerceIn(-0.45f, 0.45f) * (r * 0.6f))
                            val cy = center.y + (offsetVec.y.coerceIn(-0.45f, 0.45f) * (r * 0.6f))
                            drawCircle(
                                color = accent,
                                radius = 5.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                        }
                        Text(
                            text = wheelLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VideoFilterPreset.entries.forEach { filter ->
                    val selected = filter == selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterSelected(filter) },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.3f),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_color_filter_${filter.name.lowercase()}")
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.editor_brightness_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${(brightness * 200f).toInt()}%",
                        style = MonoTimecodeStyle,
                        color = FuturisticCyan
                    )
                }
                Slider(
                    value = brightness,
                    onValueChange = onBrightnessChanged,
                    valueRange = -0.5f..0.5f,
                    colors = SliderDefaults.colors(
                        thumbColor = FuturisticCyan,
                        activeTrackColor = NeonPurple
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun AudioSpectrumVisualizerCard(
    audioAnalysis: AudioAnalysisSummary?,
    selectedMusicTitle: String?,
    audioMoodLabel: String?,
    audioBpm: Int?,
    includeAudio: Boolean,
    onToggleIncludeAudio: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "audioSpectrumTransition")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spectrumPhase"
    )
    val effectiveBpm = audioAnalysis?.estimatedBpm ?: audioBpm ?: 116
    val moodText = audioAnalysis?.detectedMood?.label ?: audioMoodLabel ?: "Energi Seimbang"

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("audio_spectrum_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Audio Spectrum",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = FuturisticCyan.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "$moodText • $effectiveBpm BPM",
                        style = MonoTimecodeStyle,
                        color = FuturisticCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Equalizer Canvas inspired by reference screenshot
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF070A16),
                border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    val barCount = 26
                    val slotW = size.width / barCount
                    val barW = (slotW * 0.62f).coerceAtLeast(3.dp.toPx())
                    val activeFactor = if (includeAudio || !selectedMusicTitle.isNullOrBlank()) 1f else 0.22f

                    // Subtle horizontal grid lines
                    for (line in 1..3) {
                        val y = size.height * (line / 4f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    for (i in 0 until barCount) {
                        val norm = i / barCount.toFloat()
                        val envelope = 1f - abs(norm - 0.48f) * 1.15f
                        val wave = 0.45f + 0.5f * abs(sin(phase + i * 0.45f))
                        val hFrac = (envelope * wave * activeFactor).coerceIn(0.10f, 0.96f)
                        val barH = size.height * hFrac
                        val x = i * slotW + (slotW - barW) / 2f
                        val barColor = when {
                            norm < 0.38f -> FuturisticCyan
                            norm < 0.72f -> NeonPurple
                            else -> NeonMagenta
                        }
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, size.height - barH),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = selectedMusicTitle ?: stringResource(R.string.editor_include_audio),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    checked = includeAudio,
                    onCheckedChange = onToggleIncludeAudio,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NeonPurple
                    )
                )
            }
        }
    }
}

@Composable
fun ProTimelineDock(
    segments: List<ClipSegment>,
    activeSegment: ClipSegment,
    totalDurationMs: Long,
    thumbnails: List<Bitmap>,
    isLoadingThumbnails: Boolean = false,
    onSelectClip: (Long) -> Unit,
    onAddClip: () -> Unit,
    onDuplicateClip: () -> Unit,
    onDeleteClip: (Long) -> Unit,
    onOpenMusicTool: () -> Unit,
    onOpenHookTool: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalDurationMs.coerceAtLeast(2_000L)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0F22)),
        border = BorderStroke(1.dp, CosmicOutline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pro_timeline_dock")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar: Multi-clip manager header + +Klip & Duplicate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Timeline Multi-Klip (${segments.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onDuplicateClip,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pro_timeline_duplicate_clip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Duplikat klip",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Duplikat", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Button(
                        onClick = onAddClip,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FuturisticBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pro_timeline_add_clip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Tambah klip",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ Klip", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            // Switchable multi-clip pills with delete option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                segments.forEachIndexed { idx, seg ->
                    val isActive = seg.id == activeSegment.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isActive) NeonPurple.copy(alpha = 0.28f) else CosmicSurfaceElevated,
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) FuturisticCyan else CosmicOutline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectClip(seg.id) }
                            .minimumInteractiveComponentSize()
                            .testTag("pro_timeline_clip_chip_${seg.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Klip ${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isActive) FuturisticCyan else Color.White
                                )
                                Text(
                                    text = "${formatTimecode(seg.startMs)}–${formatTimecode(seg.endMs)}",
                                    style = MonoTimecodeStyle,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                            if (segments.size > 1) {
                                IconButton(
                                    onClick = { onDeleteClip(seg.id) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("pro_timeline_delete_clip_${seg.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Hapus klip ${idx + 1}",
                                        tint = Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Time ruler ticks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(0L, safeTotal / 3L, (safeTotal * 2L) / 3L, safeTotal).forEach { tickMs ->
                    Text(
                        text = formatTimecode(tickMs),
                        style = MonoTimecodeStyle,
                        color = Color.White.copy(alpha = 0.55f)
                    )
                }
            }

            // Track 1: Filmstrip Video Track + Playhead needle
            Box(modifier = Modifier.fillMaxWidth()) {
                FilmstripTimelineBar(
                    thumbnails = thumbnails,
                    totalDurationMs = safeTotal,
                    startMs = activeSegment.startMs,
                    endMs = activeSegment.endMs,
                    isLoading = isLoadingThumbnails
                )
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                ) {
                    val needleX = (activeSegment.startMs.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f) * size.width
                    drawLine(
                        color = Color.White,
                        start = Offset(needleX, 0f),
                        end = Offset(needleX, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawCircle(
                        color = FuturisticCyan,
                        radius = 4.dp.toPx(),
                        center = Offset(needleX, 4.dp.toPx())
                    )
                }
            }

            // Track 2: Music Waveform Track (Cyan-Blue)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0E1A36),
                border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenMusicTool)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = "Track Musik",
                        tint = FuturisticCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = activeSegment.selectedMusicTitle ?: "Music",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 110.dp)
                    )
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                    ) {
                        val bars = 38
                        val step = size.width / bars
                        val mid = size.height / 2f
                        for (i in 0 until bars) {
                            val amp = (0.22f + 0.72f * abs(sin(i * 0.55f + 0.4f))) * (size.height / 2f)
                            drawLine(
                                color = FuturisticCyan.copy(alpha = if (activeSegment.selectedMusicUrl != null) 0.9f else 0.35f),
                                start = Offset(i * step + step / 2f, mid - amp),
                                end = Offset(i * step + step / 2f, mid + amp),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }
                }
            }

            // Track 3: Sound FX / Hook Track (Neon Purple) + '+' Quick Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1A1038),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenHookTool)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Track Efek & Hook",
                            tint = NeonMagenta,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (activeSegment.showIntroHook) "Hook FX" else "Sound FX",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1
                        )
                        Canvas(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                        ) {
                            val bars = 34
                            val step = size.width / bars
                            val mid = size.height / 2f
                            for (i in 0 until bars) {
                                val amp = (0.18f + 0.76f * abs(sin(i * 0.7f + 1.2f))) * (size.height / 2f)
                                drawLine(
                                    color = NeonPurple.copy(alpha = 0.85f),
                                    start = Offset(i * step + step / 2f, mid - amp),
                                    end = Offset(i * step + step / 2f, mid + amp),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(width = 48.dp, height = 38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onAddClip)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Tambah klip ke track",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}


