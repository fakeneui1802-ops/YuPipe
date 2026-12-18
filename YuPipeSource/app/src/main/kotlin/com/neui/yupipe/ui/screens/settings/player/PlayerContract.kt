/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.settings.player

import androidx.compose.runtime.Immutable
import com.neui.yupipe.constants.AudioNormalizationKey
import com.neui.yupipe.constants.AudioQuality
import com.neui.yupipe.constants.AudioQualityKey
import com.neui.yupipe.constants.AutoSkipNextOnErrorKey
import com.neui.yupipe.constants.AutoStartOnBluetoothKey
import com.neui.yupipe.constants.AutomixEnabledKey
import com.neui.yupipe.constants.AutomixTransitionDuration
import com.neui.yupipe.constants.AutomixTransitionDurationKey
import com.neui.yupipe.constants.CrossfadeDurationKey
import com.neui.yupipe.constants.CrossfadeEnabledKey
import com.neui.yupipe.constants.CrossfadeGaplessKey
import com.neui.yupipe.constants.DownloadLocationUriKey
import com.neui.yupipe.constants.EnableLosslessKey
import com.neui.yupipe.constants.FlacDownloadQualityKey
import com.neui.yupipe.constants.FlacQuality
import com.neui.yupipe.constants.FlacStreamingQualityKey
import com.neui.yupipe.constants.LowDataModeKey
import com.neui.yupipe.constants.MemoryCacheToggleKey
import com.neui.yupipe.constants.PauseOnDeviceMuteKey
import com.neui.yupipe.constants.PlaybackSource
import com.neui.yupipe.constants.PlaybackSourceKey
import com.neui.yupipe.constants.QobuzAppIdKey
import com.neui.yupipe.constants.QobuzAppSecretKey
import com.neui.yupipe.constants.QobuzConnectedEmailKey
import com.neui.yupipe.constants.QobuzUserAuthTokenKey
import com.neui.yupipe.constants.AutoPlayVideoModeKey
import com.neui.yupipe.constants.SkipSilenceKey
import com.neui.yupipe.constants.StopMusicOnTaskClearKey
import com.neui.yupipe.constants.TransitionMode
import com.neui.yupipe.constants.VideoKeepScreenOnKey
import com.neui.yupipe.constants.VideoQuality
import com.neui.yupipe.constants.VideoQualityKey
import com.neui.yupipe.constants.WakelockKey
import com.neui.yupipe.constants.YouTubeVideoEnabledKey
import com.neui.yupipe.viewmodels.QobuzLoginError

internal object PlayerContract {
    val PlaybackSource = PlaybackSourceKey
    val FlacStreamingQuality = FlacStreamingQualityKey
    val FlacDownloadQuality = FlacDownloadQualityKey
    val AudioQuality = AudioQualityKey
    val LowDataMode = LowDataModeKey
    val SkipSilence = SkipSilenceKey
    val AudioNormalization = AudioNormalizationKey
    val AutoSkipNextOnError = AutoSkipNextOnErrorKey
    val PauseOnDeviceMute = PauseOnDeviceMuteKey
    val AutoStartOnBluetooth = AutoStartOnBluetoothKey
    val StopMusicOnTaskClear = StopMusicOnTaskClearKey
    val Wakelock = WakelockKey
    val CrossfadeEnabled = CrossfadeEnabledKey
    val CrossfadeDuration = CrossfadeDurationKey
    val CrossfadeGapless = CrossfadeGaplessKey
    val AutomixEnabled = AutomixEnabledKey
    val AutomixTransitionDuration = AutomixTransitionDurationKey
    val EnableLossless = EnableLosslessKey
    val MemoryCacheToggle = MemoryCacheToggleKey
    val DownloadLocationUri = DownloadLocationUriKey
    val QobuzAppId = QobuzAppIdKey
    val QobuzAppSecret = QobuzAppSecretKey
    val QobuzUserAuthToken = QobuzUserAuthTokenKey
    val QobuzConnectedEmail = QobuzConnectedEmailKey
}

