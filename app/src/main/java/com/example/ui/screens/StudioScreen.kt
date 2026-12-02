package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.network.PopularVideosCatalog
import com.example.data.network.SocialLinkResolver
import com.example.domain.model.AspectRatioPreset
import com.example.domain.model.ClipProject
import com.example.domain.model.CloudAutoUpdateState
import com.example.domain.model.ExportContainerFormat
import com.example.domain.model.PopularVideoItem
import com.example.domain.model.SocialSourcePlatform
import com.example.domain.model.StudioImportSource
import com.example.domain.model.TargetPlatform
import com.example.domain.model.UndoHistoryUiState
import com.example.domain.model.VideoFilterPreset
import com.example.ui.components.MainVideoPlayer
import com.example.ui.components.ProEditionCapabilitiesDialog
import com.example.ui.components.SocialLinkPreviewCard
import com.example.ui.components.StudioHelpDialog
import com.example.ui.components.StudioSettingsDialog
import com.example.ui.components.V10AiAutoClipCard
import com.example.ui.components.V10ClipEditorCard
import com.example.ui.components.V10EmptyPreviewStage
import com.example.ui.components.V10ExportStudioCard
import com.example.ui.components.V10FeaturesChecklistCard
import com.example.ui.components.V10ImportVideoCard
import com.example.ui.components.V10StatusFooterStrip
import com.example.ui.components.V10StudioTopHeader
import com.example.ui.components.V10SubtitleStudioCard
import com.example.ui.components.V10WelcomeHeroBanner
import com.example.ui.components.VideoFilterControlsCard
import com.example.ui.components.formatDurationShort
import com.example.ui.state.CloudSyncUiState
import com.example.ui.state.StudioUiState
import com.example.ui.theme.CosmicBackground
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.FuturisticBlue
import com.example.ui.theme.FuturisticCyan
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudioScreen(
    studioState: StudioUiState,
    recentProjects: List<ClipProject>,
    isExporting: Boolean,
    batchQueueCount: Int,
    isBatchRunning: Boolean,
    exportRenderQueueCount: Int = 0,
    isRenderQueueRunning: Boolean = false,
    undoState: UndoHistoryUiState = UndoHistoryUiState(),
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    onImportSourceChanged: (StudioImportSource) -> Unit,
    onLinkInputChanged: (String) -> Unit,
    onResolveSocialLink: () -> Unit,
    onDirectExportLink: (String) -> Unit = {},
    onEnqueueSingleUrl: (String) -> Unit,
    onVideoPicked: (Uri) -> Unit,
    onMediaResolved: (String, Long, Int, Int) -> Unit = { _, _, _, _ -> },
    onEnqueueMultipleVideos: (List<Uri>) -> Unit,
    onOpenBatchQueue: () -> Unit,
    onStudioTrimChanged: (Long, Long) -> Unit,
    onFilterSelected: (VideoFilterPreset) -> Unit,
    onBrightnessChanged: (Float) -> Unit,
    onResetFilters: () -> Unit,
    onSuggestTimestamps: () -> Unit,
    onFindLocalHighlights: () -> Unit = {},
    onClearLocalHighlights: () -> Unit = {},
    onSelectLocalHighlight: (Int) -> Unit = {},
    onExportManualClip: () -> Unit,
    onEnqueueManualClip: () -> Unit = {},
    onPlatformSelected: (TargetPlatform) -> Unit,
    onAspectRatioSelected: (AspectRatioPreset) -> Unit = {},
    onContainerFormatSelected: (ExportContainerFormat) -> Unit = {},
    onClearSelectedVideo: () -> Unit = {},
    onClearStudioNotice: () -> Unit = {},
    onOpenClipEditor: () -> Unit = {},
    onOpenSubtitleStudio: () -> Unit = {},
    onOpenExportsGallery: () -> Unit = {},
    onFocusTopicChanged: (String) -> Unit,
    onWatermarkChanged: (Boolean) -> Unit = {},
    onAnalyzeClick: () -> Unit,
    onSelectPopularVideo: (PopularVideoItem) -> Unit,
    onSeeAllPopular: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onOpenWebStudio: () -> Unit = {},
    onSwitchToWebMode: () -> Unit = {},
    userDisplayName: String? = null,
    cloudSyncState: CloudSyncUiState = CloudSyncUiState.Synced(0),
    cloudUpdateState: CloudAutoUpdateState = CloudAutoUpdateState(),
    onSyncCloudNow: () -> Unit = {},
    onToggleAutoCloudUpdate: (Boolean) -> Unit = {},
    onUpdateCloudFeedUrl: (String) -> Unit = {},
    onCheckPlayStoreUpdate: () -> Unit = {},
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedLinkHint by remember { mutableStateOf("https://youtu.be/... atau https://vt.tiktok.com/...") }
    var showCloudUpdateDialog by remember { mutableStateOf(false) }
    var showProCapabilitiesDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showFilterPanel by remember { mutableStateOf(false) }
    var showFullscreenPlayer by remember { mutableStateOf(false) }
    val popularCatalogItems by PopularVideosCatalog.itemsFlow.collectAsStateWithLifecycle()

    val videoKey = studioState.selectedVideo?.uriString ?: "empty"
    var playheadPositionMs by remember(videoKey) { mutableLongStateOf(0L) }
    var seekRequest by remember(videoKey) { mutableStateOf<Pair<Long, Long>?>(null) }
    var playRangeRequest by remember(videoKey) { mutableStateOf<Triple<Long, Long, Long>?>(null) }
    var triggerNonce by remember { mutableLongStateOf(0L) }
    var socialPlayTriggerNonce by remember(videoKey) { mutableLongStateOf(0L) }

    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                onVideoPicked(uri)
            }
        }
    )

    val openMultipleDocumentsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                onEnqueueMultipleVideos(uris)
            }
        }
    )

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onVideoPicked(uri)
            }
        }
    )

    val multiVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 15),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                onEnqueueMultipleVideos(uris)
            }
        }
    )

    val launchDocumentPicker: () -> Unit = {
        onImportSourceChanged(StudioImportSource.GALLERY)
        runCatching {
            openDocumentLauncher.launch(arrayOf("video/*"))
        }.let {}
    }

    val launchPhotoPicker: () -> Unit = {
        onImportSourceChanged(StudioImportSource.GALLERY)
        runCatching {
            videoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
            )
        }.onFailure {
            runCatching { openDocumentLauncher.launch(arrayOf("video/*")) }
        }.let {}
    }

    val launchMultiPhotoPicker: () -> Unit = {
        runCatching {
            multiVideoLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
            )
        }.onFailure {
            runCatching { openMultipleDocumentsLauncher.launch(arrayOf("video/*")) }
        }.let {}
    }

    LaunchedEffect(studioState.selectedVideo?.uriString, studioState.isLoadingVideo) {
        if (studioState.selectedVideo != null) {
            lazyListState.animateScrollToItem(2)
        }
    }

    val activeVideo = studioState.selectedVideo
    val hasPlayableVideo = activeVideo != null && activeVideo.hasPlayableStream
    val totalBatchJobs = batchQueueCount + exportRenderQueueCount

    val previewStageContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (activeVideo != null) {
                if (activeVideo.hasPlayableStream) {
                    MainVideoPlayer(
                        videoUri = Uri.parse(activeVideo.uriString),
                        videoWidth = activeVideo.width,
                        videoHeight = activeVideo.height,
                        videoFilter = studioState.selectedFilter,
                        brightness = studioState.brightness,
                        autoPlay = true,
                        seekRequest = seekRequest,
                        playRangeRequest = playRangeRequest,
                        onPositionChanged = { pos -> playheadPositionMs = pos },
                        onMediaResolved = { dur, w, h ->
                            onMediaResolved(activeVideo.uriString, dur, w, h)
                        },
                        onPickAnotherVideo = launchPhotoPicker,
                        onSwitchToWebMode = onSwitchToWebMode,
                        onOpenFullscreen = { showFullscreenPlayer = true },
                        onOpenSettings = { showFilterPanel = !showFilterPanel }
                    )
                } else {
                    SocialLinkPreviewCard(
                        title = activeVideo.title,
                        platformName = activeVideo.sourcePlatform?.displayName ?: "Sosial Media",
                        authorName = activeVideo.authorName,
                        thumbnailUrl = activeVideo.thumbnailUrl,
                        statusNote = activeVideo.streamStatusNote,
                        onAttachLocalVideo = launchPhotoPicker,
                        originalUrl = activeVideo.originalShareUrl ?: activeVideo.uriString,
                        resolvedUrl = activeVideo.uriString,
                        playTriggerNonce = socialPlayTriggerNonce
                    )
                }
            } else {
                V10EmptyPreviewStage(
                    onPickVideo = launchPhotoPicker,
                    onOpenSettings = { showSettingsDialog = true }
                )
            }

            AnimatedVisibility(visible = hasPlayableVideo && showFilterPanel) {
                VideoFilterControlsCard(
                    selectedFilter = studioState.selectedFilter,
                    brightness = studioState.brightness,
                    onFilterSelected = onFilterSelected,
                    onBrightnessChanged = onBrightnessChanged,
                    onResetFilters = onResetFilters
                )
            }
        }
    }

    val importVideoCardContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            V10ImportVideoCard(
                onPickVideo = launchPhotoPicker,
                onPickDocument = launchDocumentPicker,
                onToggleLinkInput = {
                    val next = if (studioState.importSource == StudioImportSource.SOCIAL_LINK) {
                        StudioImportSource.GALLERY
                    } else {
                        StudioImportSource.SOCIAL_LINK
                    }
                    onImportSourceChanged(next)
                },
                onPickYouTube = {
                    selectedLinkHint = "https://youtu.be/... atau youtube.com/watch?v=..."
                    onImportSourceChanged(StudioImportSource.SOCIAL_LINK)
                },
                onPickTikTok = {
                    selectedLinkHint = "https://vt.tiktok.com/... atau tiktok.com/@user/video/..."
                    onImportSourceChanged(StudioImportSource.SOCIAL_LINK)
                },
                onPickInstagram = {
                    selectedLinkHint = "https://instagram.com/reel/... atau URL video lainnya"
                    onImportSourceChanged(StudioImportSource.SOCIAL_LINK)
                },
                onPickFacebook = {
                    selectedLinkHint = "https://fb.watch/... atau facebook.com/reel/..."
                    onImportSourceChanged(StudioImportSource.SOCIAL_LINK)
                },
                onPickX = {
                    selectedLinkHint = "https://x.com/user/status/... atau twitter.com/..."
                    onImportSourceChanged(StudioImportSource.SOCIAL_LINK)
                },
                isLoadingVideo = studioState.isLoadingVideo,
                isLinkInputVisible = studioState.importSource == StudioImportSource.SOCIAL_LINK
            )

            AnimatedVisibility(visible = studioState.importSource == StudioImportSource.SOCIAL_LINK) {
                SocialLinkImportCard(
                    linkInput = studioState.linkInput,
                    placeholderHint = selectedLinkHint,
                    isLoading = studioState.isLoadingVideo,
                    isExporting = isExporting,
                    onLinkInputChanged = onLinkInputChanged,
                    onResolveClick = onResolveSocialLink,
                    onDirectExportClick = { onDirectExportLink(studioState.linkInput) },
                    onEnqueueUrl = { onEnqueueSingleUrl(studioState.linkInput) }
                )
            }
        }
    }

    val clipEditorCardContent: @Composable () -> Unit = {
        V10ClipEditorCard(
            hasVideo = activeVideo != null,
            thumbnails = studioState.filmstripThumbnails,
            isLoadingThumbnails = studioState.isLoadingThumbnails,
            totalDurationMs = activeVideo?.durationMs ?: 30_000L,
            trimStartMs = studioState.trimStartMs,
            trimEndMs = if (activeVideo != null) studioState.trimEndMs else 15_000L,
            playheadPositionMs = playheadPositionMs,
            isSuggestingTimestamps = studioState.isSuggestingTimestamps,
            suggestedHighlights = studioState.suggestedHighlights,
            onRangeChanged = onStudioTrimChanged,
            onSeekPreview = { targetMs ->
                triggerNonce += 1L
                seekRequest = targetMs to triggerNonce
            },
            onSetStartToPlayhead = {
                if (activeVideo == null) {
                    launchPhotoPicker()
                } else {
                    val safeEnd = studioState.trimEndMs.coerceAtLeast(1_000L)
                    val nextStart = playheadPositionMs.coerceIn(0L, (safeEnd - 1_000L).coerceAtLeast(0L))
                    onStudioTrimChanged(nextStart, safeEnd)
                }
            },
            onSetEndToPlayhead = {
                if (activeVideo == null) {
                    launchPhotoPicker()
                } else {
                    val maxDur = activeVideo.durationMs.coerceAtLeast(1_500L)
                    val safeStart = studioState.trimStartMs.coerceIn(0L, maxDur - 1_000L)
                    val nextEnd = playheadPositionMs.coerceIn((safeStart + 1_000L).coerceAtMost(maxDur), maxDur)
                    onStudioTrimChanged(safeStart, nextEnd)
                }
            },
            onPreviewClip = {
                if (activeVideo == null) {
                    launchPhotoPicker()
                } else if (!hasPlayableVideo) {
                    socialPlayTriggerNonce += 1L
                    coroutineScope.launch {
                        lazyListState.animateScrollToItem(2)
                    }
                } else {
                    triggerNonce += 1L
                    playRangeRequest = Triple(studioState.trimStartMs, studioState.trimEndMs, triggerNonce)
                }
            },
            onDeleteClip = {
                if (activeVideo != null) {
                    onClearSelectedVideo()
                } else {
                    launchPhotoPicker()
                }
            },
            onOpenFullEditor = {
                if (activeVideo == null && recentProjects.isEmpty()) {
                    launchPhotoPicker()
                } else {
                    onOpenClipEditor()
                }
            },
            onSuggestTimestamps = onSuggestTimestamps
        )
    }

    val subtitleCardContent: @Composable () -> Unit = {
        V10SubtitleStudioCard(
            onAddSubtitleClick = {
                if (activeVideo == null && recentProjects.isEmpty()) {
                    launchPhotoPicker()
                } else {
                    onOpenSubtitleStudio()
                }
            }
        )
    }

    val aiAutoClipCardContent: @Composable () -> Unit = {
        V10AiAutoClipCard(
            hasVideo = activeVideo != null,
            isAnalyzing = studioState.isAnalyzing,
            focusTopic = studioState.focusTopic,
            isFindingLocalHighlights = studioState.isFindingLocalHighlights,
            localHighlightStatus = studioState.localHighlightStatus,
            localSceneHighlights = studioState.localSceneHighlights,
            selectedLocalHighlightIndex = studioState.selectedLocalHighlightIndex,
            onFocusTopicChanged = onFocusTopicChanged,
            onAnalyzeClick = {
                if (activeVideo == null) {
                    launchPhotoPicker()
                } else {
                    onAnalyzeClick()
                }
            },
            onFindLocalHighlights = onFindLocalHighlights,
            onClearLocalHighlights = onClearLocalHighlights,
            onSelectLocalHighlight = { index ->
                onSelectLocalHighlight(index)
                val item = studioState.localSceneHighlights.getOrNull(index)
                if (item != null) {
                    triggerNonce += 1L
                    seekRequest = item.startMs to triggerNonce
                }
            }
        )
    }

    val exportStudioCardContent: @Composable () -> Unit = {
        V10ExportStudioCard(
            hasVideo = activeVideo != null,
            isExporting = isExporting,
            selectedFormat = studioState.selectedContainerFormat,
            selectedAspectRatio = studioState.selectedAspectRatio,
            selectedPlatform = studioState.selectedPlatform,
            includeWatermark = studioState.includeWatermark,
            onExportVideo = {
                if (activeVideo == null) {
                    launchPhotoPicker()
                } else {
                    onExportManualClip()
                }
            },
            onEnqueueExport = {
                if (activeVideo == null) {
                    launchPhotoPicker()
                } else {
                    onEnqueueManualClip()
                }
            },
            onFormatSelected = onContainerFormatSelected,
            onRatioSelected = onAspectRatioSelected,
            onPlatformSelected = onPlatformSelected,
            onWatermarkChanged = onWatermarkChanged
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        val isBentoWide = maxWidth >= 720.dp

        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1120.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                V10StudioTopHeader(
                    undoState = undoState,
                    notificationCount = totalBatchJobs,
                    onUndo = onUndo,
                    onRedo = onRedo,
                    onOpenProInfo = { showProCapabilitiesDialog = true },
                    onOpenNotifications = onOpenBatchQueue,
                    onOpenSettings = { showSettingsDialog = true }
                )
            }

            item(key = "welcome_banner") {
                V10WelcomeHeroBanner()
            }

            if (studioState.isLoadingVideo) {
                item(key = "loading_video_workspace") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CosmicSurface,
                        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loading_video_workspace_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = FuturisticCyan,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Membuka & Memeriksa File Video…",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Menyiapkan akses pemutar HD & timeline klip",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }
            }

            if (studioState.errorMessage != null) {
                item(key = "studio_notice") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CosmicSurfaceElevated,
                        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = FuturisticCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = studioState.errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onClearStudioNotice,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dismiss_studio_notice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Tutup pesan informasi",
                                    tint = Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isBentoWide) {
                // Expanded Bento Grid mirroring the reference dashboard
                item(key = "bento_main_grid") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.42f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            previewStageContent()
                            clipEditorCardContent()
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            importVideoCardContent()
                            V10FeaturesChecklistCard()
                        }
                    }
                }

                item(key = "bento_bottom_cards") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(1f)) { subtitleCardContent() }
                        Box(modifier = Modifier.weight(1.1f)) { aiAutoClipCardContent() }
                        Box(modifier = Modifier.weight(1f)) { exportStudioCardContent() }
                    }
                }
            } else {
                // Mobile portrait vertical stack matching all 5 workflow sections cleanly
                item(key = "preview_stage") {
                    previewStageContent()
                }
                item(key = "import_card") {
                    importVideoCardContent()
                }
                item(key = "clip_editor_card") {
                    clipEditorCardContent()
                }
                item(key = "subtitle_card") {
                    subtitleCardContent()
                }
                item(key = "ai_autoclip_card") {
                    aiAutoClipCardContent()
                }
                item(key = "export_studio_card") {
                    exportStudioCardContent()
                }
                item(key = "features_card") {
                    V10FeaturesChecklistCard()
                }
            }

            item(key = "batch_card") {
                BatchQueueHomeCard(
                    queueCount = totalBatchJobs,
                    isBatchRunning = isBatchRunning || isRenderQueueRunning,
                    onPickMultiple = launchMultiPhotoPicker,
                    onOpenQueue = onOpenBatchQueue
                )
            }

            if (userDisplayName != null) {
                item(key = "cloud_bar") {
                    CloudAccountStatusBar(
                        displayName = userDisplayName,
                        cloudSyncState = cloudSyncState,
                        cloudUpdateState = cloudUpdateState,
                        onOpenCloudUpdates = { showCloudUpdateDialog = true },
                        onSignOut = onSignOut
                    )
                }
            }

            item(key = "popular_carousel") {
                PopularTodayCarousel(
                    items = popularCatalogItems,
                    onSelectPopularVideo = onSelectPopularVideo,
                    onSeeAll = onSeeAllPopular
                )
            }

            item(key = "recent_header") {
                Text(
                    text = stringResource(R.string.studio_recent_projects),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (recentProjects.isEmpty()) {
                item(key = "no_projects") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MovieCreation,
                                contentDescription = null,
                                tint = NeonPurple
                            )
                            Text(
                                text = stringResource(R.string.studio_no_projects),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(recentProjects, key = { it.id }) { project ->
                    RecentProjectCard(
                        project = project,
                        onOpen = { onOpenProject(project.id) },
                        onDelete = { onDeleteProject(project.id) }
                    )
                }
            }

            item(key = "status_footer") {
                V10StatusFooterStrip(onOpenExports = onOpenExportsGallery)
            }
        }

        if (showFullscreenPlayer && activeVideo != null && activeVideo.hasPlayableStream) {
            Dialog(
                onDismissRequest = { showFullscreenPlayer = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    color = CosmicBackground,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeVideo.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { showFullscreenPlayer = false },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Tutup layar penuh", tint = Color.White)
                            }
                        }
                        MainVideoPlayer(
                            videoUri = Uri.parse(activeVideo.uriString),
                            videoWidth = activeVideo.width,
                            videoHeight = activeVideo.height,
                            videoFilter = studioState.selectedFilter,
                            brightness = studioState.brightness,
                            autoPlay = true,
                            onMediaResolved = { dur, w, h ->
                                onMediaResolved(activeVideo.uriString, dur, w, h)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showFullscreenPlayer = false
                                    onOpenClipEditor()
                                },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Text("Buka Editor Studio Pro", color = FuturisticCyan)
                            }
                            Button(
                                onClick = { showFullscreenPlayer = false },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Text("Selesai")
                            }
                        }
                    }
                }
            }
        }

        if (showCloudUpdateDialog) {
            CloudAutoUpdateDialog(
                state = cloudUpdateState,
                onDismiss = { showCloudUpdateDialog = false },
                onToggleAutoUpdate = onToggleAutoCloudUpdate,
                onSyncNow = onSyncCloudNow,
                onSaveFeedUrl = onUpdateCloudFeedUrl,
                onCheckPlayStoreUpdate = onCheckPlayStoreUpdate
            )
        }

        if (showProCapabilitiesDialog) {
            ProEditionCapabilitiesDialog(
                onDismiss = { showProCapabilitiesDialog = false },
                onOpenBatchQueue = onOpenBatchQueue
            )
        }

        if (showSettingsDialog) {
            StudioSettingsDialog(
                userDisplayName = userDisplayName,
                cloudSyncState = cloudSyncState,
                onDismiss = { showSettingsDialog = false },
                onOpenCloudUpdates = { showCloudUpdateDialog = true },
                onOpenBatchQueue = onOpenBatchQueue,
                onOpenWebStudio = onOpenWebStudio,
                onSignOut = onSignOut
            )
        }

        if (showHelpDialog) {
            StudioHelpDialog(onDismiss = { showHelpDialog = false })
        }
    }
}

