/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.neui.yupipe.ui.screens.settings.player

import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.neui.yupipe.LocalPlayerAwareWindowInsets
import com.neui.yupipe.R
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
import com.neui.yupipe.constants.TransitionMode
import com.neui.yupipe.constants.TransitionModeKey
import com.neui.yupipe.constants.QobuzAppIdKey
import com.neui.yupipe.constants.QobuzAppSecretKey
import com.neui.yupipe.constants.QobuzUserAuthTokenKey
import com.neui.yupipe.constants.AutoPlayVideoModeKey
import com.neui.yupipe.constants.SkipSilenceKey
import com.neui.yupipe.constants.StopMusicOnTaskClearKey
import com.neui.yupipe.constants.VideoKeepScreenOnKey
import com.neui.yupipe.constants.VideoQuality
import com.neui.yupipe.constants.VideoQualityKey
import com.neui.yupipe.constants.WakelockKey
import com.neui.yupipe.constants.YouTubeVideoEnabledKey
import com.neui.yupipe.sponsorblock.normalizeSponsorBlockApiUrl
import com.neui.yupipe.ui.component.TextFieldDialog
import com.neui.yupipe.ui.screens.settings.components.YuPipeSettingsScaffold
import com.neui.yupipe.ui.theme.TestThemeWrapper
import com.neui.yupipe.ui.theme.ThemePreviews
import com.neui.yupipe.ui.utils.backToMain
import com.neui.yupipe.utils.rememberEnumPreference
import com.neui.yupipe.utils.rememberPreference
import com.neui.yupipe.sponsorblock.SponsorBlockCategoryUiModel
import com.neui.yupipe.sponsorblock.SponsorBlockSettingsScreenState
import com.neui.yupipe.sponsorblock.SponsorBlockSettingsViewModel
import com.neui.yupipe.viewmodels.QobuzAccountViewModel

