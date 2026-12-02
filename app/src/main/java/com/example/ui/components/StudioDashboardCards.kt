package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AspectRatioPreset
import com.example.domain.model.ClipSegment
import com.example.domain.model.ExportContainerFormat
import com.example.domain.model.TargetPlatform
import com.example.domain.model.UndoHistoryUiState
import com.example.media.LocalSceneHighlight
import com.example.ui.state.CloudSyncUiState
import com.example.ui.theme.ActionButtonGradient
import com.example.ui.theme.BannerHighlightGradient
import com.example.ui.theme.BrandNeonGradient
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldExportGradient
import com.example.ui.theme.FuturisticBlue
import com.example.ui.theme.FuturisticCyan
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioGoldContainer
import java.util.Locale
import kotlin.math.abs

@Composable
fun V10StudioTopHeader(
    undoState: UndoHistoryUiState,
    notificationCount: Int,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenProInfo: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isCompactPhone = maxWidth < 430.dp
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
                AldiLogoClapperboard(modifier = Modifier.size(if (isCompactPhone) 36.dp else 40.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ALDI ",
                            style = (if (isCompactPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge).copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "AI CLIPPER",
                            style = (if (isCompactPhone) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge).copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                brush = BrandNeonGradient
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = stringResource(R.string.v10_studio_subtitle),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = StudioGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (!isCompactPhone && (undoState.canUndo || undoState.canRedo)) {
                    GlobalUndoRedoControls(
                        undoState = undoState,
                        onUndo = onUndo,
                        onRedo = onRedo,
                        showActionLabel = false
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StudioGoldContainer,
                    border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenProInfo)
                        .minimumInteractiveComponentSize()
                        .testTag("v10_pro_edition_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (isCompactPhone) 7.dp else 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = stringResource(R.string.v10_pro_edition_badge),
                            tint = StudioGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isCompactPhone) "PRO" else stringResource(R.string.v10_pro_edition_badge),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = StudioGold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("v10_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (notificationCount > 0) {
                                Badge { Text(notificationCount.toString()) }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Antrean & Notifikasi",
                            tint = Color.White
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("v10_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.v10_nav_settings),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun V10WelcomeHeroBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, BrandNeonGradient),
        modifier = modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF1A237E),
                            Color(0xFF4A148C),
                            Color(0xFF0284C7)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            val isWideBanner = maxWidth >= 460.dp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0A0F28).copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AldiLogoClapperboard(modifier = Modifier.size(38.dp))
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${stringResource(R.string.v10_welcome_prefix)} ${stringResource(R.string.v10_welcome_brand)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.v10_welcome_tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isWideBanner) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(start = 10.dp)
                    ) {
                        Text(
                            text = "✦ ${stringResource(R.string.v10_welcome_cta_top)}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            ),
                            color = FuturisticCyan
                        )
                        Text(
                            text = stringResource(R.string.v10_welcome_cta_bottom),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun V10EmptyPreviewStage(
    onPickVideo: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF080C1C),
        border = BorderStroke(1.2.dp, CosmicOutline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("v10_empty_preview_stage")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .clickable(onClick = onPickVideo)
                    .testTag("preview_stage_pick_button")
            ) {
                // Cosmic twilight landscape gradient matching studio preview mockup
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1A1E4E),
                                Color(0xFF4338CA),
                                Color(0xFFF59E0B),
                                Color(0xFF1E1B4B)
                            )
                        )
                    )
                    // Sunburst glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFF7CC).copy(alpha = 0.92f),
                                Color(0xFFFBBF24).copy(alpha = 0.50f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.48f, h * 0.46f),
                            radius = w * 0.32f
                        ),
                        radius = w * 0.32f,
                        center = Offset(w * 0.48f, h * 0.46f)
                    )
                    // Distant mountain ridge
                    val ridgeBack = Path().apply {
                        moveTo(0f, h * 0.65f)
                        lineTo(w * 0.22f, h * 0.48f)
                        lineTo(w * 0.42f, h * 0.58f)
                        lineTo(w * 0.68f, h * 0.42f)
                        lineTo(w * 0.88f, h * 0.54f)
                        lineTo(w, h * 0.49f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(ridgeBack, color = Color(0xFF1E295E).copy(alpha = 0.85f))
                    // Foreground hill silhouette
                    val ridgeFront = Path().apply {
                        moveTo(0f, h * 0.72f)
                        lineTo(w * 0.32f, h * 0.64f)
                        lineTo(w * 0.62f, h * 0.76f)
                        lineTo(w * 0.85f, h * 0.62f)
                        lineTo(w, h * 0.68f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(ridgeFront, color = Color(0xFF0A0F29).copy(alpha = 0.95f))
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC070914),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "1080P",
                        style = MonoTimecodeStyle.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC070914),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "00:00 / 00:00",
                        style = MonoTimecodeStyle.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xBB0A0F24),
                        border = BorderStroke(1.6.dp, Color.White.copy(alpha = 0.88f)),
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Pilih video untuk diputar",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xC8070914),
                        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "Ketuk untuk Pilih Video Galeri",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Bottom transport scrub preview bar matching mockup
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CosmicSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Putar",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CosmicSurfaceElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.56f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(BrandNeonGradient)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Audio",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
                IconButton(
                    onClick = onPickVideo,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Fullscreen,
                        contentDescription = "Layar penuh",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Pengaturan",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun V10ImportVideoCard(
    onPickVideo: () -> Unit,
    onPickDocument: () -> Unit,
    onToggleLinkInput: () -> Unit,
    onPickYouTube: () -> Unit,
    onPickTikTok: () -> Unit,
    onPickInstagram: () -> Unit,
    onPickFacebook: () -> Unit,
    onPickX: () -> Unit,
    isLoadingVideo: Boolean,
    isLinkInputVisible: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.85f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = NeonPurple.copy(alpha = 0.25f),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.CloudUpload,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.v10_section_import),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Text(
                text = stringResource(R.string.v10_import_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isLoadingVideo, onClick = onPickVideo)
                        .testTag("pick_video_button")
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
                            if (isLoadingVideo) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Upload,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.v10_pick_video_btn),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onPickDocument,
                    enabled = !isLoadingVideo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.65f)),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("pick_video_document_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = "Pilih dari Folder",
                        tint = FuturisticCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = onToggleLinkInput,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (isLinkInputVisible) FuturisticCyan else CosmicOutline
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isLinkInputVisible) FuturisticCyan.copy(alpha = 0.14f) else CosmicSurfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("toggle_social_link_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.v10_paste_link_btn),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }

            // 5 Platform Quick-Select Icon Badges (YouTube, TikTok, Instagram, Facebook, X)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SocialPlatformQuickIcon(
                    label = "YT",
                    contentDesc = stringResource(R.string.home_source_youtube),
                    bgGradient = listOf(Color(0xFFEF4444), Color(0xFFB91C1C)),
                    icon = Icons.Filled.PlayArrow,
                    testTag = "source_card_youtube",
                    onClick = onPickYouTube
                )
                SocialPlatformQuickIcon(
                    label = "TT",
                    contentDesc = stringResource(R.string.home_source_tiktok),
                    bgGradient = listOf(Color(0xFF0F172A), Color(0xFF1E293B)),
                    borderColor = FuturisticCyan,
                    icon = Icons.Filled.MusicNote,
                    testTag = "source_tab_link",
                    onClick = onPickTikTok
                )
                SocialPlatformQuickIcon(
                    label = "IG",
                    contentDesc = stringResource(R.string.home_source_instagram),
                    bgGradient = listOf(NeonPurple, NeonMagenta, StudioAmber),
                    icon = null,
                    testTag = "source_card_instagram",
                    onClick = onPickInstagram
                )
                SocialPlatformQuickIcon(
                    label = "f",
                    contentDesc = stringResource(R.string.home_source_facebook),
                    bgGradient = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8)),
                    icon = null,
                    testTag = "source_card_facebook",
                    onClick = onPickFacebook
                )
                SocialPlatformQuickIcon(
                    label = "𝕏",
                    contentDesc = stringResource(R.string.home_source_x),
                    bgGradient = listOf(Color(0xFF111827), Color(0xFF334155)),
                    borderColor = CosmicOutline,
                    icon = null,
                    testTag = "source_card_x",
                    onClick = onPickX
                )
            }
        }
    }
}