@Composable
private fun CloudAccountStatusBar(
    displayName: String,
    cloudSyncState: CloudSyncUiState,
    cloudUpdateState: CloudAutoUpdateState,
    onOpenCloudUpdates: () -> Unit,
    onSignOut: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CosmicSurface,
        border = BorderStroke(
            1.dp,
            when (cloudSyncState) {
                is CloudSyncUiState.Error -> StudioAmber.copy(alpha = 0.6f)
                else -> CosmicOutline.copy(alpha = 0.75f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cloud_account_status_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = displayName,
                    tint = FuturisticCyan,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val (syncIcon, syncColor, syncText) = when (cloudSyncState) {
                            is CloudSyncUiState.Loading -> Triple(
                                Icons.Filled.CloudSync,
                                StudioAmber,
                                "Menyinkronkan Cloud Firestore…"
                            )
                            is CloudSyncUiState.Synced -> Triple(
                                Icons.Filled.CloudDone,
                                FuturisticCyan,
                                "${stringResource(R.string.cloud_sync_active)} • ${cloudSyncState.cloudProjectsCount} proyek"
                            )
                            is CloudSyncUiState.Error -> Triple(
                                Icons.Filled.CloudSync,
                                StudioAmber,
                                cloudSyncState.message
                            )
                        }
                        Icon(
                            imageVector = syncIcon,
                            contentDescription = null,
                            tint = syncColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = syncText,
                            style = MaterialTheme.typography.labelSmall,
                            color = syncColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (cloudUpdateState.autoUpdateEnabled) {
                        StudioEmerald.copy(alpha = 0.16f)
                    } else {
                        CosmicSurfaceElevated
                    },
                    border = BorderStroke(
                        1.dp,
                        if (cloudUpdateState.autoUpdateEnabled) {
                            StudioEmerald.copy(alpha = 0.7f)
                        } else {
                            CosmicOutline
                        }
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenCloudUpdates)
                        .testTag("cloud_auto_update_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (cloudUpdateState.isSyncing) {
                            CircularProgressIndicator(
                                color = FuturisticCyan,
                                strokeWidth = 1.8.dp,
                                modifier = Modifier.size(12.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Autorenew,
                                contentDescription = stringResource(R.string.cloud_update_dialog_title),
                                tint = if (cloudUpdateState.autoUpdateEnabled) StudioEmerald else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (cloudUpdateState.isSyncing) {
                                stringResource(R.string.cloud_update_chip_syncing)
                            } else {
                                stringResource(R.string.cloud_update_chip_active)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (cloudUpdateState.autoUpdateEnabled) Color(0xFF6EE7B7) else Color.White
                        )
                    }
                }

                TextButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.account_sign_out),
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.account_sign_out),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BatchQueueHomeCard(
    queueCount: Int,
    isBatchRunning: Boolean,
    onPickMultiple: () -> Unit,
    onOpenQueue: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(
            width = if (isBatchRunning) 1.5.dp else 1.dp,
            color = if (isBatchRunning) FuturisticCyan else NeonPurple.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenQueue)
            .testTag("home_batch_queue_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NeonPurple.copy(alpha = 0.2f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.QueuePlayNext,
                            contentDescription = null,
                            tint = FuturisticCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.batch_queue_home_card_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.batch_queue_home_card_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (queueCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isBatchRunning) FuturisticCyan.copy(alpha = 0.22f) else NeonPurple.copy(alpha = 0.24f)
                    ) {
                        Text(
                            text = if (isBatchRunning) "Aktif ($queueCount)" else "$queueCount item",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isBatchRunning) FuturisticCyan else Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPickMultiple,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_pick_multiple_videos_button")
                ) {
                    Text(
                        text = stringResource(R.string.batch_queue_pick_multiple),
                        color = FuturisticCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Button(
                    onClick = onOpenQueue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_open_batch_queue_button")
                ) {
                    Text(
                        text = if (queueCount > 0) "Lihat Antrean ($queueCount)" else "Buka Antrean",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun PopularTodayCarousel(
    items: List<PopularVideoItem>,
    onSelectPopularVideo: (PopularVideoItem) -> Unit,
    onSeeAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = StudioAmber,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.home_popular_today),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            TextButton(
                onClick = onSeeAll,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("see_all_popular_button")
            ) {
                Text(
                    text = stringResource(R.string.home_see_all),
                    color = FuturisticCyan,
                    style = MaterialTheme.typography.labelLarge
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = FuturisticCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                    border = BorderStroke(1.dp, CosmicOutline),
                    modifier = Modifier
                        .width(260.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectPopularVideo(item) }
                        .testTag("popular_carousel_card_${item.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 96.dp, height = 66.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CosmicSurfaceElevated)
                        ) {
                            AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xCC070914),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                            ) {
                                Text(
                                    text = formatDurationShort(item.durationMs),
                                    style = MonoTimecodeStyle,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = platformAccentColor(item.platform).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = item.platform.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = platformAccentColor(item.platform),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.viewsLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = FuturisticBlue,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Muat video",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun platformAccentColor(platform: SocialSourcePlatform): Color = when (platform) {
    SocialSourcePlatform.YOUTUBE -> Color(0xFFFF6B6B)
    SocialSourcePlatform.TIKTOK -> FuturisticCyan
    SocialSourcePlatform.INSTAGRAM -> NeonMagenta
    else -> NeonPurple
}

@Composable
private fun SocialLinkImportCard(
    linkInput: String,
    placeholderHint: String,
    isLoading: Boolean,
    isExporting: Boolean,
    onLinkInputChanged: (String) -> Unit,
    onResolveClick: () -> Unit,
    onDirectExportClick: () -> Unit,
    onEnqueueUrl: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val linkResolver = remember { SocialLinkResolver() }
    val detectedPlatform = remember(linkInput) {
        val url = linkResolver.extractFirstUrl(linkInput)
        if (url != null) linkResolver.detectPlatform(url) else null
    }
    val supportedPlatforms = listOf("YouTube", "TikTok", "Instagram", "Facebook", "X / Twitter", "Threads", "Vimeo", "URL .mp4")

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f))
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Link, contentDescription = null, tint = FuturisticCyan)
                    Text(
                        text = stringResource(R.string.studio_link_card_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                if (detectedPlatform != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = platformAccentColor(detectedPlatform).copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, platformAccentColor(detectedPlatform).copy(alpha = 0.8f)),
                        modifier = Modifier.testTag("detected_social_platform_badge")
                    ) {
                        Text(
                            text = "Terdeteksi: ${detectedPlatform.displayName}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                supportedPlatforms.forEach { label ->
                    val isMatched = detectedPlatform != null && (
                        label.equals(detectedPlatform.displayName, ignoreCase = true) ||
                            (detectedPlatform == SocialSourcePlatform.DIRECT_LINK && label == "URL .mp4")
                        )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isMatched) NeonPurple.copy(alpha = 0.35f) else CosmicSurfaceElevated,
                        border = BorderStroke(1.dp, if (isMatched) FuturisticCyan else CosmicOutline)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isMatched) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isMatched) Color.White else FuturisticCyan,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = linkInput,
                onValueChange = onLinkInputChanged,
                label = { Text(stringResource(R.string.studio_link_input_label)) },
                placeholder = { Text(placeholderHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (linkInput.isNotEmpty()) {
                            IconButton(
                                onClick = { onLinkInputChanged("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = "Hapus link")
                            }
                        }
                        IconButton(
                            onClick = {
                                val pasted = clipboard.getText()?.text.orEmpty()
                                if (pasted.isNotBlank()) {
                                    onLinkInputChanged(pasted)
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("paste_link_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentPaste,
                                contentDescription = stringResource(R.string.studio_link_paste),
                                tint = FuturisticCyan
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("social_link_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onResolveClick,
                    enabled = linkInput.isNotBlank() && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(46.dp)
                        .testTag("fetch_social_link_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(17.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.studio_link_fetching), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    } else {
                        Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.studio_link_fetch_button),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = onEnqueueUrl,
                    enabled = linkInput.isNotBlank() && !isLoading,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(46.dp)
                        .testTag("enqueue_single_url_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.QueuePlayNext,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.home_quick_url_add_batch),
                        color = FuturisticCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Button(
                onClick = onDirectExportClick,
                enabled = linkInput.isNotBlank() && !isLoading && !isExporting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0E7490),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("direct_export_link_button")
            ) {
                Icon(Icons.Filled.MovieCreation, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.studio_link_direct_export_cta),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentProjectCard(
    project: ClipProject,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .testTag("recent_project_card_${project.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonPurple.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (!project.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = project.thumbnailUrl,
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = if (project.sourcePlatformName != null) Icons.Filled.Link else Icons.Filled.MovieCreation,
                        contentDescription = null,
                        tint = FuturisticCyan
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sourcePrefix = if (!project.sourcePlatformName.isNullOrBlank()) "${project.sourcePlatformName} • " else ""
                Text(
                    text = "$sourcePrefix${project.targetPlatform.displayName} • ${formatDurationShort(project.durationMs)}",
                    style = MonoTimecodeStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Hapus proyek",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Buka proyek",
                tint = FuturisticCyan
            )
        }
    }
}

@Composable
private fun CloudAutoUpdateDialog(
    state: CloudAutoUpdateState,
    onDismiss: () -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onSaveFeedUrl: (String) -> Unit,
    onCheckPlayStoreUpdate: () -> Unit
) {
    var feedUrlInput by remember(state.customFeedUrl) { mutableStateOf(state.customFeedUrl) }
    val timeText = remember(state.lastSyncedAtMs) {
        if (state.lastSyncedAtMs <= 0L) {
            "Belum pernah"
        } else {
            SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(state.lastSyncedAtMs))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = FuturisticCyan)
                Text(
                    text = stringResource(R.string.cloud_update_dialog_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = stringResource(R.string.cloud_update_toggle_title),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.cloud_update_toggle_desc),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                        Switch(
                            checked = state.autoUpdateEnabled,
                            onCheckedChange = onToggleAutoUpdate,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StudioEmerald
                            ),
                            modifier = Modifier.testTag("cloud_auto_update_switch")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.dp, CosmicOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Status: ${state.statusNote}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = StudioEmerald
                        )
                        Text(
                            text = "Versi Katalog: ${state.catalogVersion} • ${state.cloudCatalogCount} video aktif",
                            style = MonoTimecodeStyle,
                            color = Color(0xFFCBD5E1)
                        )
                        Text(
                            text = "Terakhir sinkron: $timeText",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                        Text(
                            text = state.latestReleaseNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }

                OutlinedTextField(
                    value = feedUrlInput,
                    onValueChange = { feedUrlInput = it },
                    label = { Text("URL Katalog JSON Cloud (Opsional)") },
                    placeholder = { Text("https://domainanda.com/catalog.json") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cloud_feed_url_input")
                )

                Button(
                    onClick = {
                        if (feedUrlInput.trim() != state.customFeedUrl) {
                            onSaveFeedUrl(feedUrlInput)
                        } else {
                            onSyncNow()
                        }
                    },
                    enabled = !state.isSyncing,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("sync_cloud_now_button")
                ) {
                    if (state.isSyncing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = stringResource(R.string.cloud_update_sync_now),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onCheckPlayStoreUpdate,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("play_store_update_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdate,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.cloud_update_play_store_cta),
                        color = FuturisticCyan,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = FuturisticCyan)
            }
        }
    )
}
