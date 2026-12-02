package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import com.example.R
import com.example.domain.model.AspectRatioPreset
import com.example.domain.model.CaptionTone
import com.example.domain.model.ClipProject
import com.example.domain.model.ClipSegment
import com.example.domain.model.ExportContainerFormat
import com.example.domain.model.ExportProgressState
import com.example.domain.model.HookOverlayStyle
import com.example.domain.model.MusicTrackRecommendation
import com.example.domain.model.SubtitlePosition
import com.example.domain.model.UndoHistoryUiState
import com.example.domain.model.VideoFilterPreset
import com.example.domain.model.VideoTransitionStyle
import com.example.media.MediaPlaybackCache
import com.example.ui.components.AiColorGradingCard
import com.example.ui.components.AiDemoNoticeBanner
import com.example.ui.components.AudioSpectrumVisualizerCard
import com.example.ui.components.ExportProgressBanner
import com.example.ui.components.FilmstripTimelineBar
import com.example.ui.components.GlobalUndoRedoControls
import com.example.ui.components.ProTimelineDock
import com.example.ui.components.SocialLinkPreviewCard
import com.example.ui.components.VideoClipPlayerPreview
import com.example.ui.components.ViralScoreBadge
import com.example.ui.components.formatDurationShort
import com.example.ui.components.formatTimecode
import com.example.ui.components.parseSubtitleHexColor
import com.example.ui.state.EditorUiState
import com.example.ui.theme.ActionButtonGradient
import com.example.ui.theme.CosmicBackground
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.FuturisticBlue
import com.example.ui.theme.FuturisticCyan
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple

