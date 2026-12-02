package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.ai.FirebaseAiClipperRepository
import com.example.data.ai.PlaceholderAiClipperRepository
import com.example.data.firebase.FirestoreClipRepository
import com.example.domain.model.ExportProgressState
import com.example.domain.model.ExportedClip
import com.example.media.SocialShareHelper
import com.example.ui.auth.LocalGoogleSessionStore
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOut
import com.example.ui.components.BackgroundRenderQueueStrip
import com.example.ui.components.ExportProgressBanner
import com.example.ui.components.SocialShareBottomSheet
import com.example.ui.components.StudioHelpDialog
import com.example.ui.components.StudioSettingsDialog
import com.example.ui.screens.AiAnalysisProgressScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BatchQueueScreen
import com.example.ui.screens.ClipEditorScreen
import com.example.ui.screens.ExportSettingsScreen
import com.example.ui.screens.ExportSuccessScreen
import com.example.ui.screens.ExportsScreen
import com.example.ui.screens.PopularVideosScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.WebPortalScreen
import com.example.ui.state.ClipperViewModel
import com.example.ui.theme.ActionButtonGradient
import com.example.ui.theme.CosmicBackground
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.FuturisticBlue
import com.example.ui.theme.FuturisticCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StudioGold
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_SPLASH = "splash"
const val ROUTE_STUDIO = "studio"
const val ROUTE_EXPLORE = "explore"
const val ROUTE_ANALYZING = "analyzing"
const val ROUTE_PROJECTS = "projects"
const val ROUTE_EXPORTS = "exports"
const val ROUTE_EDITOR = "editor/{segmentId}?tool={tool}"
const val ROUTE_EXPORT_SETTINGS = "export_settings/{segmentId}"
const val ROUTE_EXPORT_SUCCESS = "export_success"
const val ROUTE_BATCH_QUEUE = "batch_queue"
const val ROUTE_WEB_PORTAL = "web_portal"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = ROUTE_STUDIO,
        labelRes = R.string.nav_studio,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_studio"
    ),
    TopLevelDestination(
        route = ROUTE_EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore"
    ),
    TopLevelDestination(
        route = ROUTE_PROJECTS,
        labelRes = R.string.nav_clips,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_clips"
    ),
    TopLevelDestination(
        route = ROUTE_EXPORTS,
        labelRes = R.string.nav_exports,
        selectedIcon = Icons.Filled.VideoLibrary,
        unselectedIcon = Icons.Outlined.VideoLibrary,
        testTag = "nav_exports"
    )
)

@Composable
fun AiClipperApp(
    sharedLinkText: String? = null,
    onSharedLinkConsumed: () -> Unit = {},
    openBatchQueueRequested: Boolean = false,
    onOpenBatchQueueConsumed: () -> Unit = {}
) {
    val appContext = LocalContext.current
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var localGoogleSession by remember { mutableStateOf(LocalGoogleSessionStore.load(appContext)) }
    var splashCompleted by remember { mutableStateOf(false) }

    if (!splashCompleted) {
        SplashScreen(
            onFinished = { splashCompleted = true }
        )
        return
    }

    val signedInUser = currentUser
    val activeLocalSession = if (signedInUser == null) localGoogleSession else null

    if (signedInUser == null && activeLocalSession == null) {
        AuthScreen(
            onAuthSuccess = {},
            onLocalModeSuccess = { session ->
                localGoogleSession = session
            }
        )
    } else {
        val sessionKey = signedInUser?.uid
            ?: "local_${activeLocalSession?.accountLabel?.ifBlank { activeLocalSession.displayName } ?: "studio"}"
        androidx.compose.runtime.key(sessionKey) {
            val userViewModel: ClipperViewModel = viewModel(
                key = sessionKey,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        if (signedInUser != null) {
                            val databaseId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(databaseId)
                            ClipperViewModel(
                                application = app,
                                currentUserId = signedInUser.uid,
                                firestoreRepository = FirestoreClipRepository(db),
                                aiRepository = FirebaseAiClipperRepository()
                            )
                        } else {
                            ClipperViewModel(
                                application = app,
                                currentUserId = null,
                                firestoreRepository = null,
                                aiRepository = PlaceholderAiClipperRepository()
                            )
                        }
                    }
                }
            )
            androidx.compose.runtime.LaunchedEffect(sessionKey) {
                if (signedInUser != null) {
                    userViewModel.ensureCloudSyncActive()
                } else {
                    activeLocalSession?.noticeMessage?.let { notice ->
                        userViewModel.postStatusMessage(notice)
                    }
                }
            }
            val displayName = signedInUser?.displayName?.takeIf { it.isNotBlank() }
                ?: signedInUser?.email
                ?: activeLocalSession?.displayName?.takeIf { it.isNotBlank() }
                ?: "Kreator Google"

            AuthenticatedAiClipperContent(
                userDisplayName = displayName,
                sharedLinkText = sharedLinkText,
                onSharedLinkConsumed = onSharedLinkConsumed,
                openBatchQueueRequested = openBatchQueueRequested,
                onOpenBatchQueueConsumed = onOpenBatchQueueConsumed,
                onSignOutComplete = {
                    LocalGoogleSessionStore.clear(appContext)
                    localGoogleSession = null
                },
                viewModel = userViewModel
            )
        }
    }
}