@Composable
fun PlayerSettings(navController: NavController) {
    val context = LocalContext.current

    val (playbackSource, onPlaybackSourceChange) = rememberEnumPreference(
        PlaybackSourceKey,
        defaultValue = PlaybackSource.YT_MUSIC,
    )
    val (flacStreamingQuality, onFlacStreamingQualityChange) = rememberEnumPreference(
        FlacStreamingQualityKey,
        defaultValue = FlacQuality.CD,
    )
    val (flacDownloadQuality, onFlacDownloadQualityChange) = rememberEnumPreference(
        FlacDownloadQualityKey,
        defaultValue = FlacQuality.HI_RES,
    )
    val (audioQuality, onAudioQualityChange) = rememberEnumPreference(
        AudioQualityKey,
        defaultValue = AudioQuality.AUTO,
    )
    val (lowDataMode, onLowDataModeChange) = rememberPreference(
        LowDataModeKey,
        defaultValue = true,
    )
    val (skipSilence, onSkipSilenceChange) = rememberPreference(
        SkipSilenceKey,
        defaultValue = false,
    )
    val (audioNormalization, onAudioNormalizationChange) = rememberPreference(
        AudioNormalizationKey,
        defaultValue = true,
    )
    val (autoSkipNextOnError, onAutoSkipNextOnErrorChange) = rememberPreference(
        AutoSkipNextOnErrorKey,
        defaultValue = false,
    )
    val (pauseOnDeviceMute, onPauseOnDeviceMuteChange) = rememberPreference(
        PauseOnDeviceMuteKey,
        defaultValue = false,
    )
    val (autoStartOnBluetooth, onAutoStartOnBluetoothChange) = rememberPreference(
        AutoStartOnBluetoothKey,
        defaultValue = false,
    )
    val (stopMusicOnTaskClear, onStopMusicOnTaskClearChange) = rememberPreference(
        StopMusicOnTaskClearKey,
        defaultValue = false,
    )
    val (wakelockEnabled, onWakelockChange) = rememberPreference(
        WakelockKey,
        defaultValue = false,
    )

    val (crossfadeEnabled, onCrossfadeEnabledChange) = rememberPreference(
        CrossfadeEnabledKey,
        defaultValue = false,
    )
    val (crossfadeDurationSeconds, onCrossfadeDurationSecondsChange) = rememberPreference(
        CrossfadeDurationKey,
        defaultValue = 5f,
    )
    val (crossfadeGapless, onCrossfadeGaplessChange) = rememberPreference(
        CrossfadeGaplessKey,
        defaultValue = true,
    )
    val (automixEnabled, onAutomixEnabledChange) = rememberPreference(
        AutomixEnabledKey,
        defaultValue = false,
    )
    val (automixTransitionDurationStr, onAutomixTransitionDurationChangeStr) = rememberPreference(
        AutomixTransitionDurationKey,
        defaultValue = AutomixTransitionDuration.AUTO.value,
    )
    val automixTransitionDuration = remember(automixTransitionDurationStr) {
        AutomixTransitionDuration.entries.find { it.value.equals(automixTransitionDurationStr, ignoreCase = true) }
            ?: AutomixTransitionDuration.AUTO
    }

    val (_, onEnableLosslessChange) = rememberPreference(EnableLosslessKey, false)
    val (memoryCacheToggle, onMemoryCacheToggleChange) = rememberPreference(MemoryCacheToggleKey, false)
    val (youtubeVideoEnabled, onYoutubeVideoEnabledChange) = rememberPreference(YouTubeVideoEnabledKey, defaultValue = true)
    val (videoQuality, onVideoQualityChange) = rememberEnumPreference(VideoQualityKey, defaultValue = VideoQuality.AUTO)
    val (autoPlayVideoMode, onAutoPlayVideoModeChange) = rememberPreference(AutoPlayVideoModeKey, defaultValue = false)
    val (videoKeepScreenOn, onVideoKeepScreenOnChange) = rememberPreference(VideoKeepScreenOnKey, defaultValue = true)
    val (downloadLocationUri, onDownloadLocationUriChange) = rememberPreference(DownloadLocationUriKey, "")

    val flacFolderPath = remember(downloadLocationUri, context) {
        resolveFlacFolderPath(context, downloadLocationUri)
    }
    val (qobuzAppId, onQobuzAppIdChange) = rememberPreference(QobuzAppIdKey, "")
    val (qobuzAppSecret, onQobuzAppSecretChange) = rememberPreference(QobuzAppSecretKey, "")
    val (qobuzUserAuthToken, onQobuzUserAuthTokenChange) = rememberPreference(QobuzUserAuthTokenKey, "")
    val qobuzAccountViewModel: QobuzAccountViewModel = hiltViewModel()
    val qobuzAccountState by qobuzAccountViewModel.uiState.collectAsStateWithLifecycle()

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
        onResult = { uri ->
            uri?.let {
                onDownloadLocationUriChange(it.toString())
                try {
                    context.contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                } catch (e: SecurityException) {
                    Toast.makeText(context, context.getString(R.string.folder_persist_failed), Toast.LENGTH_SHORT).show()
                }
            }
        }
    )

    val onEqualizerClick = remember(context) {
        {
            val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL)
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            } else {
                Toast.makeText(
                    context,
                    context.getString(R.string.equalizer),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    val state = PlayerSettingsUiState(
        playbackSource = playbackSource,
        flacStreamingQuality = flacStreamingQuality,
        flacDownloadQuality = flacDownloadQuality,
        audioQuality = audioQuality,
        lowDataMode = lowDataMode,
        skipSilence = skipSilence,
        audioNormalization = audioNormalization,
        autoSkipNextOnError = autoSkipNextOnError,
        pauseOnDeviceMute = pauseOnDeviceMute,
        autoStartOnBluetooth = autoStartOnBluetooth,
        stopMusicOnTaskClear = stopMusicOnTaskClear,
        wakelockEnabled = wakelockEnabled,
        crossfadeEnabled = crossfadeEnabled,
        crossfadeDurationSeconds = crossfadeDurationSeconds,
        crossfadeGapless = crossfadeGapless,
        automixEnabled = automixEnabled,
        automixTransitionDuration = automixTransitionDuration,
        transitionMode = rememberEnumPreference(TransitionModeKey, defaultValue = TransitionMode.OFF).value,
        memoryCacheToggle = memoryCacheToggle,
        downloadLocationUri = downloadLocationUri,
        flacFolderPath = flacFolderPath,
        qobuzAppId = qobuzAppId,
        qobuzAppSecret = qobuzAppSecret,
        qobuzUserAuthToken = qobuzUserAuthToken,
        qobuzConnectedEmail = qobuzAccountState.connectedEmail,
        qobuzLoginLoading = qobuzAccountState.isLoading,
        qobuzLoginError = qobuzAccountState.error,
        youtubeVideoEnabled = youtubeVideoEnabled,
        videoQuality = videoQuality,
        autoPlayVideoMode = autoPlayVideoMode,
        videoKeepScreenOn = videoKeepScreenOn,
    )

    val actions = remember(
        navController,
        folderPickerLauncher,
        onEqualizerClick,
        onAutomixTransitionDurationChangeStr,
        qobuzAccountViewModel,
    ) {
        PlayerSettingsUiActions(
            onNavigateUp = navController::navigateUp,
            onNavigateHome = navController::backToMain,
            onPlaybackSourceChange = onPlaybackSourceChange,
            onEnableLosslessChange = onEnableLosslessChange,
            onFlacStreamingQualityChange = onFlacStreamingQualityChange,
            onFlacDownloadQualityChange = onFlacDownloadQualityChange,
            onAudioQualityChange = onAudioQualityChange,
            onLowDataModeChange = onLowDataModeChange,
            onSkipSilenceChange = onSkipSilenceChange,
            onAudioNormalizationChange = onAudioNormalizationChange,
            onAutoSkipNextOnErrorChange = onAutoSkipNextOnErrorChange,
            onPauseOnDeviceMuteChange = onPauseOnDeviceMuteChange,
            onAutoStartOnBluetoothChange = onAutoStartOnBluetoothChange,
            onStopMusicOnTaskClearChange = onStopMusicOnTaskClearChange,
            onWakelockChange = onWakelockChange,
            onCrossfadeEnabledChange = onCrossfadeEnabledChange,
            onCrossfadeDurationSecondsChange = onCrossfadeDurationSecondsChange,
            onCrossfadeGaplessChange = onCrossfadeGaplessChange,
            onAutomixEnabledChange = onAutomixEnabledChange,
            onAutomixTransitionDurationChange = { newDuration ->
                onAutomixTransitionDurationChangeStr(newDuration.value)
            },
            onMemoryCacheToggleChange = onMemoryCacheToggleChange,
            onSelectFlacDownloadFolder = { folderPickerLauncher.launch(null) },
            onQobuzAppIdChange = onQobuzAppIdChange,
            onQobuzAppSecretChange = onQobuzAppSecretChange,
            onQobuzUserAuthTokenChange = onQobuzUserAuthTokenChange,
            onQobuzConnect = qobuzAccountViewModel::connect,
            onQobuzDisconnect = qobuzAccountViewModel::disconnect,
            onQobuzLoginErrorClear = qobuzAccountViewModel::clearError,
            onEqualizerClick = onEqualizerClick,
            onAudioQualitySourcesClick = { navController.navigate("settings/audio_lab/quality") },
            onTransitionsClick = { navController.navigate("settings/audio_lab/transitions") },
            onYoutubeVideoEnabledChange = onYoutubeVideoEnabledChange,
            onVideoQualityChange = onVideoQualityChange,
            onAutoPlayVideoModeChange = onAutoPlayVideoModeChange,
            onVideoKeepScreenOnChange = onVideoKeepScreenOnChange,
        )
    }

    val sponsorBlockViewModel: SponsorBlockSettingsViewModel = hiltViewModel()
    val sponsorBlockState by sponsorBlockViewModel.uiState.collectAsStateWithLifecycle()

    val onSponsorBlockEnabledChange = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onEnabledChange
    }
    val onSponsorBlockCategorySheetOpen = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onCategorySheetOpen
    }
    val onSponsorBlockCategorySheetDismiss = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onCategorySheetDismiss
    }
    val onSponsorBlockCategoryCheckedChange = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onCategoryOptionCheckedChange
    }
    val onSponsorBlockCategorySelectionConfirm = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onCategorySelectionConfirm
    }
    val onSponsorBlockApiUrlEditorOpen = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onApiUrlEditorOpen
    }
    val onSponsorBlockApiUrlEditorDismiss = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onApiUrlEditorDismiss
    }
    val onSponsorBlockApiUrlDraftChange = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onApiUrlDraftChange
    }
    val onSponsorBlockApiUrlConfirm = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::onApiUrlConfirm
    }
    val onSponsorBlockRetry = remember(sponsorBlockViewModel) {
        sponsorBlockViewModel::retry
    }

    SponsorBlockApiUrlDialog(
        state = sponsorBlockState,
        onValueChange = onSponsorBlockApiUrlDraftChange,
        onConfirm = onSponsorBlockApiUrlConfirm,
        onDismiss = onSponsorBlockApiUrlEditorDismiss,
    )

    PlayerSettingsScreen(
        state = state,
        actions = actions,
        sponsorBlockState = sponsorBlockState,
        onSponsorBlockEnabledChange = onSponsorBlockEnabledChange,
        onCategorySheetOpen = onSponsorBlockCategorySheetOpen,
        onCategorySheetDismiss = onSponsorBlockCategorySheetDismiss,
        onCategoryCheckedChange = onSponsorBlockCategoryCheckedChange,
        onCategorySelectionConfirm = onSponsorBlockCategorySelectionConfirm,
        onApiUrlEditorOpen = onSponsorBlockApiUrlEditorOpen,
        onRetry = onSponsorBlockRetry,
    )
}