@Immutable
data class PlayerSettingsUiState(
    val playbackSource: PlaybackSource = PlaybackSource.YT_MUSIC,
    val flacStreamingQuality: FlacQuality = FlacQuality.CD,
    val flacDownloadQuality: FlacQuality = FlacQuality.HI_RES,
    val audioQuality: AudioQuality = AudioQuality.AUTO,
    val lowDataMode: Boolean = true,
    val skipSilence: Boolean = false,
    val audioNormalization: Boolean = true,
    val autoSkipNextOnError: Boolean = false,
    val pauseOnDeviceMute: Boolean = false,
    val autoStartOnBluetooth: Boolean = false,
    val stopMusicOnTaskClear: Boolean = false,
    val wakelockEnabled: Boolean = false,
    val crossfadeEnabled: Boolean = false,
    val crossfadeDurationSeconds: Float = 5f,
    val crossfadeGapless: Boolean = true,
    val automixEnabled: Boolean = false,
    val automixTransitionDuration: AutomixTransitionDuration = AutomixTransitionDuration.AUTO,
    val transitionMode: TransitionMode = TransitionMode.OFF,
    val memoryCacheToggle: Boolean = false,
    val downloadLocationUri: String = "",
    val flacFolderPath: String? = null,
    val qobuzAppId: String = "",
    val qobuzAppSecret: String = "",
    val qobuzUserAuthToken: String = "",
    val qobuzConnectedEmail: String = "",
    val qobuzLoginLoading: Boolean = false,
    val qobuzLoginError: QobuzLoginError? = null,
    val youtubeVideoEnabled: Boolean = true,
    val videoQuality: VideoQuality = VideoQuality.AUTO,
    val autoPlayVideoMode: Boolean = false,
    val videoKeepScreenOn: Boolean = true,
)

@Immutable
data class PlayerSettingsUiActions(
    val onNavigateUp: () -> Unit = {},
    val onNavigateHome: () -> Unit = {},
    val onPlaybackSourceChange: (PlaybackSource) -> Unit = {},
    val onEnableLosslessChange: (Boolean) -> Unit = {},
    val onFlacStreamingQualityChange: (FlacQuality) -> Unit = {},
    val onFlacDownloadQualityChange: (FlacQuality) -> Unit = {},
    val onAudioQualityChange: (AudioQuality) -> Unit = {},
    val onLowDataModeChange: (Boolean) -> Unit = {},
    val onSkipSilenceChange: (Boolean) -> Unit = {},
    val onAudioNormalizationChange: (Boolean) -> Unit = {},
    val onAutoSkipNextOnErrorChange: (Boolean) -> Unit = {},
    val onPauseOnDeviceMuteChange: (Boolean) -> Unit = {},
    val onAutoStartOnBluetoothChange: (Boolean) -> Unit = {},
    val onStopMusicOnTaskClearChange: (Boolean) -> Unit = {},
    val onWakelockChange: (Boolean) -> Unit = {},
    val onCrossfadeEnabledChange: (Boolean) -> Unit = {},
    val onCrossfadeDurationSecondsChange: (Float) -> Unit = {},
    val onCrossfadeGaplessChange: (Boolean) -> Unit = {},
    val onAutomixEnabledChange: (Boolean) -> Unit = {},
    val onAutomixTransitionDurationChange: (AutomixTransitionDuration) -> Unit = {},
    val onMemoryCacheToggleChange: (Boolean) -> Unit = {},
    val onSelectFlacDownloadFolder: () -> Unit = {},
    val onQobuzAppIdChange: (String) -> Unit = {},
    val onQobuzAppSecretChange: (String) -> Unit = {},
    val onQobuzUserAuthTokenChange: (String) -> Unit = {},
    val onQobuzConnect: (String, String) -> Unit = { _, _ -> },
    val onQobuzDisconnect: () -> Unit = {},
    val onQobuzLoginErrorClear: () -> Unit = {},
    val onEqualizerClick: () -> Unit = {},
    val onAudioQualitySourcesClick: () -> Unit = {},
    val onTransitionsClick: () -> Unit = {},
    val onYoutubeVideoEnabledChange: (Boolean) -> Unit = {},
    val onVideoQualityChange: (VideoQuality) -> Unit = {},
    val onAutoPlayVideoModeChange: (Boolean) -> Unit = {},
    val onVideoKeepScreenOnChange: (Boolean) -> Unit = {},
)

typealias PlayerSettingsActions = PlayerSettingsUiActions