@Composable
private fun AuthenticatedAiClipperContent(
    userDisplayName: String,
    sharedLinkText: String?,
    onSharedLinkConsumed: () -> Unit,
    openBatchQueueRequested: Boolean,
    onOpenBatchQueueConsumed: () -> Unit,
    onSignOutComplete: () -> Unit,
    viewModel: ClipperViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.selectedProjectId.collectAsStateWithLifecycle()
    val activeSegments by viewModel.activeSegments.collectAsStateWithLifecycle()
    val exportedClips by viewModel.exportedClips.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val exportProgress by viewModel.exportProgress.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val shareSheetState by viewModel.shareSheetState.collectAsStateWithLifecycle()
    val autoOpenShareSheet by viewModel.autoOpenShareSheet.collectAsStateWithLifecycle()
    val batchQueue by viewModel.batchQueue.collectAsStateWithLifecycle()
    val batchConfig by viewModel.batchConfig.collectAsStateWithLifecycle()
    val isBatchRunning by viewModel.isBatchRunning.collectAsStateWithLifecycle()
    val exportRenderQueue by viewModel.exportRenderQueue.collectAsStateWithLifecycle()
    val isRenderQueueRunning by viewModel.isRenderQueueRunning.collectAsStateWithLifecycle()
    val undoHistoryState by viewModel.undoHistoryState.collectAsStateWithLifecycle()
    val cloudSyncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    val cloudUpdateState by viewModel.cloudUpdateState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var lastCompletedExport by remember { mutableStateOf<ExportedClip?>(null) }
    var showSidebarSettingsDialog by remember { mutableStateOf(false) }
    var showSidebarHelpDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(sharedLinkText) {
        if (!sharedLinkText.isNullOrBlank()) {
            viewModel.onSharedLinkReceived(sharedLinkText)
            onSharedLinkConsumed()
            navController.navigate(ROUTE_STUDIO) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(openBatchQueueRequested) {
        if (openBatchQueueRequested) {
            onOpenBatchQueueConsumed()
            navController.navigate(ROUTE_BATCH_QUEUE) {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(statusBanner) {
        val message = statusBanner
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusBanner()
        }
    }

    // Automatically route back from Analysis Progress screen if analysis stops/errors without completion
    LaunchedEffect(currentRoute, studioState.isAnalyzing, studioState.errorMessage) {
        if (currentRoute == ROUTE_ANALYZING && !studioState.isAnalyzing && studioState.errorMessage != null) {
            navController.popBackStack()
        }
    }

    val startAnalysisFlow = {
        if (studioState.selectedVideo != null) {
            navController.navigate(ROUTE_ANALYZING) {
                launchSingleTop = true
            }
            viewModel.analyzeSelectedVideo {
                navController.navigate(ROUTE_PROJECTS) {
                    popUpTo(ROUTE_ANALYZING) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val topLevelRoutes = remember { topLevelDestinations.map { it.route }.toSet() }
    val isTopLevel = currentRoute in topLevelRoutes

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicBackground)
    ) {
        val useExpandedSidebar = maxWidth >= 840.dp
        val useNavRail = maxWidth in 600.dp..839.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = CosmicBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useNavRail && !useExpandedSidebar) {
                    AldiBottomBar(
                        currentRoute = currentRoute,
                        exportedCount = exportedClips.size,
                        onSelectRoute = { route ->
                            navController.navigate(route) {
                                popUpTo(ROUTE_STUDIO) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onCenterClipClick = {
                            if (currentRoute == ROUTE_STUDIO && studioState.selectedVideo != null) {
                                startAnalysisFlow()
                            } else {
                                navController.navigate(ROUTE_STUDIO) {
                                    popUpTo(ROUTE_STUDIO) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useExpandedSidebar) {
                    V10StudioExpandedSidebar(
                        currentRoute = currentRoute,
                        exportedCount = exportedClips.size,
                        batchQueueCount = batchQueue.size + exportRenderQueue.count { it.isPendingOrActive },
                        onDashboardClick = {
                            navController.navigate(ROUTE_STUDIO) {
                                popUpTo(ROUTE_STUDIO) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onClipEditorClick = {
                            viewModel.prepareManualClipForExportSettings { segId ->
                                navController.navigate("editor/$segId?tool=trim")
                            }
                        },
                        onSubtitleStudioClick = {
                            viewModel.prepareManualClipForExportSettings { segId ->
                                navController.navigate("editor/$segId?tool=subtitle")
                            }
                        },
                        onAiAutoClipClick = {
                            if (studioState.selectedVideo != null) {
                                startAnalysisFlow()
                            } else {
                                navController.navigate(ROUTE_STUDIO) {
                                    popUpTo(ROUTE_STUDIO) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                                viewModel.postStatusMessage("Pilih video terlebih dahulu untuk menggunakan AI Auto Clip.")
                            }
                        },
                        onExportStudioClick = {
                            navController.navigate(ROUTE_EXPORTS) {
                                popUpTo(ROUTE_STUDIO) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onMyProjectsClick = {
                            navController.navigate(ROUTE_PROJECTS) {
                                popUpTo(ROUTE_STUDIO) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onSettingsClick = { showSidebarSettingsDialog = true },
                        onHelpClick = { showSidebarHelpDialog = true },
                        onBatchCloudClick = {
                            navController.navigate(ROUTE_BATCH_QUEUE) {
                                launchSingleTop = true
                            }
                        }
                    )
                } else if (isTopLevel && useNavRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                        containerColor = CosmicSurface
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val badgeCount = if (dest.route == ROUTE_EXPORTS) exportedClips.size else 0
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(ROUTE_STUDIO) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge { Text(badgeCount.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (currentRoute !in setOf(ROUTE_BATCH_QUEUE, ROUTE_ANALYZING, ROUTE_EXPORT_SUCCESS, ROUTE_WEB_PORTAL)) {
                        BackgroundRenderQueueStrip(
                            jobs = exportRenderQueue,
                            onOpenQueue = {
                                navController.navigate(ROUTE_BATCH_QUEUE) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    if (isTopLevel) {
                        ExportProgressBanner(
                            state = exportProgress,
                            onCancel = viewModel::cancelExport,
                            onOpenExports = {
                                navController.navigate(ROUTE_EXPORTS) {
                                    popUpTo(ROUTE_STUDIO) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onDismiss = viewModel::resetExportState
                        )
                        if (isBatchRunning && batchQueue.isNotEmpty()) {
                            val activeItem = batchQueue.firstOrNull { it.isActive }
                            val doneCount = batchQueue.count { it.status == com.example.domain.model.BatchItemStatus.COMPLETED }
                            val overallPct = batchQueue.sumOf { it.progressPercent }.toFloat() / (batchQueue.size * 100f)
                            Surface(
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                                color = CosmicSurface,
                                border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .clickable {
                                        navController.navigate(ROUTE_BATCH_QUEUE) {
                                            launchSingleTop = true
                                        }
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Batch (${doneCount}/${batchQueue.size}): ${activeItem?.sourceLabel ?: "Memproses…"}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            maxLines = 1,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = {
                                                navController.navigate(ROUTE_BATCH_QUEUE) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text("Lihat", color = FuturisticCyan)
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { overallPct.coerceIn(0f, 1f) },
                                        color = FuturisticCyan,
                                        modifier = Modifier.fillMaxWidth().height(5.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_STUDIO
                        ) {

                            composable(ROUTE_STUDIO) {
                                StudioScreen(
                                    studioState = studioState,
                                    recentProjects = projects,
                                    isExporting = exportProgress is ExportProgressState.Exporting,
                                    batchQueueCount = batchQueue.size,
                                    isBatchRunning = isBatchRunning,
                                    exportRenderQueueCount = exportRenderQueue.count { it.isPendingOrActive },
                                    isRenderQueueRunning = isRenderQueueRunning,
                                    undoState = undoHistoryState,
                                    onUndo = viewModel::undoGlobal,
                                    onRedo = viewModel::redoGlobal,
                                    onImportSourceChanged = viewModel::updateImportSource,
                                    onLinkInputChanged = viewModel::updateLinkInput,
                                    onResolveSocialLink = { viewModel.resolveSocialLink() },
                                    onDirectExportLink = { url ->
                                        viewModel.directExportFromLink(url) { clip ->
                                            lastCompletedExport = clip
                                            viewModel.resetExportState()
                                            navController.navigate(ROUTE_EXPORT_SUCCESS) {
                                                launchSingleTop = true
                                            }
                                            if (autoOpenShareSheet) {
                                                viewModel.openShareSheetForClip(clip)
                                            }
                                        }
                                    },
                                    onEnqueueSingleUrl = { url ->
                                        viewModel.enqueueSocialLinks(url)
                                        navController.navigate(ROUTE_BATCH_QUEUE) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onVideoPicked = viewModel::onVideoSelected,
                                    onMediaResolved = viewModel::updateSelectedVideoMediaInfo,
                                    onEnqueueMultipleVideos = { uris ->
                                        viewModel.enqueueGalleryVideos(uris)
                                        navController.navigate(ROUTE_BATCH_QUEUE) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onOpenBatchQueue = {
                                        navController.navigate(ROUTE_BATCH_QUEUE) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onStudioTrimChanged = viewModel::updateStudioTrim,
                                    onFilterSelected = viewModel::updateStudioFilter,
                                    onBrightnessChanged = viewModel::updateStudioBrightness,
                                    onResetFilters = viewModel::resetStudioFilters,
                                    onSuggestTimestamps = viewModel::suggestTimestampsForStudio,
                                    onFindLocalHighlights = viewModel::findLocalSceneHighlightsForStudio,
                                    onClearLocalHighlights = viewModel::clearLocalSceneHighlightsForStudio,
                                    onSelectLocalHighlight = viewModel::selectLocalSceneHighlight,
                                    onExportManualClip = {
                                        viewModel.exportManualStudioClip { clip ->
                                            lastCompletedExport = clip
                                            viewModel.resetExportState()
                                            navController.navigate(ROUTE_EXPORT_SUCCESS) {
                                                launchSingleTop = true
                                            }
                                            if (autoOpenShareSheet) {
                                                viewModel.openShareSheetForClip(clip)
                                            }
                                        }
                                    },
                                    onEnqueueManualClip = {
                                        viewModel.enqueueManualStudioClipForBackgroundExport(autoStart = true)
                                    },
                                    onPlatformSelected = viewModel::updateTargetPlatform,
                                    onAspectRatioSelected = viewModel::updateStudioAspectRatio,
                                    onContainerFormatSelected = viewModel::updateStudioContainerFormat,
                                    onClearSelectedVideo = viewModel::clearSelectedVideoForStudio,
                                    onClearStudioNotice = viewModel::clearStudioError,
                                    onOpenClipEditor = {
                                        viewModel.prepareManualClipForExportSettings { segId ->
                                            navController.navigate("editor/$segId?tool=trim")
                                        }
                                    },
                                    onOpenSubtitleStudio = {
                                        viewModel.prepareManualClipForExportSettings { segId ->
                                            navController.navigate("editor/$segId?tool=subtitle")
                                        }
                                    },
                                    onOpenExportsGallery = {
                                        navController.navigate(ROUTE_EXPORTS) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onFocusTopicChanged = viewModel::updateFocusTopic,
                                    onWatermarkChanged = viewModel::updateStudioWatermark,
                                    onAnalyzeClick = startAnalysisFlow,
                                    onSelectPopularVideo = { item ->
                                        viewModel.loadPopularVideo(item)
                                    },
                                    onSeeAllPopular = {
                                        navController.navigate(ROUTE_EXPLORE) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenProject = { projectId ->
                                        viewModel.selectProject(projectId)
                                        navController.navigate(ROUTE_PROJECTS) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onDeleteProject = viewModel::deleteProject,
                                    onOpenWebStudio = {
                                        navController.navigate(ROUTE_WEB_PORTAL) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onSwitchToWebMode = {
                                        viewModel.downgradeStudioVideoToWebMode(
                                            "Mode Web aktif untuk tautan media sosial. Ketuk Buka di Browser atau Pilih Video Lokal."
                                        )
                                    },
                                    userDisplayName = userDisplayName,
                                    cloudSyncState = cloudSyncState,
                                    cloudUpdateState = cloudUpdateState,
                                    onSyncCloudNow = { viewModel.triggerCloudAutoUpdate(silent = false) },
                                    onToggleAutoCloudUpdate = viewModel::setCloudAutoUpdateEnabled,
                                    onUpdateCloudFeedUrl = viewModel::updateCloudManifestUrlAndSync,
                                    onCheckPlayStoreUpdate = {
                                        runCatching {
                                            context.startActivity(viewModel.buildPlayStoreUpdateIntent())
                                        }.onFailure {
                                            viewModel.postStatusMessage("Pembaruan aplikasi otomatis tersedia melalui Google Play Store.")
                                        }
                                    },
                                    onSignOut = {
                                        signOut(
                                            context = context,
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onBeforeSignOut = { viewModel.prepareForSignOut() },
                                            onSignOutComplete = onSignOutComplete
                                        )
                                    }
                                )
                            }

                            composable(ROUTE_WEB_PORTAL) {
                                WebPortalScreen(
                                    onBack = { navController.popBackStack() },
                                    onSwitchToNativeWithUrl = { embeddedUrl ->
                                        if (!embeddedUrl.isNullOrBlank()) {
                                            viewModel.onSharedLinkReceived(embeddedUrl)
                                        }
                                        navController.popBackStack()
                                    },
                                    onDownloadFeedback = viewModel::postStatusMessage
                                )
                            }

                            composable(ROUTE_BATCH_QUEUE) {
                                BatchQueueScreen(
                                    queueItems = batchQueue,
                                    config = batchConfig,
                                    isBatchRunning = isBatchRunning,
                                    isCloudSyncConnected = cloudSyncState is com.example.ui.state.CloudSyncUiState.Synced,
                                    exportRenderJobs = exportRenderQueue,
                                    isRenderQueueRunning = isRenderQueueRunning,
                                    onCancelExportJob = viewModel::cancelExportRenderJob,
                                    onRetryExportJob = { jobId -> viewModel.retryExportRenderJob(jobId, autoStart = true) },
                                    onRemoveExportJob = viewModel::removeExportRenderJob,
                                    onClearCompletedExports = viewModel::clearCompletedExportRenderJobs,
                                    onOpenExportsGallery = {
                                        navController.navigate(ROUTE_EXPORTS) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onBack = { navController.popBackStack() },
                                    onEnqueueGalleryVideos = { uris ->
                                        viewModel.enqueueGalleryVideos(uris)
                                    },
                                    onEnqueueSocialLinks = { linksText ->
                                        viewModel.enqueueSocialLinks(linksText)
                                    },
                                    onUpdatePlatform = viewModel::updateBatchPlatform,
                                    onUpdateFilter = viewModel::updateBatchFilter,
                                    onUpdateAutoExport = viewModel::updateBatchAutoExport,
                                    onUpdateWatermark = viewModel::updateBatchWatermark,
                                    onUpdateExecutionMode = viewModel::updateBatchExecutionMode,
                                    onUpdateNotifyOnCompletion = viewModel::updateBatchNotifyOnCompletion,
                                    onSaveRemoteBackendEndpoint = viewModel::updateBatchBackendEndpoint,
                                    onStartBatch = viewModel::startBatchProcessing,
                                    onCancelBatch = viewModel::cancelBatchProcessing,
                                    onRetryItem = viewModel::retryBatchItem,
                                    onRemoveItem = viewModel::removeBatchItem,
                                    onClearCompleted = viewModel::clearCompletedBatchItems,
                                    onOpenProject = { projectId ->
                                        viewModel.selectProject(projectId)
                                        navController.navigate(ROUTE_PROJECTS) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onShareExportedClip = viewModel::openShareSheetByExportedId
                                )
                            }

                            composable(ROUTE_EXPLORE) {
                                PopularVideosScreen(
                                    onBack = {
                                        navController.navigate(ROUTE_STUDIO) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onSelectPopularVideo = { item ->
                                        viewModel.loadPopularVideo(item)
                                        navController.navigate(ROUTE_STUDIO) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onImportCustomLink = { url ->
                                        viewModel.onSharedLinkReceived(url)
                                        navController.navigate(ROUTE_STUDIO) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onQuickAiPick = { item ->
                                        viewModel.loadPopularVideo(item)
                                        navController.navigate(ROUTE_STUDIO) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }

                            composable(ROUTE_ANALYZING) {
                                AiAnalysisProgressScreen(
                                    progress = studioState.analysisProgress,
                                    stepIndex = studioState.analysisStepIndex,
                                    onCancel = {
                                        viewModel.cancelAnalysis()
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(ROUTE_PROJECTS) {
                                ProjectsScreen(
                                    projects = projects,
                                    selectedProjectId = selectedProjectId,
                                    segments = activeSegments,
                                    isExporting = exportProgress is ExportProgressState.Exporting,
                                    undoState = undoHistoryState,
                                    onUndo = viewModel::undoGlobal,
                                    onRedo = viewModel::redoGlobal,
                                    onSelectProject = viewModel::selectProject,
                                    onEditSegment = { segmentId ->
                                        viewModel.loadSegmentForEditor(segmentId)
                                        navController.navigate("editor/$segmentId")
                                    },
                                    onExportSegment = { segment ->
                                        viewModel.loadSegmentForEditor(segment.id)
                                        navController.navigate("export_settings/${segment.id}")
                                    },
                                    onEnqueueSegment = { segment ->
                                        viewModel.enqueueClipForBackgroundExport(segment, autoStart = true)
                                    },
                                    onEnqueueAllSegments = {
                                        viewModel.enqueueMultipleClipsForBackgroundExport(activeSegments, autoStart = true)
                                    },
                                    onToggleFavorite = viewModel::toggleSegmentFavorite,
                                    onBookmarkAllFavorites = viewModel::bookmarkTopClipsFavorite,
                                    onMergeAllWithTransitions = {
                                        val projId = selectedProjectId ?: projects.firstOrNull()?.id
                                        if (projId != null) {
                                            viewModel.exportCombinedProjectWithTransitions(projId)
                                        }
                                    },
                                    onAttachLocalVideo = viewModel::attachLocalVideoToProject,
                                    onGoToStudio = {
                                        navController.navigate(ROUTE_STUDIO) {
                                            popUpTo(ROUTE_STUDIO) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(ROUTE_EXPORTS) {
                                ExportsScreen(
                                    exportedClips = exportedClips,
                                    onSaveToGallery = viewModel::saveExportToGallery,
                                    onDownloadExport = viewModel::downloadExportToPhone,
                                    onOpenShareSheet = viewModel::openShareSheetForClip,
                                    onDeleteExport = viewModel::deleteExportedClip
                                )
                            }

                            composable(
                                route = ROUTE_EDITOR,
                                arguments = listOf(
                                    navArgument("segmentId") { type = NavType.LongType },
                                    navArgument("tool") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = "trim"
                                    }
                                )
                            ) { backStack ->
                                val segmentId = backStack.arguments?.getLong("segmentId") ?: 0L
                                val initialTool = backStack.arguments?.getString("tool")
                                LaunchedEffect(segmentId) {
                                    if (editorState.segment?.id != segmentId) {
                                        viewModel.loadSegmentForEditor(segmentId)
                                    }
                                }
                                LaunchedEffect(exportProgress) {
                                    val completed = exportProgress as? ExportProgressState.Completed
                                    if (completed != null) {
                                        lastCompletedExport = completed.exportedClip
                                        viewModel.resetExportState()
                                        navController.navigate(ROUTE_EXPORT_SUCCESS) {
                                            launchSingleTop = true
                                        }
                                        if (autoOpenShareSheet) {
                                            viewModel.openShareSheetForClip(completed.exportedClip)
                                        }
                                    }
                                }
                                ClipEditorScreen(
                                    editorState = editorState,
                                    exportProgress = exportProgress,
                                    initialTool = initialTool,
                                    undoState = undoHistoryState,
                                    onUndo = viewModel::undoGlobal,
                                    onRedo = viewModel::redoGlobal,
                                    onBack = { navController.popBackStack() },
                                    onUpdateTrim = viewModel::updateEditorTrim,
                                    onUpdateAspectRatio = viewModel::updateEditorAspectRatio,
                                    onUpdateContainerFormat = viewModel::updateEditorContainerFormat,
                                    onUpdateFilter = viewModel::updateEditorFilter,
                                    onUpdateBrightness = viewModel::updateEditorBrightness,
                                    onResetFilters = viewModel::resetEditorFilters,
                                    onToggleSubtitles = viewModel::toggleEditorSubtitles,
                                    onToggleIncludeAudio = viewModel::toggleEditorIncludeAudio,
                                    onToggleWatermark = viewModel::toggleEditorWatermark,
                                    onToggleIntroHook = viewModel::toggleEditorIntroHook,
                                    onUpdateHookDuration = viewModel::updateEditorHookDuration,
                                    onUpdateHookStyle = viewModel::updateEditorHookStyle,
                                    onGenerateVisualHook = viewModel::generateVisualHookForActiveSegment,
                                    onAnalyzeAudioMusic = viewModel::analyzeAudioAndRecommendMusicForActiveSegment,
                                    onSelectMusicTrack = viewModel::selectMusicTrackForEditor,
                                    onSelectCustomMusicUrl = viewModel::selectCustomMusicUrlForEditor,
                                    onToggleMusicPreview = viewModel::toggleMusicPreview,
                                    onStopMusicPreview = viewModel::stopMusicPreview,
                                    onUpdateMusicVolume = viewModel::updateEditorMusicVolume,
                                    onUpdateTransitionStyle = viewModel::updateEditorTransitionStyle,
                                    onUpdateTransitionDuration = viewModel::updateEditorTransitionDuration,
                                    onMergeAllClipsWithTransitions = {
                                        val projId = editorState.project?.id ?: selectedProjectId
                                        if (projId != null) {
                                            viewModel.exportCombinedProjectWithTransitions(projId)
                                        }
                                    },
                                    onUpdateHook = viewModel::updateEditorHook,
                                    onUpdateCaption = viewModel::updateEditorCaption,
                                    onRegenerateCaption = viewModel::regenerateCaptionWithTone,
                                    onGenerateSubtitles = viewModel::generateSubtitlesForActiveSegment,
                                    onUpdateSubtitleCue = viewModel::updateSubtitleCueText,
                                    onAddSubtitleCue = viewModel::addManualSubtitleCue,
                                    onRemoveSubtitleCue = viewModel::removeSubtitleCue,
                                    onShiftSubtitleCueTiming = viewModel::shiftSubtitleCueTiming,
                                    onClearAllSubtitleCues = viewModel::clearAllSubtitleCues,
                                    onUpdateSubtitleTextColor = viewModel::updateSubtitleTextColorHex,
                                    onUpdateSubtitleBgColor = viewModel::updateSubtitleBgColorHex,
                                    onUpdateSubtitleBgAlpha = viewModel::updateSubtitleBgAlpha,
                                    onUpdateSubtitlePosition = viewModel::updateSubtitlePosition,
                                    onExportSubtitleSrt = viewModel::exportActiveSubtitleSrt,
                                    onExportSubtitleSrtToUri = viewModel::exportActiveSubtitleSrtToUri,
                                    onGetShareableSrtUri = viewModel::getShareableSrtUriForActiveSegment,
                                    onSwitchClip = viewModel::switchEditorSegment,
                                    onAddClip = { viewModel.addManualClipToActiveProject() },
                                    onDuplicateClip = viewModel::duplicateActiveClipInProject,
                                    onDeleteClip = viewModel::deleteClipFromActiveProject,
                                    onSaveChanges = viewModel::saveEditorChanges,
                                    onSaveDirectToGallery = { seg, srcUri ->
                                        viewModel.exportSegment(seg, srcUri)
                                    },
                                    onOpenExportSettings = {
                                        val segId = editorState.segment?.id ?: segmentId
                                        navController.navigate("export_settings/$segId")
                                    },
                                    onEnqueueForBackgroundExport = {
                                        viewModel.enqueueActiveEditorSegmentForBackgroundExport(autoStart = true)
                                    },
                                    onAttachLocalVideo = viewModel::attachLocalVideoToProject,
                                    onSwitchToWebMode = { projId ->
                                        viewModel.downgradeProjectStreamToWebMode(
                                            projId,
                                            "Mode Web aktif. Ketuk Buka di Browser atau Pilih Video Lokal."
                                        )
                                    },
                                    onCancelExport = viewModel::cancelExport,
                                    onDismissExportBanner = viewModel::resetExportState,
                                    onOpenExports = {
                                        navController.navigate(ROUTE_EXPORTS) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }

                            composable(
                                route = ROUTE_EXPORT_SETTINGS,
                                arguments = listOf(
                                    navArgument("segmentId") { type = NavType.LongType }
                                )
                            ) { backStack ->
                                val segmentId = backStack.arguments?.getLong("segmentId") ?: 0L
                                LaunchedEffect(segmentId) {
                                    if (editorState.segment?.id != segmentId) {
                                        viewModel.loadSegmentForEditor(segmentId)
                                    }
                                }
                                ExportSettingsScreen(
                                    editorState = editorState,
                                    exportProgress = exportProgress,
                                    autoOpenShareSheet = autoOpenShareSheet,
                                    undoState = undoHistoryState,
                                    onUndo = viewModel::undoGlobal,
                                    onRedo = viewModel::redoGlobal,
                                    onBack = { navController.popBackStack() },
                                    onSelectAspectRatio = viewModel::updateEditorAspectRatio,
                                    onSelectContainerFormat = viewModel::updateEditorContainerFormat,
                                    onSelectQuality = viewModel::updateEditorExportQuality,
                                    onToggleSubtitles = viewModel::toggleEditorSubtitles,
                                    onToggleIncludeAudio = viewModel::toggleEditorIncludeAudio,
                                    onToggleMusic = viewModel::toggleAutoMusicOnExportSettings,
                                    onToggleAutoOpenShareSheet = viewModel::setAutoOpenShareSheet,
                                    onToggleWatermark = viewModel::toggleEditorWatermark,
                                    onExportSubtitleSrt = viewModel::exportActiveSubtitleSrt,
                                    onStartExport = { seg, sourceUri ->
                                        viewModel.exportSegment(seg, sourceUri)
                                    },
                                    onEnqueueExport = { seg, sourceUri ->
                                        viewModel.enqueueClipForBackgroundExport(seg, sourceUri, autoStart = true)
                                        navController.popBackStack()
                                    },
                                    onAttachLocalVideo = viewModel::attachLocalVideoToProject,
                                    onAttachStreamUrl = viewModel::attachStreamUrlToProject,
                                    onCancelExport = viewModel::cancelExport,
                                    onExportCompleted = { clip ->
                                        lastCompletedExport = clip
                                        viewModel.resetExportState()
                                        navController.navigate(ROUTE_EXPORT_SUCCESS) {
                                            popUpTo(ROUTE_EXPORT_SETTINGS) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                        if (autoOpenShareSheet) {
                                            viewModel.openShareSheetForClip(clip)
                                        }
                                    }
                                )
                            }

                            composable(ROUTE_EXPORT_SUCCESS) {
                                val fallbackClip = lastCompletedExport ?: exportedClips.firstOrNull()
                                val matchingSegment = remember(fallbackClip?.segmentId, activeSegments, editorState.segment) {
                                    activeSegments.firstOrNull { it.id == fallbackClip?.segmentId }
                                        ?: editorState.segment?.takeIf { it.id == fallbackClip?.segmentId }
                                }
                                val resolvedCaption = remember(fallbackClip, matchingSegment) {
                                    fallbackClip?.let { SocialShareHelper.buildDefaultCaption(it, matchingSegment) }
                                }
                                ExportSuccessScreen(
                                    exportedClip = fallbackClip,
                                    shareCaption = resolvedCaption,
                                    onGetShareUri = viewModel::getShareUri,
                                    onSaveToGallery = viewModel::saveExportToGallery,
                                    onDownloadToPhone = viewModel::downloadExportToPhone,
                                    onOpenShareSheet = viewModel::openShareSheetForClip,
                                    onShareFeedback = viewModel::postStatusMessage,
                                    onEditAgain = {
                                        val targetSegId = fallbackClip?.segmentId ?: editorState.segment?.id
                                        if (targetSegId != null && targetSegId > 0L) {
                                            viewModel.loadSegmentForEditor(targetSegId)
                                            navController.navigate("editor/$targetSegId") {
                                                popUpTo(ROUTE_EXPORT_SUCCESS) { inclusive = true }
                                            }
                                        } else {
                                            navController.popBackStack()
                                        }
                                    },
                                    onOpenExportsHistory = {
                                        navController.navigate(ROUTE_EXPORTS) {
                                            popUpTo(ROUTE_STUDIO) { saveState = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onBackToHome = {
                                        navController.navigate(ROUTE_STUDIO) {
                                            popUpTo(ROUTE_STUDIO) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        shareSheetState?.let { activeShare ->
            SocialShareBottomSheet(
                state = activeShare,
                onDismiss = viewModel::dismissShareSheet,
                onSaveToGallery = viewModel::saveExportToGallery,
                onShareLaunched = viewModel::postStatusMessage
            )
        }

        if (showSidebarSettingsDialog) {
            StudioSettingsDialog(
                userDisplayName = userDisplayName,
                cloudSyncState = cloudSyncState,
                onDismiss = { showSidebarSettingsDialog = false },
                onOpenCloudUpdates = {
                    viewModel.triggerCloudAutoUpdate(silent = false)
                },
                onOpenBatchQueue = {
                    navController.navigate(ROUTE_BATCH_QUEUE) { launchSingleTop = true }
                },
                onOpenWebStudio = {
                    navController.navigate(ROUTE_WEB_PORTAL) { launchSingleTop = true }
                },
                onSignOut = {
                    signOut(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onBeforeSignOut = { viewModel.prepareForSignOut() },
                        onSignOutComplete = onSignOutComplete
                    )
                }
            )
        }

        if (showSidebarHelpDialog) {
            StudioHelpDialog(onDismiss = { showSidebarHelpDialog = false })
        }
    }
}

@Composable
private fun V10StudioExpandedSidebar(
    currentRoute: String?,
    exportedCount: Int,
    batchQueueCount: Int,
    onDashboardClick: () -> Unit,
    onClipEditorClick: () -> Unit,
    onSubtitleStudioClick: () -> Unit,
    onAiAutoClipClick: () -> Unit,
    onExportStudioClick: () -> Unit,
    onMyProjectsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onHelpClick: () -> Unit,
    onBatchCloudClick: () -> Unit
) {
    Surface(
        color = CosmicSurface,
        border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.65f)),
        modifier = Modifier
            .width(204.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SidebarNavItem(
                label = stringResource(R.string.v10_nav_dashboard),
                icon = Icons.Filled.Home,
                selected = currentRoute == ROUTE_STUDIO,
                onClick = onDashboardClick,
                testTag = "nav_studio"
            )
            SidebarNavItem(
                label = stringResource(R.string.v10_nav_clip_editor),
                icon = Icons.Filled.ContentCut,
                selected = false,
                onClick = onClipEditorClick,
                testTag = "sidebar_clip_editor"
            )
            SidebarNavItem(
                label = stringResource(R.string.v10_nav_subtitle_studio),
                icon = Icons.Filled.Subtitles,
                selected = false,
                onClick = onSubtitleStudioClick,
                testTag = "sidebar_subtitle_studio"
            )
            SidebarNavItem(
                label = stringResource(R.string.v10_nav_ai_autoclip),
                icon = Icons.Filled.Memory,
                selected = false,
                onClick = onAiAutoClipClick,
                testTag = "sidebar_ai_autoclip"
            )
            SidebarNavItem(
                label = stringResource(R.string.v10_nav_export_studio),
                icon = Icons.Filled.Download,
                selected = currentRoute == ROUTE_EXPORTS,
                badgeCount = exportedCount,
                onClick = onExportStudioClick,
                testTag = "nav_exports"
            )
            SidebarNavItem(
                label = stringResource(R.string.v10_nav_my_projects),
                icon = Icons.Filled.Folder,
                selected = currentRoute == ROUTE_PROJECTS,
                onClick = onMyProjectsClick,
                testTag = "nav_clips"
            )
            SidebarNavItem(
                label = stringResource(R.string.v10_nav_settings),
                icon = Icons.Filled.Settings,
                selected = false,
                onClick = onSettingsClick,
                testTag = "sidebar_settings"
            )
            SidebarNavItem(
                label = stringResource(R.string.v10_nav_help),
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                selected = false,
                onClick = onHelpClick,
                testTag = "sidebar_help"
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(12.dp))

            // Glowing Cloud Batch & Studio Pro bottom card (functional replacement for promo card)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CosmicSurfaceElevated,
                border = BorderStroke(1.2.dp, NeonPurple.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onBatchCloudClick)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.RocketLaunch,
                        contentDescription = null,
                        tint = StudioGold,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "Cloud & Batch Studio",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = if (batchQueueCount > 0) "$batchQueueCount antrean aktif" else "Proses multi-video & Cloud AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioGold,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Buka Antrean",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF1E1300),
                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    badgeCount: Int = 0
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color.Transparent else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (selected) Modifier.background(ActionButtonGradient) else Modifier
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (badgeCount > 0) {
                    Badge { Text(badgeCount.toString()) }
                }
            }
        }
    }
}

@Composable
private fun AldiBottomBar(
    currentRoute: String?,
    exportedCount: Int,
    onSelectRoute: (String) -> Unit,
    onCenterClipClick: () -> Unit
) {
    val leftItems = topLevelDestinations.take(2)
    val rightItems = topLevelDestinations.drop(2)

    Surface(
        color = CosmicSurface,
        border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(74.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            leftItems.forEach { dest ->
                BottomNavItemView(
                    dest = dest,
                    selected = currentRoute == dest.route,
                    badgeCount = 0,
                    onClick = { onSelectRoute(dest.route) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Center glowing purple scissors quick-action button
            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(54.dp)
                    .shadow(10.dp, CircleShape, ambientColor = NeonPurple, spotColor = NeonMagenta)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(NeonPurple, FuturisticBlue, NeonMagenta)
                        )
                    )
                    .clickable(onClick = onCenterClipClick)
                    .testTag("nav_center_clip_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCut,
                    contentDescription = "Buat Klip AI",
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }

            rightItems.forEach { dest ->
                val badge = if (dest.route == ROUTE_EXPORTS) exportedCount else 0
                BottomNavItemView(
                    dest = dest,
                    selected = currentRoute == dest.route,
                    badgeCount = badge,
                    onClick = { onSelectRoute(dest.route) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItemView(
    dest: TopLevelDestination,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .testTag(dest.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge { Text(badgeCount.toString()) }
                }
            }
        ) {
            Icon(
                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                contentDescription = stringResource(dest.labelRes),
                tint = if (selected) FuturisticCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = stringResource(dest.labelRes),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
