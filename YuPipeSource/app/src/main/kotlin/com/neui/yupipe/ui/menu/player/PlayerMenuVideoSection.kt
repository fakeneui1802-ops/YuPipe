/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.menu.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neui.yupipe.R
import com.neui.yupipe.constants.VideoQuality
import com.neui.yupipe.constants.VideoQualityKey
import com.neui.yupipe.constants.YouTubeVideoEnabledKey
import com.neui.yupipe.playback.video.YouTubeVideoModeState
import com.neui.yupipe.playback.video.YouTubeVideoSessions
import com.neui.yupipe.ui.component.MenuSurfaceSection
import com.neui.yupipe.ui.component.YuPipePopupSheet
import com.neui.yupipe.ui.player.player_0.sett.SettingsMenuRow
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.yupipeClickable
import com.neui.yupipe.utils.rememberEnumPreference
import com.neui.yupipe.utils.rememberPreference

@Composable
internal fun PlayerMenuVideoSection(
    songId: String,
    modifier: Modifier = Modifier,
    onEnterFullscreen: () -> Unit = { YouTubeVideoModeState.enterFullscreen() },
) {
    val (youtubeVideoEnabled) = rememberPreference(YouTubeVideoEnabledKey, defaultValue = true)
    if (!youtubeVideoEnabled || !YouTubeVideoModeState.isOmvAvailable(songId)) return

    val (videoQuality, onVideoQualityChange) = rememberEnumPreference(VideoQualityKey, VideoQuality.AUTO)
    val context = LocalContext.current
    val autoCap = remember(context) { YouTubeVideoModeState.computeAutoCap(context) }
    var showQualitySheet by remember { mutableStateOf(false) }

    MenuSurfaceSection(modifier = modifier.padding(vertical = 6.dp)) {
        ListItem(
            headlineContent = { Text(text = stringResource(R.string.video_quality_title)) },
            leadingContent = {
                Icon(painter = painterResource(R.drawable.slow_motion_video), contentDescription = null)
            },
            trailingContent = {
                Text(
                    text = videoQualityLabel(videoQuality),
                    color = LocalYuPipeColors.current.textSecondary,
                    fontSize = 13.sp,
                )
            },
            modifier = Modifier.yupipeClickable(pressedScale = 0.98f) {
                showQualitySheet = true
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
    }

    VideoQualityPickerSheet(
        visible = showQualitySheet,
        selectedQuality = videoQuality,
        onSelect = { selected ->
            onVideoQualityChange(selected)
            YouTubeVideoSessions.showing?.setQuality(selected, autoCap)
            showQualitySheet = false
        },
        onDismiss = { showQualitySheet = false },
    )
}

@Composable
internal fun VideoQualityPickerSheet(
    visible: Boolean,
    selectedQuality: VideoQuality,
    onSelect: (VideoQuality) -> Unit,
    onDismiss: () -> Unit,
) {
    YuPipePopupSheet(
        visible = visible,
        onDismiss = onDismiss,
    ) {
        val colors = LocalYuPipeColors.current
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentedItemGap),
        ) {
            Text(
                text = stringResource(R.string.video_quality_title),
                color = colors.textPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            )
            val entries = VideoQuality.entries
            entries.forEachIndexed { index, quality ->
                SettingsMenuRow(
                    title = videoQualityLabel(quality),
                    subtitle = "",
                    iconResId = if (quality == selectedQuality) R.drawable.check else R.drawable.slow_motion_video,
                    onClick = { onSelect(quality) },
                    index = index,
                    count = entries.size,
                )
            }
        }
    }
}

@Composable
private fun videoQualityLabel(quality: VideoQuality): String = when (quality) {
    VideoQuality.AUTO -> stringResource(R.string.video_quality_auto)
    VideoQuality.Q_360P -> stringResource(R.string.video_quality_360p)
    VideoQuality.Q_480P -> stringResource(R.string.video_quality_480p)
    VideoQuality.Q_720P -> stringResource(R.string.video_quality_720p)
    VideoQuality.Q_1080P -> stringResource(R.string.video_quality_1080p)
}