@Composable
private fun SocialPlatformQuickIcon(
    label: String,
    contentDesc: String,
    bgGradient: List<Color>,
    icon: ImageVector?,
    testTag: String,
    borderColor: Color = Color.White.copy(alpha = 0.25f),
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(bgGradient)),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDesc,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun V10ClipEditorCard(
    hasVideo: Boolean,
    thumbnails: List<Bitmap>,
    isLoadingThumbnails: Boolean,
    totalDurationMs: Long,
    trimStartMs: Long,
    trimEndMs: Long,
    playheadPositionMs: Long,
    isSuggestingTimestamps: Boolean,
    suggestedHighlights: List<ClipSegment>,
    onRangeChanged: (Long, Long) -> Unit,
    onSeekPreview: (Long) -> Unit,
    onSetStartToPlayhead: () -> Unit,
    onSetEndToPlayhead: () -> Unit,
    onPreviewClip: () -> Unit,
    onDeleteClip: () -> Unit,
    onOpenFullEditor: () -> Unit,
    onSuggestTimestamps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeTotalMs = totalDurationMs.coerceAtLeast(1_500L)
    val clampedStart = trimStartMs.coerceIn(0L, (safeTotalMs - 1_000L).coerceAtLeast(0L))
    val clampedEnd = trimEndMs.coerceIn((clampedStart + 1_000L).coerceAtMost(safeTotalMs), safeTotalMs)
    var lastReportedStart by remember { mutableLongStateOf(clampedStart) }
    var lastReportedEnd by remember { mutableLongStateOf(clampedEnd) }
    var showFineTune by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.85f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("clip_timestamp_range_selector")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCut,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.v10_section_clip_editor),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NeonPurple.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = if (hasVideo) {
                                "${formatTimecode(clampedStart)} – ${formatTimecode(clampedEnd)}"
                            } else {
                                "00:05 – 00:15"
                            },
                            style = MonoTimecodeStyle.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("clip_range_duration_label")
                        )
                    }

                    TextButton(
                        onClick = onOpenFullEditor,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_full_editor_button")
                    ) {
                        Text(
                            text = "Studio Pro",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = FuturisticCyan
                        )
                    }
                }
            }

            // Second markers ruler (0s .. duration)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 46.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val totalSec = (safeTotalMs / 1000L).coerceAtLeast(30L)
                listOf(
                    "0s",
                    "${totalSec / 6}s",
                    "${totalSec / 2}s",
                    "${totalSec}s"
                ).forEach { tick ->
                    Text(
                        text = tick,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Play button + Filmstrip timeline bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CosmicSurfaceElevated,
                    border = BorderStroke(1.2.dp, NeonPurple.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onPreviewClip)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Putar klip terpilih",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    if (hasVideo) {
                        FilmstripTimelineBar(
                            thumbnails = thumbnails,
                            totalDurationMs = safeTotalMs,
                            startMs = clampedStart,
                            endMs = clampedEnd,
                            isLoading = isLoadingThumbnails,
                            modifier = Modifier.fillMaxSize()
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val playheadFrac = (playheadPositionMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f)
                            val x = size.width * playheadFrac
                            drawLine(
                                color = Color.White,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CosmicSurfaceElevated,
                            border = BorderStroke(1.5.dp, NeonPurple.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Pilih video untuk mengedit timeline pemotongan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (hasVideo) {
                RangeSlider(
                    value = clampedStart.toFloat()..clampedEnd.toFloat(),
                    onValueChange = { range ->
                        val rawStart = range.start.toLong().coerceIn(0L, (safeTotalMs - 1_000L).coerceAtLeast(0L))
                        val rawEnd = range.endInclusive.toLong().coerceIn(
                            (rawStart + 1_000L).coerceAtMost(safeTotalMs),
                            safeTotalMs
                        )
                        val startMoved = abs(rawStart - lastReportedStart) >= abs(rawEnd - lastReportedEnd)
                        lastReportedStart = rawStart
                        lastReportedEnd = rawEnd
                        onRangeChanged(rawStart, rawEnd)
                        onSeekPreview(if (startMoved) rawStart else rawEnd)
                    },
                    valueRange = 0f..safeTotalMs.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = FuturisticCyan,
                        activeTrackColor = NeonPurple,
                        inactiveTrackColor = CosmicOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_clip_range_slider")
                )
            }

            // 4 Mockup Action Buttons (Set Awal, Set Akhir, Preview, Hapus Klip)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val singleRow = maxWidth >= 420.dp
                if (singleRow) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ClipEditorPillButton(
                            label = stringResource(R.string.v10_set_start),
                            icon = Icons.Filled.Flag,
                            tint = Color(0xFFF59E0B),
                            onClick = onSetStartToPlayhead,
                            testTag = "start_snap_button",
                            modifier = Modifier.weight(1f)
                        )
                        ClipEditorPillButton(
                            label = stringResource(R.string.v10_set_end),
                            icon = Icons.Filled.Flag,
                            tint = FuturisticCyan,
                            onClick = onSetEndToPlayhead,
                            testTag = "end_snap_button",
                            modifier = Modifier.weight(1f)
                        )
                        ClipEditorPillButton(
                            label = stringResource(R.string.v10_preview_clip),
                            icon = Icons.Filled.RemoveRedEye,
                            tint = FuturisticCyan,
                            onClick = onPreviewClip,
                            testTag = "preview_clip_range_button",
                            modifier = Modifier.weight(1f)
                        )
                        ClipEditorDeleteButton(
                            label = stringResource(R.string.v10_delete_clip),
                            onClick = onDeleteClip,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClipEditorPillButton(
                                label = stringResource(R.string.v10_set_start),
                                icon = Icons.Filled.Flag,
                                tint = Color(0xFFF59E0B),
                                onClick = onSetStartToPlayhead,
                                testTag = "start_snap_button",
                                modifier = Modifier.weight(1f)
                            )
                            ClipEditorPillButton(
                                label = stringResource(R.string.v10_set_end),
                                icon = Icons.Filled.Flag,
                                tint = FuturisticCyan,
                                onClick = onSetEndToPlayhead,
                                testTag = "end_snap_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClipEditorPillButton(
                                label = stringResource(R.string.v10_preview_clip),
                                icon = Icons.Filled.RemoveRedEye,
                                tint = FuturisticCyan,
                                onClick = onPreviewClip,
                                testTag = "preview_clip_range_button",
                                modifier = Modifier.weight(1f)
                            )
                            ClipEditorDeleteButton(
                                label = stringResource(R.string.v10_delete_clip),
                                onClick = onDeleteClip,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (hasVideo) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { showFineTune = !showFineTune },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = if (showFineTune) "Sembunyikan Presisi 0.5d" else "Atur Presisi (-0.5d / +0.5d)",
                            style = MaterialTheme.typography.labelMedium,
                            color = FuturisticCyan
                        )
                    }

                    TextButton(
                        onClick = onSuggestTimestamps,
                        enabled = !isSuggestingTimestamps,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("suggest_timestamps_button")
                    ) {
                        if (isSuggestingTimestamps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = FuturisticCyan
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = FuturisticCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = "Saran Timestamp AI",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = FuturisticCyan
                        )
                    }
                }

                AnimatedVisibility(visible = showFineTune) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val next = (clampedStart - 500L).coerceAtLeast(0L)
                                onRangeChanged(next, clampedEnd)
                                onSeekPreview(next)
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("start_minus_button")
                        ) { Text("Awal -0.5d", style = MaterialTheme.typography.labelSmall) }

                        OutlinedButton(
                            onClick = {
                                val next = (clampedStart + 500L).coerceAtMost((clampedEnd - 1_000L).coerceAtLeast(0L))
                                onRangeChanged(next, clampedEnd)
                                onSeekPreview(next)
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("start_plus_button")
                        ) { Text("Awal +0.5d", style = MaterialTheme.typography.labelSmall) }

                        OutlinedButton(
                            onClick = {
                                val next = (clampedEnd - 500L).coerceAtLeast((clampedStart + 1_000L).coerceAtMost(safeTotalMs))
                                onRangeChanged(clampedStart, next)
                                onSeekPreview(next)
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("end_minus_button")
                        ) { Text("Akhir -0.5d", style = MaterialTheme.typography.labelSmall) }

                        OutlinedButton(
                            onClick = {
                                val next = (clampedEnd + 500L).coerceAtMost(safeTotalMs)
                                onRangeChanged(clampedStart, next)
                                onSeekPreview(next)
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("end_plus_button")
                        ) { Text("Akhir +0.5d", style = MaterialTheme.typography.labelSmall) }
                    }
                }

                if (suggestedHighlights.isNotEmpty()) {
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
                                    onRangeChanged(clip.startMs, clip.endMs)
                                    onSeekPreview(clip.startMs)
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
        }
    }
}

@Composable
private fun ClipEditorPillButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CosmicOutline),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = CosmicSurfaceElevated),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        modifier = modifier
            .height(42.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ClipEditorDeleteButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF450A0A).copy(alpha = 0.85f)),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        modifier = modifier
            .height(42.dp)
            .testTag("clear_clip_button")
    ) {
        Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = null,
            tint = Color(0xFFFCA5A5),
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFFFEE2E2),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun V10SubtitleStudioCard(
    onAddSubtitleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Subtitles,
                    contentDescription = null,
                    tint = NeonPurple,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.v10_section_subtitle_studio),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Text(
                text = stringResource(R.string.v10_subtitle_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onAddSubtitleClick)
                    .testTag("studio_add_subtitle_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ActionButtonGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.v10_add_subtitle_cta),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Stylized subtitle preview box matching mockup
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0A0F20),
                border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onAddSubtitleClick)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF1A223D), Color(0xFF0B0F1E))
                            )
                        )
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xC8050711)
                    ) {
                        Text(
                            text = stringResource(R.string.v10_sample_subtitle),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = StudioGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun V10AiAutoClipCard(
    hasVideo: Boolean,
    isAnalyzing: Boolean,
    focusTopic: String,
    isFindingLocalHighlights: Boolean,
    localHighlightStatus: String,
    localSceneHighlights: List<LocalSceneHighlight>,
    selectedLocalHighlightIndex: Int?,
    onFocusTopicChanged: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onFindLocalHighlights: () -> Unit,
    onClearLocalHighlights: () -> Unit,
    onSelectLocalHighlight: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showLocalBeta by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_local_autoclip_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Memory,
                            contentDescription = null,
                            tint = FuturisticCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.v10_section_ai_autoclip),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Text(
                        text = stringResource(R.string.v10_ai_autoclip_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isAnalyzing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Menganalisis…",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                } else {
                                    Text(
                                        text = stringResource(R.string.v10_use_ai_cta),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                AiRobotMascot(modifier = Modifier.size(92.dp))
            }

            if (hasVideo) {
                OutlinedTextField(
                    value = focusTopic,
                    onValueChange = onFocusTopicChanged,
                    label = { Text(stringResource(R.string.studio_focus_topic_label)) },
                    placeholder = { Text(stringResource(R.string.studio_focus_topic_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("focus_topic_input")
                )

                TextButton(
                    onClick = { showLocalBeta = !showLocalBeta },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = if (showLocalBeta) {
                            "Sembunyikan Mode Lokal Beta"
                        } else {
                            "✦ Mode Lokal Beta: Pindai Perubahan Adegan"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = FuturisticCyan
                    )
                }

                AnimatedVisibility(visible = showLocalBeta || localSceneHighlights.isNotEmpty() || isFindingLocalHighlights) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onFindLocalHighlights,
                                enabled = !isFindingLocalHighlights,
                                border = BorderStroke(1.dp, FuturisticCyan.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("studio_local_autoclip_find_button")
                            ) {
                                if (isFindingLocalHighlights) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        strokeWidth = 2.dp,
                                        color = FuturisticCyan
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Menganalisis…", color = FuturisticCyan, maxLines = 1)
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
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("studio_local_autoclip_clear_button")
                            ) {
                                Text("Hapus hasil", color = Color.White, maxLines = 1)
                            }
                        }
                        Text(
                            text = localHighlightStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = FuturisticCyan,
                            modifier = Modifier.testTag("studio_local_autoclip_status")
                        )
                        localSceneHighlights.forEachIndexed { index, item ->
                            val isSelected = selectedLocalHighlightIndex == index
                            val startSec = String.format(Locale.US, "%.1f", item.startMs / 1000.0)
                            val endSec = String.format(Locale.US, "%.1f", item.endMs / 1000.0)
                            OutlinedButton(
                                onClick = { onSelectLocalHighlight(index) },
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) NeonPurple else CosmicOutline
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) NeonPurple.copy(alpha = 0.22f) else CosmicSurfaceElevated
                                ),
                                shape = RoundedCornerShape(10.dp),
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
    }
}

@Composable
fun V10ExportStudioCard(
    hasVideo: Boolean,
    isExporting: Boolean,
    selectedFormat: ExportContainerFormat,
    selectedAspectRatio: AspectRatioPreset,
    selectedPlatform: TargetPlatform,
    includeWatermark: Boolean,
    onExportVideo: () -> Unit,
    onEnqueueExport: () -> Unit,
    onFormatSelected: (ExportContainerFormat) -> Unit,
    onRatioSelected: (AspectRatioPreset) -> Unit,
    onPlatformSelected: (TargetPlatform) -> Unit,
    onWatermarkChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAdvancedExport by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, StudioEmerald.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = null,
                    tint = FuturisticCyan,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.v10_section_export_studio),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Text(
                text = stringResource(R.string.v10_export_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !isExporting, onClick = onExportVideo)
                    .testTag("export_manual_range_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EmeraldExportGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF052E16)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                tint = Color(0xFF042615),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.v10_export_video_cta),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF042615)
                        )
                    }
                }
            }

            // Interactive Format & Ratio quick selector matching:
            // "Format: WebM / MP4 | Rasio: 9:16, 16:9, 1:1"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExportContainerFormat.entries.forEach { fmt ->
                    val selected = fmt == selectedFormat
                    FilterChip(
                        selected = selected,
                        onClick = { onFormatSelected(fmt) },
                        label = {
                            Text(
                                text = fmt.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudioEmerald.copy(alpha = 0.25f),
                            selectedLabelColor = StudioEmerald
                        ),
                        modifier = Modifier.testTag("studio_format_chip_${fmt.name.lowercase()}")
                    )
                }

                Text(
                    text = "|",
                    color = CosmicOutline,
                    style = MaterialTheme.typography.labelMedium
                )

                listOf(
                    AspectRatioPreset.VERTICAL_9_16,
                    AspectRatioPreset.LANDSCAPE_16_9,
                    AspectRatioPreset.SQUARE_1_1
                ).forEach { ratio ->
                    val selected = ratio == selectedAspectRatio
                    FilterChip(
                        selected = selected,
                        onClick = { onRatioSelected(ratio) },
                        label = {
                            Text(
                                text = ratio.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FuturisticCyan.copy(alpha = 0.22f),
                            selectedLabelColor = FuturisticCyan
                        ),
                        modifier = Modifier.testTag("studio_ratio_chip_${ratio.label.replace(':', '_')}")
                    )
                }
            }

            if (hasVideo) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { showAdvancedExport = !showAdvancedExport },
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = FuturisticCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (showAdvancedExport) "Tutup Opsi Platform & Watermark" else "Platform & Watermark",
                            style = MaterialTheme.typography.labelSmall,
                            color = FuturisticCyan
                        )
                    }

                    TextButton(
                        onClick = onEnqueueExport,
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("studio_enqueue_manual_clip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QueuePlayNext,
                            contentDescription = null,
                            tint = StudioEmerald,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Antrekan",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = StudioEmerald
                        )
                    }
                }

                AnimatedVisibility(visible = showAdvancedExport) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TargetPlatform.entries.forEach { platform ->
                                FilterChip(
                                    selected = platform == selectedPlatform,
                                    onClick = { onPlatformSelected(platform) },
                                    label = { Text(platform.displayName, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !includeWatermark,
                                onClick = { onWatermarkChanged(false) },
                                label = { Text(stringResource(R.string.watermark_none_label)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_watermark_none_chip")
                            )
                            FilterChip(
                                selected = includeWatermark,
                                onClick = { onWatermarkChanged(true) },
                                label = { Text(stringResource(R.string.watermark_brand_label)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_watermark_brand_chip")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun V10FeaturesChecklistCard(modifier: Modifier = Modifier) {
    val features = listOf(
        "AI Auto Clip & Smart Cut",
        "Subtitle Professional",
        "Multi Format Export",
        "Rasio 9:16 / 16:9 / 1:1",
        "Cepat & Siap Pakai"
    )
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.85f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = StudioGold,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = stringResource(R.string.v10_features_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            features.forEach { feat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = StudioEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = feat,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

@Composable
fun V10StatusFooterStrip(
    onOpenExports: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CosmicSurface,
        border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = StudioEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.v10_footer_ready),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StudioEmerald
                    )
                    Text(
                        text = stringResource(R.string.v10_footer_center),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = NeonPurple.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, NeonPurple),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenExports)
                    .minimumInteractiveComponentSize()
            ) {
                Text(
                    text = "Galeri Ekspor",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun StudioSettingsDialog(
    userDisplayName: String?,
    cloudSyncState: CloudSyncUiState,
    onDismiss: () -> Unit,
    onOpenCloudUpdates: () -> Unit,
    onOpenBatchQueue: () -> Unit,
    onOpenWebStudio: () -> Unit,
    onSignOut: () -> Unit
) {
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
                Icon(Icons.Filled.Settings, contentDescription = null, tint = FuturisticCyan)
                Text(
                    text = "Pengaturan Studio V10",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (userDisplayName != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CosmicSurfaceElevated,
                        border = BorderStroke(1.dp, CosmicOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = FuturisticCyan)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(userDisplayName, style = MaterialTheme.typography.labelLarge, color = Color.White)
                                val syncLabel = when (cloudSyncState) {
                                    is CloudSyncUiState.Synced -> "Cloud Firestore Aktif • ${cloudSyncState.cloudProjectsCount} proyek"
                                    is CloudSyncUiState.Loading -> "Menyinkronkan Cloud Firestore…"
                                    is CloudSyncUiState.Error -> cloudSyncState.message
                                }
                                Text(syncLabel, style = MaterialTheme.typography.labelSmall, color = StudioEmerald)
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenCloudUpdates()
                    },
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.CloudSync, contentDescription = null, tint = FuturisticCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pembaruan Cloud & Katalog", color = Color.White)
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenBatchQueue()
                    },
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.RocketLaunch, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Antrean Batch & Cloud AI", color = Color.White)
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenWebStudio()
                    },
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Public, contentDescription = null, tint = FuturisticCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.home_open_web_studio), color = Color.White)
                }

                if (userDisplayName != null) {
                    TextButton(
                        onClick = {
                            onDismiss()
                            onSignOut()
                        },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = NeonMagenta)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.account_sign_out), color = NeonMagenta)
                    }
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

@Composable
fun ProEditionCapabilitiesDialog(
    onDismiss: () -> Unit,
    onOpenBatchQueue: () -> Unit
) {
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
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = StudioGold)
                Text(
                    text = "ALDI AI CLIPPER • V10 FULL PRO",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Semua modul editing profesional aktif di studio Anda:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(
                    "AI Auto Clip dengan Gemini 3.8 Flash & Deteksi Adegan Lokal",
                    "Subtitle Studio Multi-Baris + Ekspor File .SRT",
                    "Render Video MP4 & WebM (Codec VP9) di Perangkat",
                    "Antrean Batch Cloud & Sinkronisasi Cloud Firestore",
                    "Rasio 9:16, 4:5, 16:9, dan 1:1 Siap Media Sosial"
                ).forEach { line ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StudioEmerald, modifier = Modifier.size(16.dp))
                        Text(line, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onDismiss()
                onOpenBatchQueue()
            }) {
                Text("Buka Antrean Batch", color = FuturisticCyan)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = StudioGold)
            }
        }
    )
}

@Composable
fun StudioHelpDialog(onDismiss: () -> Unit) {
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
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = FuturisticCyan)
                Text(
                    text = "Panduan Cepat Studio V10",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "1. Import Video: Pilih file MP4 dari galeri HP atau tempel link YouTube, TikTok, IG, Facebook, dan X.",
                    "2. Clip Editor: Geser handle timeline atau gunakan Set Awal & Set Akhir sesuai posisi pemutar.",
                    "3. Subtitle Studio: Ketuk + Tambah Subtitle untuk mengedit banyak baris, warna, posisi, dan ekspor .SRT.",
                    "4. AI Auto Clip: Gunakan AI untuk menemukan momen terbaik beserta hook 3 detik dan caption.",
                    "5. Export Studio: Pilih format MP4 atau WebM VP9 dan rasio 9:16, 16:9, atau 1:1 lalu simpan ke Galeri."
                ).forEach { step ->
                    Text(step, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.92f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Mengerti", color = FuturisticCyan)
            }
        }
    )
}