@Composable
private fun SponsorBlockApiUrlDialog(
    state: SponsorBlockSettingsScreenState,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val data = (state as? SponsorBlockSettingsScreenState.Success)?.data ?: return
    if (!data.isApiUrlEditorVisible) return

    val isInputValid = remember(data.isApiUrlDraftValid) {
        { input: String -> normalizeSponsorBlockApiUrl(input) != null }
    }

    TextFieldDialog(
        title = { Text(stringResource(R.string.sponsor_block_api_url)) },
        initialTextFieldValue = TextFieldValue(
            text = data.apiUrlDraft,
            selection = TextRange(data.apiUrlDraft.length),
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Done,
        ),
        isInputValid = isInputValid,
        onDone = { value ->
            onValueChange(value)
            onConfirm()
        },
        onDismiss = onDismiss,
    )
}

@Composable
internal fun PlayerSettingsScreen(
    state: PlayerSettingsUiState,
    actions: PlayerSettingsUiActions,
    sponsorBlockState: SponsorBlockSettingsScreenState = SponsorBlockSettingsScreenState.Loading,
    onSponsorBlockEnabledChange: (Boolean) -> Unit = {},
    onCategorySheetOpen: () -> Unit = {},
    onCategorySheetDismiss: () -> Unit = {},
    onCategoryCheckedChange: (SponsorBlockCategoryUiModel, Boolean) -> Unit = { _, _ -> },
    onCategorySelectionConfirm: () -> Unit = {},
    onApiUrlEditorOpen: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    YuPipeSettingsScaffold(
        title = { Text(stringResource(R.string.player_and_audio)) },
        onBackClick = actions.onNavigateUp,
        onBackLongClick = actions.onNavigateHome,
    ) {
        PlayerSettingsContent(
            state = state,
            actions = actions,
            sponsorBlockState = sponsorBlockState,
            onSponsorBlockEnabledChange = onSponsorBlockEnabledChange,
            onCategorySheetOpen = onCategorySheetOpen,
            onCategorySheetDismiss = onCategorySheetDismiss,
            onCategoryCheckedChange = onCategoryCheckedChange,
            onCategorySelectionConfirm = onCategorySelectionConfirm,
            onApiUrlEditorOpen = onApiUrlEditorOpen,
            onRetry = onRetry,
        )
    }
}

@ThemePreviews
@Composable
private fun PlayerSettingsPreview() {
    TestThemeWrapper {
        PlayerSettings(navController = rememberNavController())
    }
}

private fun resolveFlacFolderPath(context: Context, downloadLocationUri: String): String? {
    if (downloadLocationUri.isBlank()) {
        return null
    }
    return runCatching {
        val uri = Uri.parse(downloadLocationUri)
        val docFile = DocumentFile.fromTreeUri(context, uri)
        val name = docFile?.name?.takeIf { it.isNotBlank() }
        val rawPath = uri.lastPathSegment?.substringAfterLast(":")?.takeIf { it.isNotBlank() }
        name ?: rawPath ?: downloadLocationUri
    }.getOrNull() ?: downloadLocationUri
}
