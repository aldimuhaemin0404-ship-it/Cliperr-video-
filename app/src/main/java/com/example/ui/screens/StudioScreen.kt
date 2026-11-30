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
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.network.PopularVideosCatalog
import com.example.data.network.SocialLinkResolver
import com.example.domain.model.ClipProject
import com.example.domain.model.ClipSegment
import com.example.domain.model.CloudAutoUpdateState
import com.example.domain.model.PopularVideoItem
import com.example.domain.model.SocialSourcePlatform
import com.example.domain.model.StudioImportSource
import com.example.domain.model.TargetPlatform
import com.example.domain.model.UndoHistoryUiState
import com.example.domain.model.VideoFilterPreset
import com.example.domain.model.VideoMetadata
import com.example.ui.components.AiDemoNoticeBanner
import com.example.ui.components.AiRobotMascot
import com.example.ui.components.AldiLogoClapperboard
import com.example.ui.components.ClipTimestampRangeSelector
import com.example.ui.components.GlobalUndoRedoControls
import com.example.ui.components.MainVideoPlayer
import com.example.ui.components.SocialLinkPreviewCard
import com.example.ui.components.VideoFilterControlsCard
import com.example.ui.components.formatDurationShort
import com.example.ui.components.formatTimecode
import com.example.ui.state.CloudSyncUiState
import com.example.ui.state.StudioUiState
import com.example.ui.theme.ActionButtonGradient
import com.example.ui.theme.BrandNeonGradient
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
    onFocusTopicChanged: (String) -> Unit,
    onWatermarkChanged: (Boolean) -> Unit = {},
    onAnalyzeClick: () -> Unit,
    onSelectPopularVideo: (PopularVideoItem) -> Unit,
    onSeeAllPopular: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onOpenWebStudio: () -> Unit = {},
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
    val popularCatalogItems by PopularVideosCatalog.itemsFlow.collectAsStateWithLifecycle()

    val lazyListState = rememberLazyListState()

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
        val targetKey = when {
            studioState.isLoadingVideo -> "loading_video_workspace"
            studioState.selectedVideo != null -> "selected_video_workspace"
            else -> null
        } ?: return@LaunchedEffect
        val idx = lazyListState.layoutInfo.totalItemsCount.takeIf { it > 0 }?.let {
            val keys = listOfNotNull(
                "header",
                if (userDisplayName != null) "cloud_bar" else null,
                "hero",
                "source_grid",
                "batch_card",
                if (studioState.importSource == StudioImportSource.SOCIAL_LINK) "social_input" else null,
                "ai_notice",
                if (studioState.errorMessage != null) "studio_notice" else null,
                if (studioState.isLoadingVideo) "loading_video_workspace" else null,
                "selected_video_workspace"
            )
            keys.indexOf(targetKey).takeIf { i -> i >= 0 }
        }
        if (idx != null) {
            lazyListState.animateScrollToItem(idx)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                HomeTopHeader(
                    undoState = undoState,
                    onUndo = onUndo,
                    onRedo = onRedo,
                    onOpenWebStudio = onOpenWebStudio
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

            item(key = "hero") {
                StudioHeroCard(
                    hasSelectedVideo = studioState.selectedVideo != null,
                    isLoadingVideo = studioState.isLoadingVideo,
                    onPickVideo = launchPhotoPicker,
                    onPickDocument = { launchDocumentPicker() }
                )
            }

            item(key = "source_grid") {
                SourcePickerGrid(
                    activeSource = studioState.importSource,
                    onPickGallery = launchPhotoPicker,
                    onAddCustomUrl = {
                        selectedLinkHint = "https://example.com/video.mp4 atau link sosmed…"
                        onImportSourceChanged(StudioImportSource.SOCIAL_LINK)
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
                    }
                )
            }

            item(key = "batch_card") {
                BatchQueueHomeCard(
                    queueCount = batchQueueCount + exportRenderQueueCount,
                    isBatchRunning = isBatchRunning || isRenderQueueRunning,
                    onPickMultiple = launchMultiPhotoPicker,
                    onOpenQueue = onOpenBatchQueue
                )
            }

            if (studioState.importSource == StudioImportSource.SOCIAL_LINK) {
                item(key = "social_input") {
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

            item(key = "ai_notice") {
                AiDemoNoticeBanner(compact = true)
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
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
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
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            if (studioState.isLoadingVideo) {
                item(key = "loading_video_workspace") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CosmicSurface,
                        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loading_video_workspace_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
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

            item(key = "selected_video_workspace") {
                AnimatedVisibility(visible = studioState.selectedVideo != null) {
                    val video = studioState.selectedVideo
                    if (video != null) {
                        SelectedVideoWorkspaceCard(
                            video = video,
                            thumbnails = studioState.filmstripThumbnails,
                            trimStartMs = studioState.trimStartMs,
                            trimEndMs = studioState.trimEndMs,
                            selectedFilter = studioState.selectedFilter,
                            brightness = studioState.brightness,
                            suggestedHighlights = studioState.suggestedHighlights,
                            isSuggestingTimestamps = studioState.isSuggestingTimestamps,
                            localSceneHighlights = studioState.localSceneHighlights,
                            isFindingLocalHighlights = studioState.isFindingLocalHighlights,
                            localHighlightStatus = studioState.localHighlightStatus,
                            selectedLocalHighlightIndex = studioState.selectedLocalHighlightIndex,
                            isExporting = isExporting,
                            selectedPlatform = studioState.selectedPlatform,
                            focusTopic = studioState.focusTopic,
                            includeWatermark = studioState.includeWatermark,
                            isAnalyzing = studioState.isAnalyzing,
                            undoState = undoState,
                            onUndo = onUndo,
                            onRedo = onRedo,
                            onAttachLocalVideo = launchPhotoPicker,
                            onMediaResolved = { dur, w, h ->
                                onMediaResolved(video.uriString, dur, w, h)
                            },
                            onTrimChanged = onStudioTrimChanged,
                            onFilterSelected = onFilterSelected,
                            onBrightnessChanged = onBrightnessChanged,
                            onResetFilters = onResetFilters,
                            onSuggestTimestamps = onSuggestTimestamps,
                            onFindLocalHighlights = onFindLocalHighlights,
                            onClearLocalHighlights = onClearLocalHighlights,
                            onSelectLocalHighlight = onSelectLocalHighlight,
                            onExportManualClip = onExportManualClip,
                            onEnqueueManualClip = onEnqueueManualClip,
                            onPlatformSelected = onPlatformSelected,
                            onFocusTopicChanged = onFocusTopicChanged,
                            onWatermarkChanged = onWatermarkChanged,
                            onAnalyzeClick = onAnalyzeClick
                        )
                    }
                }
            }

            // Popular Today carousel
            item {
                PopularTodayCarousel(
                    items = popularCatalogItems,
                    onSelectPopularVideo = onSelectPopularVideo,
                    onSeeAll = onSeeAllPopular
                )
            }

            item {
                Text(
                    text = stringResource(R.string.studio_recent_projects),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (recentProjects.isEmpty()) {
                item {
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
    }
}

@Composable
private fun HomeTopHeader(
    undoState: UndoHistoryUiState,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenWebStudio: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            AldiLogoClapperboard(modifier = Modifier.size(38.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${stringResource(R.string.splash_brand_prefix)} ",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.splash_brand_accent),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        brush = BrandNeonGradient
                    )
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (undoState.canUndo || undoState.canRedo) {
                GlobalUndoRedoControls(
                    undoState = undoState,
                    onUndo = onUndo,
                    onRedo = onRedo,
                    showActionLabel = false
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = NeonPurple.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenWebStudio)
                    .minimumInteractiveComponentSize()
                    .testTag("open_web_studio_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = stringResource(R.string.home_open_web_studio),
                        tint = FuturisticCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.home_open_web_studio),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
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
private fun StudioHeroCard(
    hasSelectedVideo: Boolean,
    isLoadingVideo: Boolean,
    onPickVideo: () -> Unit,
    onPickDocument: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, BrandNeonGradient),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1A1147),
                            Color(0xFF0C1738),
                            Color(0xFF1F0F42)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = FuturisticCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = stringResource(R.string.studio_hero_badge),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = FuturisticCyan,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF10B981).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "AI ULTRA",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF6EE7B7),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.studio_hero_title),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )

                    Text(
                        text = stringResource(R.string.studio_hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("9:16 • 4:5", "HD 1080p", "Auto Subtitle").forEach { cap ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = cap,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onPickVideo,
                            enabled = !isLoadingVideo,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonPurple,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pick_video_button")
                        ) {
                            if (isLoadingVideo) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.VideoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (hasSelectedVideo) R.string.studio_change_video else R.string.studio_pick_video
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = onPickDocument,
                            enabled = !isLoadingVideo,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pick_video_document_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FolderOpen,
                                contentDescription = "Pilih File dari Folder atau Downloads",
                                tint = FuturisticCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                AiRobotMascot(modifier = Modifier.size(112.dp))
            }
        }
    }
}

@Composable
private fun SourcePickerGrid(
    activeSource: StudioImportSource,
    onPickGallery: () -> Unit,
    onAddCustomUrl: () -> Unit,
    onPickYouTube: () -> Unit,
    onPickTikTok: () -> Unit,
    onPickInstagram: () -> Unit,
    onPickFacebook: () -> Unit,
    onPickX: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_pick_source_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (activeSource == StudioImportSource.SOCIAL_LINK) {
                    FuturisticCyan.copy(alpha = 0.22f)
                } else {
                    NeonPurple.copy(alpha = 0.2f)
                },
                border = BorderStroke(
                    1.dp,
                    if (activeSource == StudioImportSource.SOCIAL_LINK) FuturisticCyan else NeonPurple
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAddCustomUrl)
                    .minimumInteractiveComponentSize()
                    .testTag("home_add_url_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddLink,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.home_add_url_cta),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SourceActionTile(
                label = stringResource(R.string.home_source_gallery),
                icon = Icons.Filled.FolderOpen,
                gradientColors = listOf(Color(0xFF1D4ED8), Color(0xFF0284C7)),
                borderColor = if (activeSource == StudioImportSource.GALLERY) FuturisticCyan else CosmicOutline,
                onClick = onPickGallery,
                testTag = "source_tab_gallery",
                modifier = Modifier.weight(1f)
            )
            SourceActionTile(
                label = stringResource(R.string.home_source_youtube),
                icon = Icons.Filled.PlayCircleFilled,
                gradientColors = listOf(Color(0xFFDC2626), Color(0xFF991B1B)),
                borderColor = if (activeSource == StudioImportSource.SOCIAL_LINK) Color(0xFFF87171) else CosmicOutline,
                onClick = onPickYouTube,
                testTag = "source_card_youtube",
                modifier = Modifier.weight(1f)
            )
            SourceActionTile(
                label = stringResource(R.string.home_source_tiktok),
                icon = Icons.Filled.MusicNote,
                gradientColors = listOf(Color(0xFF111827), Color(0xFF1E293B)),
                borderColor = FuturisticCyan.copy(alpha = 0.65f),
                onClick = onPickTikTok,
                testTag = "source_tab_link",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SourceActionTile(
                label = stringResource(R.string.home_source_instagram),
                icon = Icons.Filled.CameraAlt,
                gradientColors = listOf(NeonPurple, NeonMagenta),
                borderColor = NeonMagenta.copy(alpha = 0.7f),
                onClick = onPickInstagram,
                testTag = "source_card_instagram",
                modifier = Modifier.weight(1f)
            )
            SourceActionTile(
                label = stringResource(R.string.home_source_facebook),
                icon = Icons.Filled.Public,
                gradientColors = listOf(Color(0xFF1E40AF), Color(0xFF2563EB)),
                borderColor = Color(0xFF60A5FA).copy(alpha = 0.7f),
                onClick = onPickFacebook,
                testTag = "source_card_facebook",
                modifier = Modifier.weight(1f)
            )
            SourceActionTile(
                label = stringResource(R.string.home_source_x),
                icon = Icons.Filled.Link,
                gradientColors = listOf(Color(0xFF0F172A), Color(0xFF334155)),
                borderColor = FuturisticCyan.copy(alpha = 0.6f),
                onClick = onPickX,
                testTag = "source_card_x",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SourceActionTile(
    label: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    borderColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, borderColor),
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradientColors))
                .padding(horizontal = 6.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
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

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = null,
                        tint = FuturisticCyan
                    )
                    Text(
                        text = stringResource(R.string.studio_link_card_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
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

            Text(
                text = stringResource(R.string.studio_link_card_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isMatched) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isMatched) Color.White else FuturisticCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Hapus link"
                                )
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
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("fetch_social_link_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(stringResource(R.string.studio_link_fetching), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.studio_link_fetch_button),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = onEnqueueUrl,
                    enabled = linkInput.isNotBlank() && !isLoading,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp)
                        .testTag("enqueue_single_url_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.QueuePlayNext,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(18.dp)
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

            val canDirectExport = linkInput.isNotBlank() && !isLoading && !isExporting
            Button(
                onClick = onDirectExportClick,
                enabled = canDirectExport,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0E7490),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("direct_export_link_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.MovieCreation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.studio_link_direct_export_cta),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SelectedVideoWorkspaceCard(
    video: VideoMetadata,
    thumbnails: List<android.graphics.Bitmap>,
    trimStartMs: Long,
    trimEndMs: Long,
    selectedFilter: VideoFilterPreset,
    brightness: Float,
    suggestedHighlights: List<ClipSegment>,
    isSuggestingTimestamps: Boolean,
    localSceneHighlights: List<com.example.media.LocalSceneHighlight>,
    isFindingLocalHighlights: Boolean,
    localHighlightStatus: String,
    selectedLocalHighlightIndex: Int?,
    isExporting: Boolean,
    selectedPlatform: TargetPlatform,
    focusTopic: String,
    includeWatermark: Boolean,
    isAnalyzing: Boolean,
    undoState: UndoHistoryUiState,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onAttachLocalVideo: () -> Unit,
    onMediaResolved: (Long, Int, Int) -> Unit,
    onTrimChanged: (Long, Long) -> Unit,
    onFilterSelected: (VideoFilterPreset) -> Unit,
    onBrightnessChanged: (Float) -> Unit,
    onResetFilters: () -> Unit,
    onSuggestTimestamps: () -> Unit,
    onFindLocalHighlights: () -> Unit,
    onClearLocalHighlights: () -> Unit,
    onSelectLocalHighlight: (Int) -> Unit,
    onExportManualClip: () -> Unit,
    onEnqueueManualClip: () -> Unit,
    onPlatformSelected: (TargetPlatform) -> Unit,
    onFocusTopicChanged: (String) -> Unit,
    onWatermarkChanged: (Boolean) -> Unit,
    onAnalyzeClick: () -> Unit
) {
    var playheadPositionMs by remember(video.uriString) { mutableLongStateOf(0L) }
    var seekRequest by remember(video.uriString) { mutableStateOf<Pair<Long, Long>?>(null) }
    var playRangeRequest by remember(video.uriString) { mutableStateOf<Triple<Long, Long, Long>?>(null) }
    var triggerNonce by remember { mutableLongStateOf(0L) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val authorPrefix = if (!video.authorName.isNullOrBlank()) "${video.authorName} • " else ""
                    Text(
                        text = "$authorPrefix${video.width}x${video.height} • Durasi ${formatDurationShort(video.durationMs)}",
                        style = MonoTimecodeStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (video.hasPlayableStream) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "HD LANCAR",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF6EE7B7),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NeonPurple.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = video.sourcePlatform?.displayName?.uppercase() ?: "SIAP",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (video.hasPlayableStream) {
                MainVideoPlayer(
                    videoUri = Uri.parse(video.uriString),
                    videoWidth = video.width,
                    videoHeight = video.height,
                    videoFilter = selectedFilter,
                    brightness = brightness,
                    autoPlay = true,
                    seekRequest = seekRequest,
                    playRangeRequest = playRangeRequest,
                    onPositionChanged = { pos -> playheadPositionMs = pos },
                    onMediaResolved = onMediaResolved,
                    onPickAnotherVideo = onAttachLocalVideo
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_local_autoclip_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "✦ AI Auto Clip — mode lokal beta",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Mencari perubahan adegan visual langsung di HP. Ini analisis dasar, bukan penilaian viral berbasis AI semantik.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onFindLocalHighlights,
                                enabled = !isFindingLocalHighlights,
                                border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("studio_local_autoclip_find_button")
                            ) {
                                if (isFindingLocalHighlights) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = FuturisticCyan
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Menganalisis…",
                                        color = FuturisticCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Text(
                                        text = "Cari momen otomatis",
                                        color = FuturisticCyan,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onClearLocalHighlights,
                                enabled = !isFindingLocalHighlights,
                                border = BorderStroke(1.dp, CosmicOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("studio_local_autoclip_clear_button")
                            ) {
                                Text(
                                    text = "Hapus hasil",
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = localHighlightStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = FuturisticCyan,
                            modifier = Modifier.testTag("studio_local_autoclip_status")
                        )
                        if (localSceneHighlights.isNotEmpty()) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                localSceneHighlights.forEachIndexed { index, item ->
                                    val isSelected = selectedLocalHighlightIndex == index
                                    val startSec = String.format(Locale.US, "%.1f", item.startMs / 1000.0)
                                    val endSec = String.format(Locale.US, "%.1f", item.endMs / 1000.0)
                                    OutlinedButton(
                                        onClick = {
                                            onSelectLocalHighlight(index)
                                            triggerNonce += 1L
                                            seekRequest = item.startMs to triggerNonce
                                        },
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) NeonPurple else CosmicOutline
                                        ),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (isSelected) NeonPurple.copy(alpha = 0.22f) else CosmicSurface
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("studio_local_autoclip_candidate_$index")
                                    ) {
                                        Text(
                                            text = "Klip ${index + 1} • $startSec–$endSec detik",
                                            style = MonoTimecodeStyle,
                                            color = if (isSelected) Color.White else FuturisticCyan,
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Start
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ClipTimestampRangeSelector(
                    thumbnails = thumbnails,
                    totalDurationMs = video.durationMs,
                    startMs = trimStartMs,
                    endMs = trimEndMs,
                    playheadPositionMs = playheadPositionMs,
                    isExporting = isExporting,
                    onRangeChanged = onTrimChanged,
                    onSeekPreview = { targetMs ->
                        triggerNonce += 1L
                        seekRequest = targetMs to triggerNonce
                    },
                    onPreviewClipRange = {
                        triggerNonce += 1L
                        playRangeRequest = Triple(trimStartMs, trimEndMs, triggerNonce)
                    },
                    onExportClipRange = onExportManualClip
                )

                VideoFilterControlsCard(
                    selectedFilter = selectedFilter,
                    brightness = brightness,
                    onFilterSelected = onFilterSelected,
                    onBrightnessChanged = onBrightnessChanged,
                    onResetFilters = onResetFilters
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlobalUndoRedoControls(
                        undoState = undoState,
                        onUndo = onUndo,
                        onRedo = onRedo,
                        showActionLabel = true
                    )

                    OutlinedButton(
                        onClick = onEnqueueManualClip,
                        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("studio_enqueue_manual_clip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QueuePlayNext,
                            contentDescription = null,
                            tint = FuturisticCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Antrekan Klip",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = FuturisticCyan
                        )
                    }
                }

                OutlinedButton(
                    onClick = onSuggestTimestamps,
                    enabled = !isSuggestingTimestamps,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("suggest_timestamps_button")
                ) {
                    if (isSuggestingTimestamps) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(stringResource(R.string.studio_suggesting_timestamps))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = FuturisticCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(stringResource(R.string.studio_suggest_timestamps))
                    }
                }

                if (suggestedHighlights.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.studio_suggested_ranges_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            suggestedHighlights.forEachIndexed { index, clip ->
                                val isApplied = trimStartMs == clip.startMs && trimEndMs == clip.endMs
                                FilterChip(
                                    selected = isApplied,
                                    onClick = {
                                        onTrimChanged(clip.startMs, clip.endMs)
                                        triggerNonce += 1L
                                        seekRequest = clip.startMs to triggerNonce
                                    },
                                    label = {
                                        Text(
                                            text = "#${index + 1} (${clip.viralScore}) • ${formatTimecode(clip.startMs)}–${formatTimecode(clip.endMs)}",
                                            style = MonoTimecodeStyle
                                        )
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("suggested_range_chip_$index")
                                )
                            }
                        }
                    }
                }
            } else {
                SocialLinkPreviewCard(
                    title = video.title,
                    platformName = video.sourcePlatform?.displayName ?: "Sosial Media",
                    authorName = video.authorName,
                    thumbnailUrl = video.thumbnailUrl,
                    statusNote = video.streamStatusNote,
                    onAttachLocalVideo = onAttachLocalVideo,
                    originalUrl = video.originalShareUrl ?: video.uriString,
                    resolvedUrl = video.uriString
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.studio_target_platform),
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetPlatform.entries.forEach { platform ->
                        val selected = platform == selectedPlatform
                        FilterChip(
                            selected = selected,
                            onClick = { onPlatformSelected(platform) },
                            label = { Text(platform.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.watermark_section_title),
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !includeWatermark,
                        onClick = { onWatermarkChanged(false) },
                        label = { Text(stringResource(R.string.watermark_none_label)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FuturisticCyan.copy(alpha = 0.22f),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("studio_watermark_none_chip")
                    )
                    FilterChip(
                        selected = includeWatermark,
                        onClick = { onWatermarkChanged(true) },
                        label = { Text(stringResource(R.string.watermark_brand_label)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("studio_watermark_brand_chip")
                    )
                }
            }

            OutlinedTextField(
                value = focusTopic,
                onValueChange = onFocusTopicChanged,
                label = { Text(stringResource(R.string.studio_focus_topic_label)) },
                placeholder = { Text(stringResource(R.string.studio_focus_topic_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focus_topic_input")
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !isAnalyzing, onClick = onAnalyzeClick)
                    .testTag("analyze_clips_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ActionButtonGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.studio_analyzing_progress),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.studio_analyze_button),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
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
                Icon(
                    imageVector = Icons.Filled.CloudDownload,
                    contentDescription = null,
                    tint = FuturisticCyan
                )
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
                        Icon(
                            imageVector = Icons.Filled.CloudSync,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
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

