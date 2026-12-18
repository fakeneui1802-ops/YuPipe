/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.screens.settings.player

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.neui.yupipe.R
import com.neui.yupipe.constants.VideoQuality
import com.neui.yupipe.ui.component.EnumListPreference
import com.neui.yupipe.ui.component.PreferenceGroup
import com.neui.yupipe.ui.component.SwitchPreference

@Composable
internal fun PlayerVideoSection(
    state: PlayerSettingsUiState,
    actions: PlayerSettingsUiActions,
    modifier: Modifier = Modifier,
) {
    PreferenceGroup(
        title = stringResource(R.string.video_player_section),
        modifier = modifier,
    ) {
        item {
            SwitchPreference(
                title = { Text(stringResource(R.string.video_player_enable)) },
                description = stringResource(R.string.video_player_enable_desc),
                icon = { Icon(painterResource(R.drawable.ic_video_play), null) },
                checked = state.youtubeVideoEnabled,
                onCheckedChange = actions.onYoutubeVideoEnabledChange,
            )
        }
        item(visible = state.youtubeVideoEnabled) {
            EnumListPreference(
                title = { Text(stringResource(R.string.video_quality)) },
                icon = { Icon(painterResource(R.drawable.slow_motion_video), null) },
                selectedValue = state.videoQuality,
                onValueSelected = actions.onVideoQualityChange,
                valueText = { quality ->
                    when (quality) {
                        VideoQuality.AUTO -> stringResource(R.string.video_quality_auto)
                        VideoQuality.Q_360P -> stringResource(R.string.video_quality_360p)
                        VideoQuality.Q_480P -> stringResource(R.string.video_quality_480p)
                        VideoQuality.Q_720P -> stringResource(R.string.video_quality_720p)
                        VideoQuality.Q_1080P -> stringResource(R.string.video_quality_1080p)
                    }
                },
            )
        }
        item(visible = state.youtubeVideoEnabled) {
            SwitchPreference(
                title = { Text(stringResource(R.string.video_auto_start)) },
                description = stringResource(R.string.video_auto_start_desc),
                icon = { Icon(painterResource(R.drawable.play), null) },
                checked = state.autoPlayVideoMode,
                onCheckedChange = actions.onAutoPlayVideoModeChange,
            )
        }
        item(visible = state.youtubeVideoEnabled) {
            SwitchPreference(
                title = { Text(stringResource(R.string.video_keep_screen_on)) },
                description = stringResource(R.string.video_keep_screen_on_desc),
                icon = { Icon(painterResource(R.drawable.lock), null) },
                checked = state.videoKeepScreenOn,
                onCheckedChange = actions.onVideoKeepScreenOnChange,
            )
        }
    }
}