private enum class EditorTool(
    val railLabel: String,
    val tagKey: String,
    val icon: ImageVector
) {
    TRIM("Media", "trim", Icons.Filled.ContentCut),
    SUBTITLE("Text", "subtitle", Icons.Filled.Title),
    TRANSITION("Effect", "transition", Icons.Filled.Compare),
    RATIO("Overlay", "ratio", Icons.Filled.Layers),
    AUDIO("Audio", "audio", Icons.Filled.MusicNote),
    FILTER("Adjust", "filter", Icons.Filled.Tune),
    HOOK("AI Tools", "hook", Icons.Filled.AutoAwesome)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClipEditorScreen(
    editorState: EditorUiState,
    exportProgress: ExportProgressState,
    initialTool: String? = null,
    undoState: UndoHistoryUiState = UndoHistoryUiState(),
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    onBack: () -> Unit,
    onUpdateTrim: (Long, Long) -> Unit,
    onUpdateAspectRatio: (AspectRatioPreset) -> Unit,
    onUpdateContainerFormat: (ExportContainerFormat) -> Unit = {},
    onUpdateFilter: (VideoFilterPreset) -> Unit,
    onUpdateBrightness: (Float) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSubtitles: (Boolean) -> Unit,
    onToggleIncludeAudio: (Boolean) -> Unit,
    onToggleWatermark: (Boolean) -> Unit = {},
    onToggleIntroHook: (Boolean) -> Unit,
    onUpdateHookDuration: (Long) -> Unit,
    onUpdateHookStyle: (HookOverlayStyle) -> Unit,
    onGenerateVisualHook: () -> Unit,
    onAnalyzeAudioMusic: () -> Unit,
    onSelectMusicTrack: (MusicTrackRecommendation?) -> Unit,
    onSelectCustomMusicUrl: (String) -> Unit,
    onToggleMusicPreview: (MusicTrackRecommendation) -> Unit,
    onStopMusicPreview: () -> Unit,
    onUpdateMusicVolume: (Float) -> Unit,
    onUpdateTransitionStyle: (VideoTransitionStyle) -> Unit,
    onUpdateTransitionDuration: (Long) -> Unit,
    onMergeAllClipsWithTransitions: () -> Unit,
    onUpdateHook: (String) -> Unit,
    onUpdateCaption: (String) -> Unit,
    onRegenerateCaption: (CaptionTone) -> Unit,
    onGenerateSubtitles: () -> Unit,
    onUpdateSubtitleCue: (Int, String) -> Unit,
    onAddSubtitleCue: () -> Unit = {},
    onRemoveSubtitleCue: (Int) -> Unit = {},
    onShiftSubtitleCueTiming: (Int, Long, Long) -> Unit = { _, _, _ -> },
    onClearAllSubtitleCues: () -> Unit = {},
    onUpdateSubtitleTextColor: (String) -> Unit = {},
    onUpdateSubtitleBgColor: (String) -> Unit = {},
    onUpdateSubtitleBgAlpha: (Float) -> Unit = {},
    onUpdateSubtitlePosition: (SubtitlePosition) -> Unit = {},
    onExportSubtitleSrt: () -> Unit = {},
    onExportSubtitleSrtToUri: (Uri) -> Unit = {},
    onGetShareableSrtUri: () -> Uri? = { null },
    onSwitchClip: (Long) -> Unit = {},
    onAddClip: () -> Unit = {},
    onDuplicateClip: () -> Unit = {},
    onDeleteClip: (Long) -> Unit = {},
    onSaveChanges: () -> Unit,
    onSaveDirectToGallery: (ClipSegment, String) -> Unit = { _, _ -> },
    onOpenExportSettings: () -> Unit,
    onEnqueueForBackgroundExport: () -> Unit = {},
    onAttachLocalVideo: (Long, Uri) -> Unit,
    onSwitchToWebMode: (Long) -> Unit = {},
    onCancelExport: () -> Unit,
    onDismissExportBanner: () -> Unit,
    onOpenExports: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onStopMusicPreview()
        onBack()
    }

    var activeTool by remember(initialTool) {
        mutableStateOf(
            EditorTool.entries.firstOrNull { it.tagKey.equals(initialTool, ignoreCase = true) }
                ?: EditorTool.TRIM
        )
    }

    val context = LocalContext.current
    val previewAudioPlayer = remember {
        MediaPlaybackCache.buildFastExoPlayer(context).apply {
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }

    LaunchedEffect(editorState.previewTrackUri) {
        val uri = editorState.previewTrackUri
        if (uri != null) {
            previewAudioPlayer.setMediaItem(MediaItem.fromUri(uri))
            previewAudioPlayer.prepare()
            previewAudioPlayer.playWhenReady = true
        } else {
            previewAudioPlayer.stop()
            previewAudioPlayer.clearMediaItems()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopMusicPreview()
            previewAudioPlayer.release()
        }
    }

    val project = editorState.project
    val segment = editorState.segment
    val projectSegments = remember(editorState.projectSegments, segment) {
        if (editorState.projectSegments.isNotEmpty()) {
            editorState.projectSegments
        } else {
            listOfNotNull(segment)
        }
    }

    val localDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null && project != null) {
                onAttachLocalVideo(project.id, uri)
            }
        }
    )

    val localVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null && project != null) {
                onAttachLocalVideo(project.id, uri)
            }
        }
    )

    val createSrtDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/x-subrip"),
        onResult = { uri ->
            if (uri != null) {
                onExportSubtitleSrtToUri(uri)
            }
        }
    )

    val launchAttachLocalVideo: () -> Unit = {
        runCatching {
            localVideoLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
            )
        }.onFailure {
            runCatching { localDocumentLauncher.launch(arrayOf("video/*")) }
        }.let {}
    }

    val launchShareSrt: () -> Unit = {
        val srtUri = onGetShareableSrtUri()
        if (srtUri != null) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/x-subrip"
                putExtra(Intent.EXTRA_STREAM, srtUri)
                putExtra(Intent.EXTRA_SUBJECT, "${segment?.title ?: "subtitle"}.srt")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Bagikan Subtitle .SRT").apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching { context.startActivity(chooser) }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicBackground)
            .testTag("clip_editor_screen"),
        containerColor = CosmicBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.editor_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("editor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.editor_back),
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    GlobalUndoRedoControls(
                        undoState = undoState,
                        onUndo = onUndo,
                        onRedo = onRedo,
                        showActionLabel = false
                    )
                    IconButton(
                        onClick = onSaveChanges,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("save_clip_changes_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = stringResource(R.string.editor_save_changes),
                            tint = FuturisticCyan
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = CosmicBackground
                )
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (editorState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonPurple)
                }
            } else if (segment == null || project == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = editorState.errorMessage ?: "Klip tidak ditemukan.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                val isWideWorkspace = maxWidth >= 700.dp

                Row(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Left Pro Studio Vertical Tool Rail (matching dark-neon cosmic studio layout)
                    ProEditorLeftRail(
                        activeTool = activeTool,
                        onToolSelected = { activeTool = it },
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(68.dp)
                            .background(Color(0xFF070A17))
                            .border(width = 0.8.dp, color = CosmicOutline.copy(alpha = 0.65f))
                    )

                    if (isWideWorkspace) {
                        // Tablet / Landscape split: Center stage (Preview + Quick Bar + Timeline Dock) + Right Inspector
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1.15f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    EditorStagePreviewBlock(
                                        project = project,
                                        segment = segment,
                                        onAttachLocalVideo = launchAttachLocalVideo,
                                        onOpenDocuments = { runCatching { localDocumentLauncher.launch(arrayOf("video/*")) } },
                                        onSwitchToWebMode = { onSwitchToWebMode(project.id) }
                                    )
                                }
                                item {
                                    QuickRatioAndFormatStrip(
                                        segment = segment,
                                        onUpdateAspectRatio = onUpdateAspectRatio,
                                        onUpdateContainerFormat = onUpdateContainerFormat
                                    )
                                }
                                item {
                                    ExportProgressBanner(
                                        state = exportProgress,
                                        onCancel = onCancelExport,
                                        onOpenExports = onOpenExports,
                                        onDismiss = onDismissExportBanner
                                    )
                                }
                                item {
                                    ProTimelineDock(
                                        segments = projectSegments,
                                        activeSegment = segment,
                                        totalDurationMs = project.durationMs.coerceAtLeast(2_000L),
                                        thumbnails = editorState.thumbnails,
                                        isLoadingThumbnails = editorState.isLoadingThumbnails,
                                        onSelectClip = onSwitchClip,
                                        onAddClip = onAddClip,
                                        onDuplicateClip = onDuplicateClip,
                                        onDeleteClip = onDeleteClip,
                                        onOpenMusicTool = { activeTool = EditorTool.AUDIO },
                                        onOpenHookTool = { activeTool = EditorTool.HOOK }
                                    )
                                }
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    ContextualToolPanel(
                                        activeTool = activeTool,
                                        project = project,
                                        segment = segment,
                                        editorState = editorState,
                                        canMerge = project.hasPlayableStream && exportProgress !is ExportProgressState.Exporting,
                                        onUpdateTrim = onUpdateTrim,
                                        onUpdateAspectRatio = onUpdateAspectRatio,
                                        onUpdateContainerFormat = onUpdateContainerFormat,
                                        onUpdateFilter = onUpdateFilter,
                                        onUpdateBrightness = onUpdateBrightness,
                                        onResetFilters = onResetFilters,
                                        onToggleSubtitles = onToggleSubtitles,
                                        onToggleIncludeAudio = onToggleIncludeAudio,
                                        onToggleWatermark = onToggleWatermark,
                                        onToggleIntroHook = onToggleIntroHook,
                                        onUpdateHookDuration = onUpdateHookDuration,
                                        onUpdateHookStyle = onUpdateHookStyle,
                                        onGenerateVisualHook = onGenerateVisualHook,
                                        onAnalyzeAudioMusic = onAnalyzeAudioMusic,
                                        onSelectMusicTrack = onSelectMusicTrack,
                                        onSelectCustomMusicUrl = onSelectCustomMusicUrl,
                                        onToggleMusicPreview = onToggleMusicPreview,
                                        onUpdateMusicVolume = onUpdateMusicVolume,
                                        onUpdateTransitionStyle = onUpdateTransitionStyle,
                                        onUpdateTransitionDuration = onUpdateTransitionDuration,
                                        onMergeAllClipsWithTransitions = onMergeAllClipsWithTransitions,
                                        onUpdateHook = onUpdateHook,
                                        onUpdateCaption = onUpdateCaption,
                                        onRegenerateCaption = onRegenerateCaption,
                                        onGenerateSubtitles = onGenerateSubtitles,
                                        onUpdateSubtitleCue = onUpdateSubtitleCue,
                                        onAddSubtitleCue = onAddSubtitleCue,
                                        onRemoveSubtitleCue = onRemoveSubtitleCue,
                                        onShiftSubtitleCueTiming = onShiftSubtitleCueTiming,
                                        onClearAllSubtitleCues = onClearAllSubtitleCues,
                                        onUpdateSubtitleTextColor = onUpdateSubtitleTextColor,
                                        onUpdateSubtitleBgColor = onUpdateSubtitleBgColor,
                                        onUpdateSubtitleBgAlpha = onUpdateSubtitleBgAlpha,
                                        onUpdateSubtitlePosition = onUpdateSubtitlePosition,
                                        onExportSubtitleSrt = onExportSubtitleSrt,
                                        onSaveAsSrt = {
                                            val safeName = segment.title.ifBlank { "aldi_clip" }
                                                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                            runCatching { createSrtDocumentLauncher.launch("$safeName.srt") }
                                        },
                                        onShareSrt = launchShareSrt
                                    )
                                }
                                item {
                                    EditorBottomExportActions(
                                        project = project,
                                        segment = segment,
                                        exportProgress = exportProgress,
                                        onSaveChanges = onSaveChanges,
                                        onSaveDirectToGallery = onSaveDirectToGallery,
                                        onAttachLocalVideo = launchAttachLocalVideo,
                                        onOpenExportSettings = onOpenExportSettings,
                                        onEnqueueForBackgroundExport = onEnqueueForBackgroundExport
                                    )
                                }
                            }
                        }
                    } else {
                        // Mobile vertical ergonomic studio: Left Rail + Scrollable Workspace
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                EditorStagePreviewBlock(
                                    project = project,
                                    segment = segment,
                                    onAttachLocalVideo = launchAttachLocalVideo,
                                    onOpenDocuments = { runCatching { localDocumentLauncher.launch(arrayOf("video/*")) } },
                                    onSwitchToWebMode = { onSwitchToWebMode(project.id) }
                                )
                            }

                            item {
                                QuickRatioAndFormatStrip(
                                    segment = segment,
                                    onUpdateAspectRatio = onUpdateAspectRatio,
                                    onUpdateContainerFormat = onUpdateContainerFormat
                                )
                            }

                            item {
                                ExportProgressBanner(
                                    state = exportProgress,
                                    onCancel = onCancelExport,
                                    onOpenExports = onOpenExports,
                                    onDismiss = onDismissExportBanner
                                )
                            }

                            item {
                                ContextualToolPanel(
                                    activeTool = activeTool,
                                    project = project,
                                    segment = segment,
                                    editorState = editorState,
                                    canMerge = project.hasPlayableStream && exportProgress !is ExportProgressState.Exporting,
                                    onUpdateTrim = onUpdateTrim,
                                    onUpdateAspectRatio = onUpdateAspectRatio,
                                    onUpdateContainerFormat = onUpdateContainerFormat,
                                    onUpdateFilter = onUpdateFilter,
                                    onUpdateBrightness = onUpdateBrightness,
                                    onResetFilters = onResetFilters,
                                    onToggleSubtitles = onToggleSubtitles,
                                    onToggleIncludeAudio = onToggleIncludeAudio,
                                    onToggleWatermark = onToggleWatermark,
                                    onToggleIntroHook = onToggleIntroHook,
                                    onUpdateHookDuration = onUpdateHookDuration,
                                    onUpdateHookStyle = onUpdateHookStyle,
                                    onGenerateVisualHook = onGenerateVisualHook,
                                    onAnalyzeAudioMusic = onAnalyzeAudioMusic,
                                    onSelectMusicTrack = onSelectMusicTrack,
                                    onSelectCustomMusicUrl = onSelectCustomMusicUrl,
                                    onToggleMusicPreview = onToggleMusicPreview,
                                    onUpdateMusicVolume = onUpdateMusicVolume,
                                    onUpdateTransitionStyle = onUpdateTransitionStyle,
                                    onUpdateTransitionDuration = onUpdateTransitionDuration,
                                    onMergeAllClipsWithTransitions = onMergeAllClipsWithTransitions,
                                    onUpdateHook = onUpdateHook,
                                    onUpdateCaption = onUpdateCaption,
                                    onRegenerateCaption = onRegenerateCaption,
                                    onGenerateSubtitles = onGenerateSubtitles,
                                    onUpdateSubtitleCue = onUpdateSubtitleCue,
                                    onAddSubtitleCue = onAddSubtitleCue,
                                    onRemoveSubtitleCue = onRemoveSubtitleCue,
                                    onShiftSubtitleCueTiming = onShiftSubtitleCueTiming,
                                    onClearAllSubtitleCues = onClearAllSubtitleCues,
                                    onUpdateSubtitleTextColor = onUpdateSubtitleTextColor,
                                    onUpdateSubtitleBgColor = onUpdateSubtitleBgColor,
                                    onUpdateSubtitleBgAlpha = onUpdateSubtitleBgAlpha,
                                    onUpdateSubtitlePosition = onUpdateSubtitlePosition,
                                    onExportSubtitleSrt = onExportSubtitleSrt,
                                    onSaveAsSrt = {
                                        val safeName = segment.title.ifBlank { "aldi_clip" }
                                            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                        runCatching { createSrtDocumentLauncher.launch("$safeName.srt") }
                                    },
                                    onShareSrt = launchShareSrt
                                )
                            }

                            item {
                                ProTimelineDock(
                                    segments = projectSegments,
                                    activeSegment = segment,
                                    totalDurationMs = project.durationMs.coerceAtLeast(2_000L),
                                    thumbnails = editorState.thumbnails,
                                    isLoadingThumbnails = editorState.isLoadingThumbnails,
                                    onSelectClip = onSwitchClip,
                                    onAddClip = onAddClip,
                                    onDuplicateClip = onDuplicateClip,
                                    onDeleteClip = onDeleteClip,
                                    onOpenMusicTool = { activeTool = EditorTool.AUDIO },
                                    onOpenHookTool = { activeTool = EditorTool.HOOK }
                                )
                            }

                            item {
                                EditorBottomExportActions(
                                    project = project,
                                    segment = segment,
                                    exportProgress = exportProgress,
                                    onSaveChanges = onSaveChanges,
                                    onSaveDirectToGallery = onSaveDirectToGallery,
                                    onAttachLocalVideo = launchAttachLocalVideo,
                                    onOpenExportSettings = onOpenExportSettings,
                                    onEnqueueForBackgroundExport = onEnqueueForBackgroundExport
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProEditorLeftRail(
    activeTool: EditorTool,
    onToolSelected: (EditorTool) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EditorTool.entries.forEach { tool ->
            val selected = tool == activeTool
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) NeonPurple.copy(alpha = 0.28f) else Color.Transparent,
                border = if (selected) BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.8f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToolSelected(tool) }
                    .testTag("editor_tool_${tool.tagKey}")
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = tool.railLabel,
                        tint = if (selected) FuturisticCyan else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tool.railLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorStagePreviewBlock(
    project: ClipProject,
    segment: ClipSegment,
    onAttachLocalVideo: () -> Unit,
    onOpenDocuments: () -> Unit,
    onSwitchToWebMode: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = segment.title.ifBlank { project.title },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            ViralScoreBadge(score = segment.viralScore)
        }

        if (project.hasPlayableStream) {
            VideoClipPlayerPreview(
                videoUri = Uri.parse(project.sourceUri),
                aspectRatio = segment.aspectRatio,
                startMs = segment.startMs,
                endMs = segment.endMs,
                videoFilter = segment.videoFilter,
                brightness = segment.brightness,
                overlayHook = segment.hookLine,
                subtitleCues = segment.subtitleCues,
                showCaptionOverlay = segment.showSubtitles,
                showIntroHook = segment.showIntroHook,
                hookDurationMs = segment.hookDurationMs,
                hookOverlayStyle = segment.hookOverlayStyle,
                transitionStyle = segment.transitionStyle,
                transitionDurationMs = segment.transitionDurationMs,
                selectedMusicTitle = segment.selectedMusicTitle,
                includeWatermark = segment.includeWatermark,
                subtitleTextColorHex = segment.subtitleTextColorHex,
                subtitleBgColorHex = segment.subtitleBgColorHex,
                subtitleBgAlpha = segment.subtitleBgAlpha,
                subtitlePosition = segment.subtitlePosition,
                showProTransportBar = true,
                onPickLocalVideo = onAttachLocalVideo,
                onSwitchToWebMode = onSwitchToWebMode
            )
        } else {
            SocialLinkPreviewCard(
                title = project.title,
                platformName = project.sourcePlatformName ?: "Sosial Media",
                authorName = project.authorName,
                thumbnailUrl = project.thumbnailUrl,
                statusNote = "Untuk merender video di perangkat, buka tautan asli atau tautkan file video lokal / URL stream langsung (.mp4/.m3u8).",
                onAttachLocalVideo = onAttachLocalVideo,
                originalUrl = project.sourceUri,
                resolvedUrl = project.sourceUri
            )
            OutlinedButton(
                onClick = onOpenDocuments,
                border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("editor_attach_document_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.FolderOpen,
                    contentDescription = null,
                    tint = FuturisticCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pilih File / Folder (Downloads)", color = FuturisticCyan)
            }
        }
    }
}

@Composable
private fun QuickRatioAndFormatStrip(
    segment: ClipSegment,
    onUpdateAspectRatio: (AspectRatioPreset) -> Unit,
    onUpdateContainerFormat: (ExportContainerFormat) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AspectRatioPreset.entries.forEach { preset ->
            val selected = segment.aspectRatio == preset
            FilterChip(
                selected = selected,
                onClick = { onUpdateAspectRatio(preset) },
                label = {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = FuturisticBlue.copy(alpha = 0.35f),
                    selectedLabelColor = Color.White,
                    containerColor = CosmicSurface,
                    labelColor = Color.White.copy(alpha = 0.78f)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    selectedBorderColor = FuturisticCyan,
                    borderColor = CosmicOutline
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("quick_ratio_${preset.name.lowercase()}")
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        ExportContainerFormat.entries.forEach { fmt ->
            val selected = segment.containerFormat == fmt
            FilterChip(
                selected = selected,
                onClick = { onUpdateContainerFormat(fmt) },
                label = {
                    Text(
                        text = fmt.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonPurple.copy(alpha = 0.35f),
                    selectedLabelColor = Color.White,
                    containerColor = CosmicSurface,
                    labelColor = Color.White.copy(alpha = 0.78f)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    selectedBorderColor = FuturisticCyan,
                    borderColor = CosmicOutline
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("quick_container_${fmt.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun ContextualToolPanel(
    activeTool: EditorTool,
    project: ClipProject,
    segment: ClipSegment,
    editorState: EditorUiState,
    canMerge: Boolean,
    onUpdateTrim: (Long, Long) -> Unit,
    onUpdateAspectRatio: (AspectRatioPreset) -> Unit,
    onUpdateContainerFormat: (ExportContainerFormat) -> Unit,
    onUpdateFilter: (VideoFilterPreset) -> Unit,
    onUpdateBrightness: (Float) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSubtitles: (Boolean) -> Unit,
    onToggleIncludeAudio: (Boolean) -> Unit,
    onToggleWatermark: (Boolean) -> Unit,
    onToggleIntroHook: (Boolean) -> Unit,
    onUpdateHookDuration: (Long) -> Unit,
    onUpdateHookStyle: (HookOverlayStyle) -> Unit,
    onGenerateVisualHook: () -> Unit,
    onAnalyzeAudioMusic: () -> Unit,
    onSelectMusicTrack: (MusicTrackRecommendation?) -> Unit,
    onSelectCustomMusicUrl: (String) -> Unit,
    onToggleMusicPreview: (MusicTrackRecommendation) -> Unit,
    onUpdateMusicVolume: (Float) -> Unit,
    onUpdateTransitionStyle: (VideoTransitionStyle) -> Unit,
    onUpdateTransitionDuration: (Long) -> Unit,
    onMergeAllClipsWithTransitions: () -> Unit,
    onUpdateHook: (String) -> Unit,
    onUpdateCaption: (String) -> Unit,
    onRegenerateCaption: (CaptionTone) -> Unit,
    onGenerateSubtitles: () -> Unit,
    onUpdateSubtitleCue: (Int, String) -> Unit,
    onAddSubtitleCue: () -> Unit,
    onRemoveSubtitleCue: (Int) -> Unit,
    onShiftSubtitleCueTiming: (Int, Long, Long) -> Unit,
    onClearAllSubtitleCues: () -> Unit,
    onUpdateSubtitleTextColor: (String) -> Unit,
    onUpdateSubtitleBgColor: (String) -> Unit,
    onUpdateSubtitleBgAlpha: (Float) -> Unit,
    onUpdateSubtitlePosition: (SubtitlePosition) -> Unit,
    onExportSubtitleSrt: () -> Unit,
    onSaveAsSrt: () -> Unit,
    onShareSrt: () -> Unit
) {
    when (activeTool) {
        EditorTool.TRIM -> {
            EditorTrimCard(
                segment = segment,
                totalDurationMs = project.durationMs.coerceAtLeast(2_000L),
                thumbnails = editorState.thumbnails,
                isLoadingThumbnails = editorState.isLoadingThumbnails,
                onUpdateTrim = onUpdateTrim
            )
        }

        EditorTool.AUDIO -> {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AudioSpectrumVisualizerCard(
                    audioAnalysis = editorState.audioAnalysis,
                    selectedMusicTitle = segment.selectedMusicTitle,
                    audioMoodLabel = segment.audioMoodLabel,
                    audioBpm = segment.audioBpm,
                    includeAudio = segment.includeAudio,
                    onToggleIncludeAudio = onToggleIncludeAudio
                )
                EditorAiMusicCard(
                    segment = segment,
                    editorState = editorState,
                    onAnalyzeAudioMusic = onAnalyzeAudioMusic,
                    onSelectMusicTrack = onSelectMusicTrack,
                    onSelectCustomMusicUrl = onSelectCustomMusicUrl,
                    onToggleMusicPreview = onToggleMusicPreview,
                    onUpdateMusicVolume = onUpdateMusicVolume,
                    onToggleIncludeAudio = onToggleIncludeAudio
                )
            }
        }

        EditorTool.RATIO -> {
            EditorRatioAudioCard(
                segment = segment,
                onUpdateAspectRatio = onUpdateAspectRatio,
                onUpdateContainerFormat = onUpdateContainerFormat,
                onToggleIncludeAudio = onToggleIncludeAudio,
                onToggleSubtitles = onToggleSubtitles,
                onToggleWatermark = onToggleWatermark
            )
        }

        EditorTool.FILTER -> {
            AiColorGradingCard(
                selectedFilter = segment.videoFilter,
                brightness = segment.brightness,
                onFilterSelected = onUpdateFilter,
                onBrightnessChanged = onUpdateBrightness,
                onResetFilters = onResetFilters
            )
        }

        EditorTool.TRANSITION -> {
            EditorTransitionCard(
                segment = segment,
                canMerge = canMerge,
                onSelectStyle = onUpdateTransitionStyle,
                onSelectDuration = onUpdateTransitionDuration,
                onMergeAllClips = onMergeAllClipsWithTransitions
            )
        }

        EditorTool.SUBTITLE -> {
            SubtitleStudioCard(
                segment = segment,
                editorState = editorState,
                onToggleSubtitles = onToggleSubtitles,
                onGenerateSubtitles = onGenerateSubtitles,
                onAddSubtitleCue = onAddSubtitleCue,
                onUpdateSubtitleCue = onUpdateSubtitleCue,
                onRemoveSubtitleCue = onRemoveSubtitleCue,
                onShiftSubtitleCueTiming = onShiftSubtitleCueTiming,
                onClearAllSubtitleCues = onClearAllSubtitleCues,
                onUpdateSubtitleTextColor = onUpdateSubtitleTextColor,
                onUpdateSubtitleBgColor = onUpdateSubtitleBgColor,
                onUpdateSubtitleBgAlpha = onUpdateSubtitleBgAlpha,
                onUpdateSubtitlePosition = onUpdateSubtitlePosition,
                onExportSubtitleSrt = onExportSubtitleSrt,
                onSaveAsSrt = onSaveAsSrt,
                onShareSrt = onShareSrt
            )
        }

        EditorTool.HOOK -> {
            EditorHookAiCard(
                segment = segment,
                editorState = editorState,
                onToggleIntroHook = onToggleIntroHook,
                onUpdateHookDuration = onUpdateHookDuration,
                onUpdateHookStyle = onUpdateHookStyle,
                onGenerateVisualHook = onGenerateVisualHook,
                onUpdateHook = onUpdateHook,
                onUpdateCaption = onUpdateCaption,
                onRegenerateCaption = onRegenerateCaption
            )
        }
    }
}

@Composable
private fun EditorBottomExportActions(
    project: ClipProject,
    segment: ClipSegment,
    exportProgress: ExportProgressState,
    onSaveChanges: () -> Unit,
    onSaveDirectToGallery: (ClipSegment, String) -> Unit,
    onAttachLocalVideo: () -> Unit,
    onOpenExportSettings: () -> Unit,
    onEnqueueForBackgroundExport: () -> Unit
) {
    val activeExport = exportProgress as? ExportProgressState.Exporting
    val isExportingNow = activeExport != null
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(enabled = !isExportingNow) {
                    onSaveChanges()
                    if (project.hasPlayableStream) {
                        onSaveDirectToGallery(segment, project.sourceUri)
                    } else {
                        onAttachLocalVideo()
                    }
                }
                .testTag("editor_save_video_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isExportingNow) {
                            Brush.horizontalGradient(listOf(Color(0xFF4B3D70), Color(0xFF3E355E)))
                        } else {
                            ActionButtonGradient
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isExportingNow) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = if (activeExport != null) {
                            val pct = activeExport.progressPercent
                            "Menyimpan ${segment.containerFormat.shortLabel} ($pct%)…"
                        } else if (project.hasPlayableStream) {
                            "Simpan ${segment.containerFormat.shortLabel} ke Galeri HP"
                        } else {
                            stringResource(R.string.studio_pick_video)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                onSaveChanges()
                onOpenExportSettings()
            },
            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("editor_open_export_settings_button")
        ) {
            Icon(
                imageVector = Icons.Filled.AspectRatio,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.editor_export_clip),
                color = Color.White,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        OutlinedButton(
            onClick = {
                onSaveChanges()
                onEnqueueForBackgroundExport()
            },
            enabled = project.hasPlayableStream,
            border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("editor_enqueue_export_button")
        ) {
            Icon(
                imageVector = Icons.Filled.QueuePlayNext,
                contentDescription = null,
                tint = FuturisticCyan,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.export_queue_enqueue_cta),
                color = FuturisticCyan,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun EditorTrimCard(
    segment: ClipSegment,
    totalDurationMs: Long,
    thumbnails: List<android.graphics.Bitmap>,
    isLoadingThumbnails: Boolean,
    onUpdateTrim: (Long, Long) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline)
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
                Text(
                    text = stringResource(R.string.editor_trim_timeline),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NeonPurple.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Durasi ${formatDurationShort(segment.durationMs)}",
                        style = MonoTimecodeStyle,
                        color = FuturisticCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            FilmstripTimelineBar(
                thumbnails = thumbnails,
                totalDurationMs = totalDurationMs,
                startMs = segment.startMs,
                endMs = segment.endMs,
                isLoading = isLoadingThumbnails
            )

            RangeSlider(
                value = segment.startMs.toFloat()..segment.endMs.toFloat(),
                onValueChange = { range ->
                    onUpdateTrim(range.start.toLong(), range.endInclusive.toLong())
                },
                valueRange = 0f..totalDurationMs.toFloat(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trim_range_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "Mulai: ${formatTimecode(segment.startMs)}",
                        style = MonoTimecodeStyle,
                        color = FuturisticCyan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onUpdateTrim(segment.startMs - 500L, segment.endMs) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Text("-0.5s") }
                        OutlinedButton(
                            onClick = { onUpdateTrim(segment.startMs + 500L, segment.endMs) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Text("+0.5s") }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Akhir: ${formatTimecode(segment.endMs)}",
                        style = MonoTimecodeStyle,
                        color = FuturisticCyan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onUpdateTrim(segment.startMs, segment.endMs - 500L) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Text("-0.5s") }
                        OutlinedButton(
                            onClick = { onUpdateTrim(segment.startMs, segment.endMs + 500L) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Text("+0.5s") }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorRatioAudioCard(
    segment: ClipSegment,
    onUpdateAspectRatio: (AspectRatioPreset) -> Unit,
    onUpdateContainerFormat: (ExportContainerFormat) -> Unit,
    onToggleIncludeAudio: (Boolean) -> Unit,
    onToggleSubtitles: (Boolean) -> Unit,
    onToggleWatermark: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.editor_aspect_ratio),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AspectRatioPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = segment.aspectRatio == preset,
                        onClick = { onUpdateAspectRatio(preset) },
                        label = { Text(preset.label) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("editor_ratio_${preset.name.lowercase()}")
                    )
                }
            }

            Text(
                text = stringResource(R.string.export_settings_container_format),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExportContainerFormat.entries.forEach { format ->
                    val selected = segment.containerFormat == format
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateContainerFormat(format) },
                        label = {
                            Text(
                                text = format.label,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("editor_container_${format.name.lowercase()}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = FuturisticCyan
                    )
                    Text(
                        text = stringResource(R.string.editor_include_audio),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Switch(
                    checked = segment.includeAudio,
                    onCheckedChange = onToggleIncludeAudio,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NeonPurple
                    ),
                    modifier = Modifier.testTag("editor_include_audio_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Subtitles,
                        contentDescription = null,
                        tint = NeonPurple
                    )
                    Text(
                        text = stringResource(R.string.editor_show_captions),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Switch(
                    checked = segment.showSubtitles,
                    onCheckedChange = onToggleSubtitles,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NeonPurple
                    ),
                    modifier = Modifier.testTag("toggle_captions_switch")
                )
            }

            Text(
                text = stringResource(R.string.watermark_section_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !segment.includeWatermark,
                    onClick = { onToggleWatermark(false) },
                    label = { Text(stringResource(R.string.watermark_none_label)) },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("editor_watermark_none_chip")
                )
                FilterChip(
                    selected = segment.includeWatermark,
                    onClick = { onToggleWatermark(true) },
                    label = { Text(stringResource(R.string.watermark_brand_label)) },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("editor_watermark_brand_chip")
                )
            }
        }
    }
}

@Composable
private fun SubtitleStudioCard(
    segment: ClipSegment,
    editorState: EditorUiState,
    onToggleSubtitles: (Boolean) -> Unit,
    onGenerateSubtitles: () -> Unit,
    onAddSubtitleCue: () -> Unit,
    onUpdateSubtitleCue: (Int, String) -> Unit,
    onRemoveSubtitleCue: (Int) -> Unit,
    onShiftSubtitleCueTiming: (Int, Long, Long) -> Unit,
    onClearAllSubtitleCues: () -> Unit,
    onUpdateSubtitleTextColor: (String) -> Unit,
    onUpdateSubtitleBgColor: (String) -> Unit,
    onUpdateSubtitleBgAlpha: (Float) -> Unit,
    onUpdateSubtitlePosition: (SubtitlePosition) -> Unit,
    onExportSubtitleSrt: () -> Unit,
    onSaveAsSrt: () -> Unit,
    onShareSrt: () -> Unit
) {
    val textSwatches = listOf("#FFFFFF", "#00D4FF", "#FACC15", "#EC4899", "#34D399")
    val bgSwatches = listOf("#0B0E14", "#1E103C", "#082F49", "#FFFFFF")

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.45f)),
        modifier = Modifier.testTag("subtitle_studio_card")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Subtitles,
                        contentDescription = null,
                        tint = FuturisticCyan
                    )
                    Text(
                        text = stringResource(R.string.editor_subtitles_list_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Switch(
                    checked = segment.showSubtitles,
                    onCheckedChange = onToggleSubtitles,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NeonPurple
                    ),
                    modifier = Modifier.testTag("subtitle_studio_toggle_switch")
                )
            }

            // Generate AI + Manual Add + Clear All
            Button(
                onClick = onGenerateSubtitles,
                enabled = !editorState.isGeneratingSubtitles,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple.copy(alpha = 0.28f),
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, NeonPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("generate_subtitles_button")
            ) {
                if (editorState.isGeneratingSubtitles) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Subtitles,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (editorState.isGeneratingSubtitles) {
                        stringResource(R.string.editor_generating_subtitles)
                    } else {
                        stringResource(R.string.editor_generate_subtitles)
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAddSubtitleCue,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .minimumInteractiveComponentSize()
                        .testTag("add_manual_subtitle_cue_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Tambah Baris", color = FuturisticCyan, maxLines = 1)
                }

                OutlinedButton(
                    onClick = onClearAllSubtitleCues,
                    enabled = segment.subtitleCues.isNotEmpty(),
                    border = BorderStroke(1.dp, CosmicOutline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("clear_subtitles_button")
                ) {
                    Text(
                        text = stringResource(R.string.editor_subtitle_clear_all),
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }

            // Multi-line cue editor with start/end timing shift + delete
            if (segment.subtitleCues.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_subtitles_list")
                ) {
                    segment.subtitleCues.forEachIndexed { index, cue ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CosmicSurfaceElevated,
                            border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.8f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${index + 1} • ${formatTimecode(cue.startMs)} – ${formatTimecode(cue.endMs)}",
                                        style = MonoTimecodeStyle,
                                        color = FuturisticCyan
                                    )
                                    IconButton(
                                        onClick = { onRemoveSubtitleCue(index) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("remove_subtitle_cue_$index")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Hapus baris subtitle",
                                            tint = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = cue.text,
                                    onValueChange = { onUpdateSubtitleCue(index, it) },
                                    shape = RoundedCornerShape(10.dp),
                                    minLines = 1,
                                    maxLines = 3,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("subtitle_cue_input_$index")
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onShiftSubtitleCueTiming(index, -500L, 0L) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("shift_cue_start_minus_$index")
                                    ) { Text("Awal -0.5s", style = MaterialTheme.typography.labelSmall) }
                                    OutlinedButton(
                                        onClick = { onShiftSubtitleCueTiming(index, 500L, 0L) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("shift_cue_start_plus_$index")
                                    ) { Text("Awal +0.5s", style = MaterialTheme.typography.labelSmall) }
                                    OutlinedButton(
                                        onClick = { onShiftSubtitleCueTiming(index, 0L, -500L) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("shift_cue_end_minus_$index")
                                    ) { Text("Akhir -0.5s", style = MaterialTheme.typography.labelSmall) }
                                    OutlinedButton(
                                        onClick = { onShiftSubtitleCueTiming(index, 0L, 500L) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("shift_cue_end_plus_$index")
                                    ) { Text("Akhir +0.5s", style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                        }
                    }
                }
            }

            // Subtitle Appearance: Text Color, Background Color, Transparency, Position
            Text(
                text = stringResource(R.string.editor_subtitle_style_section),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = FuturisticCyan
            )

            Text(
                text = stringResource(R.string.editor_subtitle_text_color),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                textSwatches.forEach { hex ->
                    val selected = segment.subtitleTextColorHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(parseSubtitleHexColor(hex, Color.White))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) FuturisticCyan else CosmicOutline,
                                shape = CircleShape
                            )
                            .clickable { onUpdateSubtitleTextColor(hex) }
                            .testTag("subtitle_text_color_${hex.removePrefix("#")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Warna teks $hex",
                                tint = if (hex == "#FFFFFF" || hex == "#FACC15") Color.Black else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.editor_subtitle_bg_color),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bgSwatches.forEach { hex ->
                    val selected = segment.subtitleBgColorHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(parseSubtitleHexColor(hex, Color(0xFF0B0E14)))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) FuturisticCyan else CosmicOutline,
                                shape = CircleShape
                            )
                            .clickable { onUpdateSubtitleBgColor(hex) }
                            .testTag("subtitle_bg_color_${hex.removePrefix("#")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Warna latar $hex",
                                tint = if (hex == "#FFFFFF") Color.Black else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.editor_subtitle_bg_alpha),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${(segment.subtitleBgAlpha * 100).toInt()}%",
                        style = MonoTimecodeStyle,
                        color = FuturisticCyan
                    )
                }
                Slider(
                    value = segment.subtitleBgAlpha,
                    onValueChange = onUpdateSubtitleBgAlpha,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = FuturisticCyan,
                        activeTrackColor = NeonPurple
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subtitle_bg_alpha_slider")
                )
            }

            Text(
                text = stringResource(R.string.editor_subtitle_position),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SubtitlePosition.entries.forEach { pos ->
                    FilterChip(
                        selected = segment.subtitlePosition == pos,
                        onClick = { onUpdateSubtitlePosition(pos) },
                        label = { Text(pos.label) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("subtitle_position_${pos.name.lowercase()}")
                    )
                }
            }

            // Export .SRT Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExportSubtitleSrt,
                    enabled = segment.subtitleCues.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FuturisticBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("export_srt_downloads_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SaveAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.editor_subtitle_export_srt),
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onSaveAsSrt,
                    enabled = segment.subtitleCues.isNotEmpty(),
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("export_srt_picker_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.editor_subtitle_save_as_srt),
                        color = FuturisticCyan,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onShareSrt,
                    enabled = segment.subtitleCues.isNotEmpty(),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .minimumInteractiveComponentSize()
                        .testTag("share_srt_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.editor_subtitle_share_srt),
                        color = Color.White,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorHookAiCard(
    segment: ClipSegment,
    editorState: EditorUiState,
    onToggleIntroHook: (Boolean) -> Unit,
    onUpdateHookDuration: (Long) -> Unit,
    onUpdateHookStyle: (HookOverlayStyle) -> Unit,
    onGenerateVisualHook: () -> Unit,
    onUpdateHook: (String) -> Unit,
    onUpdateCaption: (String) -> Unit,
    onRegenerateCaption: (CaptionTone) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.editor_hook_3s_section_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = FuturisticCyan
            )

            AiDemoNoticeBanner(compact = true)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.editor_hook_3s_toggle),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = segment.showIntroHook,
                    onCheckedChange = onToggleIntroHook,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NeonPurple
                    ),
                    modifier = Modifier.testTag("toggle_intro_hook_switch")
                )
            }

            Button(
                onClick = onGenerateVisualHook,
                enabled = !editorState.isGeneratingHook,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("generate_visual_hook_button")
            ) {
                if (editorState.isGeneratingHook) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(stringResource(R.string.editor_hook_3s_generating))
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(stringResource(R.string.editor_hook_3s_generate_cta))
                }
            }

            editorState.hookRationale?.let { rationale ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = rationale,
                        style = MaterialTheme.typography.bodySmall,
                        color = FuturisticCyan,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.editor_hook_3s_duration_label),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2_000L to "2 Detik", 3_000L to "3 Detik (Standar)", 4_000L to "4 Detik").forEach { (durMs, label) ->
                        FilterChip(
                            selected = segment.hookDurationMs == durMs,
                            onClick = { onUpdateHookDuration(durMs) },
                            label = { Text(label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.editor_hook_3s_style_label),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HookOverlayStyle.entries.forEach { style ->
                        FilterChip(
                            selected = segment.hookOverlayStyle == style,
                            onClick = { onUpdateHookStyle(style) },
                            label = { Text(style.label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.editor_hook_caption_section),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CaptionTone.entries.forEach { tone ->
                    FilterChip(
                        selected = segment.tone == tone,
                        onClick = { onRegenerateCaption(tone) },
                        label = { Text(tone.label) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            OutlinedTextField(
                value = segment.hookLine,
                onValueChange = onUpdateHook,
                label = { Text(stringResource(R.string.editor_hook_label)) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_hook_input")
            )

            OutlinedTextField(
                value = segment.captionText,
                onValueChange = onUpdateCaption,
                label = { Text(stringResource(R.string.editor_caption_label)) },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_caption_input")
            )

            OutlinedButton(
                onClick = { onRegenerateCaption(segment.tone) },
                enabled = !editorState.isRegeneratingCaption,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("regenerate_caption_button")
            ) {
                if (editorState.isRegeneratingCaption) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(R.string.editor_regenerate_caption))
            }
        }
    }
}

@Composable
private fun EditorAiMusicCard(
    segment: ClipSegment,
    editorState: EditorUiState,
    onAnalyzeAudioMusic: () -> Unit,
    onSelectMusicTrack: (MusicTrackRecommendation?) -> Unit,
    onSelectCustomMusicUrl: (String) -> Unit,
    onToggleMusicPreview: (MusicTrackRecommendation) -> Unit,
    onUpdateMusicVolume: (Float) -> Unit,
    onToggleIncludeAudio: (Boolean) -> Unit
) {
    var customAudioUrl by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = FuturisticCyan
                    )
                    Text(
                        text = stringResource(R.string.editor_music_section_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                if (segment.selectedMusicUrl != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = FuturisticCyan.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Aktif",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = FuturisticCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            AiDemoNoticeBanner(compact = true)

            Button(
                onClick = onAnalyzeAudioMusic,
                enabled = !editorState.isAnalyzingAudio,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("analyze_audio_music_button")
            ) {
                if (editorState.isAnalyzingAudio) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.editor_analyzing_audio_music))
                } else {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.editor_analyze_audio_music_cta))
                }
            }

            editorState.audioAnalysis?.let { analysis ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("audio_analysis_summary_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${analysis.detectedMood.label} • ~${analysis.estimatedBpm} BPM • Energi ${analysis.energyPercent}%",
                            style = MonoTimecodeStyle.copy(fontWeight = FontWeight.Bold),
                            color = FuturisticCyan
                        )
                        Text(
                            text = analysis.analysisSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.editor_include_audio),
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = segment.includeAudio,
                    onCheckedChange = onToggleIncludeAudio,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NeonPurple
                    ),
                    modifier = Modifier.testTag("music_panel_include_audio_switch")
                )
            }

            if (segment.selectedMusicUrl != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.editor_music_volume_label),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "${(segment.musicVolume * 100).toInt()}%",
                            style = MonoTimecodeStyle,
                            color = FuturisticCyan
                        )
                    }
                    Slider(
                        value = segment.musicVolume,
                        onValueChange = onUpdateMusicVolume,
                        valueRange = 0.05f..1.0f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("music_volume_slider")
                    )
                }
            }

            OutlinedButton(
                onClick = { onSelectMusicTrack(null) },
                border = BorderStroke(
                    1.dp,
                    if (segment.selectedMusicUrl == null) FuturisticCyan else CosmicOutline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("select_no_music_button")
            ) {
                Text(
                    text = stringResource(R.string.editor_music_none),
                    color = if (segment.selectedMusicUrl == null) FuturisticCyan else Color.White
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                editorState.recommendedTracks.forEach { track ->
                    val isSelected = segment.selectedMusicTrackId == track.id || segment.selectedMusicUrl == track.audioUrl
                    val isPreviewing = editorState.previewingTrackId == track.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) NeonPurple.copy(alpha = 0.22f) else CosmicSurfaceElevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) FuturisticCyan else CosmicOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectMusicTrack(track) }
                            .testTag("music_track_item_${track.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = { onToggleMusicPreview(track) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("music_preview_button_${track.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPreviewing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPreviewing) "Hentikan pratinjau" else "Putar pratinjau",
                                    tint = FuturisticCyan
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = FuturisticCyan.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "${track.matchScore}%",
                                            style = MonoTimecodeStyle,
                                            color = FuturisticCyan,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${track.mood.label} • ${track.bpm} BPM • ${track.licenseLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (track.rationale.isNotBlank()) {
                                    Text(
                                        text = track.rationale,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FuturisticCyan.copy(alpha = 0.9f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Terpilih",
                                    tint = FuturisticCyan
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customAudioUrl,
                    onValueChange = { customAudioUrl = it },
                    label = { Text(stringResource(R.string.editor_music_custom_url_label)) },
                    placeholder = { Text("https://example.com/audio.mp3") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_music_url_input")
                )
                OutlinedButton(
                    onClick = {
                        onSelectCustomMusicUrl(customAudioUrl)
                        customAudioUrl = ""
                    },
                    enabled = customAudioUrl.isNotBlank(),
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("add_custom_music_url_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddLink,
                        contentDescription = null,
                        tint = FuturisticCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.editor_music_custom_url_cta))
                }
            }
        }
    }
}

@Composable
private fun EditorTransitionCard(
    segment: ClipSegment,
    canMerge: Boolean,
    onSelectStyle: (VideoTransitionStyle) -> Unit,
    onSelectDuration: (Long) -> Unit,
    onMergeAllClips: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Compare,
                    contentDescription = null,
                    tint = FuturisticCyan
                )
                Text(
                    text = stringResource(R.string.editor_transition_section_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VideoTransitionStyle.entries.forEach { style ->
                    val selected = segment.transitionStyle == style
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) NeonPurple.copy(alpha = 0.24f) else CosmicSurfaceElevated,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) FuturisticCyan else CosmicOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectStyle(style) }
                            .testTag("transition_style_${style.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = style.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Aktif",
                                    tint = FuturisticCyan
                                )
                            }
                        }
                    }
                }
            }

            if (segment.transitionStyle != VideoTransitionStyle.NONE) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.editor_transition_duration_label),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(400L to "0.4 Detik", 600L to "0.6 Detik", 1_000L to "1.0 Detik").forEach { (durMs, label) ->
                            FilterChip(
                                selected = segment.transitionDurationMs == durMs,
                                onClick = { onSelectDuration(durMs) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("transition_duration_$durMs")
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onMergeAllClips,
                enabled = canMerge,
                border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("editor_merge_clips_transitions_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.CallMerge,
                    contentDescription = null,
                    tint = FuturisticCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.editor_merge_clips_cta),
                    color = FuturisticCyan
                )
            }
        }
    }
}
