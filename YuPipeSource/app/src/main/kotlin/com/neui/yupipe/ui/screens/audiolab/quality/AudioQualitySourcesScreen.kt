/*
 * YuPipe (2026) | Modified work by MuwMix
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3Api::class)

package com.neui.yupipe.ui.screens.audiolab.quality

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.neui.yupipe.R
import com.neui.yupipe.constants.AudioQuality
import com.neui.yupipe.constants.AudioQualityKey
import com.neui.yupipe.constants.DownloadLocationUriKey
import com.neui.yupipe.constants.EnableLosslessKey
import com.neui.yupipe.constants.EnableMonochromeKey
import com.neui.yupipe.constants.EnableQobuzKey
import com.neui.yupipe.constants.FlacDownloadQualityKey
import com.neui.yupipe.constants.FlacQuality
import com.neui.yupipe.constants.FlacStreamingQualityKey
import com.neui.yupipe.constants.LosslessProviderOrderKey
import com.neui.yupipe.constants.MemoryCacheToggleKey
import com.neui.yupipe.constants.MonochromeServersKey
import com.neui.yupipe.constants.MonochromeSessionExpiresKey
import com.neui.yupipe.constants.MonochromeSessionKey
import com.neui.yupipe.constants.PlaybackSource
import com.neui.yupipe.constants.PlaybackSourceKey
import com.neui.yupipe.constants.QobuzAppIdKey
import com.neui.yupipe.constants.QobuzAppSecretKey
import com.neui.yupipe.constants.QobuzUserAuthTokenKey
import com.neui.yupipe.ui.component.EnumListPreference
import com.neui.yupipe.ui.component.PreferenceEntry
import com.neui.yupipe.ui.component.PreferenceGroup
import com.neui.yupipe.ui.component.PreferenceGroupTitle
import com.neui.yupipe.ui.component.SwitchPreference
import com.neui.yupipe.ui.screens.settings.components.YuPipeSettingsScaffold
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.utils.rememberEnumPreference
import com.neui.yupipe.utils.rememberPreference
import com.neui.yupipe.viewmodels.AudioAddonsViewModel
import com.neui.yupipe.viewmodels.QobuzAccountViewModel

@Composable
fun AudioQualitySourcesScreen(
    navController: NavController,
    addonsViewModel: AudioAddonsViewModel = hiltViewModel(),
    qobuzAccountViewModel: QobuzAccountViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val addonsState by addonsViewModel.uiState.collectAsStateWithLifecycle()
    val qobuzAccountState by qobuzAccountViewModel.uiState.collectAsStateWithLifecycle()
    val (enableLossless, onEnableLosslessChange) = rememberPreference(EnableLosslessKey, false)
    val (playbackSource, onPlaybackSourceChange) = rememberEnumPreference(PlaybackSourceKey, PlaybackSource.YT_MUSIC)
    val (enableMonochrome, onEnableMonochromeChange) = rememberPreference(EnableMonochromeKey, true)
    val (monochromeServers, onMonochromeServersChange) = rememberPreference(MonochromeServersKey, "")
    val (monochromeSession, _) = rememberPreference(MonochromeSessionKey, "")
    val (monochromeSessionExpires, _) = rememberPreference(MonochromeSessionExpiresKey, "")
    val monochromeExpirySec = monochromeSessionExpires.toLongOrNull() ?: 0L
    val monochromeSessionActive = monochromeSession.isNotBlank() &&
        (monochromeExpirySec == 0L || monochromeExpirySec > System.currentTimeMillis() / 1000L)
    val (enableQobuz, onEnableQobuzChange) = rememberPreference(EnableQobuzKey, true)
    val (providerOrderRaw, onProviderOrderRawChange) = rememberPreference(LosslessProviderOrderKey, "monochrome,qbdlx")
    val (audioQuality, onAudioQualityChange) = rememberEnumPreference(AudioQualityKey, AudioQuality.AUTO)
    val (flacStreamingQuality, onFlacStreamingQualityChange) = rememberEnumPreference(FlacStreamingQualityKey, FlacQuality.CD)
    val (flacDownloadQuality, onFlacDownloadQualityChange) = rememberEnumPreference(FlacDownloadQualityKey, FlacQuality.HI_RES)
    val (memoryCacheToggle, onMemoryCacheToggleChange) = rememberPreference(MemoryCacheToggleKey, false)
    val (downloadLocationUri, onDownloadLocationUriChange) = rememberPreference(DownloadLocationUriKey, "")
    val (qobuzAppId, onQobuzAppIdChange) = rememberPreference(QobuzAppIdKey, "")
    val (qobuzAppSecret, onQobuzAppSecretChange) = rememberPreference(QobuzAppSecretKey, "")
    val (qobuzUserAuthToken, onQobuzUserAuthTokenChange) = rememberPreference(QobuzUserAuthTokenKey, "")
    var activeSheet by remember { mutableStateOf<String?>(null) }

    val folderPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let {
            onDownloadLocationUriChange(it.toString())
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
                Toast.makeText(context, context.getString(R.string.folder_persist_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val losslessEnabled = enableLossless || playbackSource == PlaybackSource.FLAC
    val addonsById = remember(addonsState.addons) { addonsState.addons.associateBy { it.id } }
    val addonIds = remember(addonsState.addons) { addonsState.addons.map { it.id } }
    val providerOrder = remember(providerOrderRaw, addonIds) { normalizeProviderOrder(providerOrderRaw, addonIds) }
    val addonItems = rememberAddonProviderItems(addonsState.addons, addonsState.probeStates, losslessEnabled)
    val customRelayCount = remember(monochromeServers) { parseRelayServers(monochromeServers).size }
    val qobuzReady = (qobuzAppId.isNotBlank() && qobuzAppSecret.isNotBlank() && qobuzUserAuthToken.isNotBlank()) ||
        qobuzAccountState.connectedEmail.isNotBlank()
    val flacFolderPath = remember(downloadLocationUri, context) { resolveFolderPath(context, downloadLocationUri) }

    val monochromeUi = ProviderItemUi(
        id = "monochrome",
        name = stringResource(R.string.provider_monochrome),
        status = when {
            !enableMonochrome -> stringResource(R.string.provider_status_monochrome_disabled)
            customRelayCount > 0 -> stringResource(R.string.provider_status_monochrome_relays, customRelayCount)
            else -> stringResource(R.string.provider_status_monochrome_default)
        },
        active = losslessEnabled && enableMonochrome,
    )
    val qobuzUi = ProviderItemUi(
        id = "qbdlx",
        name = stringResource(R.string.provider_qobuz),
        status = when {
            !enableQobuz -> stringResource(R.string.provider_status_qobuz_disabled)
            qobuzReady -> stringResource(R.string.provider_status_qobuz_ready)
            else -> stringResource(R.string.provider_status_qobuz_unconfigured)
        },
        active = losslessEnabled && enableQobuz && qobuzReady,
    )
    val ytMusicFallback = ProviderItemUi("yt_music", stringResource(R.string.provider_yt_music), stringResource(R.string.provider_status_yt_fallback), true)

    Box(modifier = Modifier.fillMaxSize()) {
        YuPipeSettingsScaffold(
            title = { Text(stringResource(R.string.audio_quality_sources_title)) },
            onBackClick = { navController.navigateUp() },
    ) {
        PreferenceGroupTitle(title = stringResource(R.string.stream_priority_section))
        ProviderOrderCard(
            order = providerOrder,
            providerUi = { id ->
                when (id) {
                    "monochrome" -> monochromeUi
                    "qbdlx" -> qobuzUi
                    else -> addonItems[id] ?: ProviderItemUi(id, id, "", losslessEnabled)
                }
            },
            fallbackItem = ytMusicFallback,
            onReorder = { updated -> onProviderOrderRawChange(updated.joinToString(",")) },
            onTap = { id -> activeSheet = id },
            modifier = Modifier.padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
        )
        Text(
            text = stringResource(R.string.stream_priority_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = SettingsDimensions.SectionHeaderHorizontalPadding,
                vertical = SettingsDimensions.SectionHeaderBottomPadding,
            ),
        )
        Spacer(Modifier.height(SettingsDimensions.SectionSpacing))

        PreferenceGroup(title = stringResource(R.string.quality_settings_section)) {
            item {
                SwitchPreference(
                    title = { Text(stringResource(R.string.enable_lossless)) },
                    icon = { Icon(painterResource(R.drawable.album), null) },
                    checked = losslessEnabled,
                    onCheckedChange = { enabled ->
                        onEnableLosslessChange(enabled)
                        onPlaybackSourceChange(if (enabled) PlaybackSource.FLAC else PlaybackSource.YT_MUSIC)
                    },
                )
            }
            item {
                EnumListPreference(
                    title = { Text(stringResource(R.string.audio_quality_streaming)) },
                    icon = { Icon(painterResource(R.drawable.graphic_eq), null) },
                    selectedValue = audioQuality,
                    onValueSelected = onAudioQualityChange,
                    valueText = { q -> audioQualityLabel(q) },
                )
            }
            if (losslessEnabled) {
                item {
                    EnumListPreference(
                        title = { Text(stringResource(R.string.flac_streaming_quality)) },
                        icon = { Icon(painterResource(R.drawable.graphic_eq), null) },
                        selectedValue = flacStreamingQuality,
                        onValueSelected = onFlacStreamingQualityChange,
                        valueText = { q -> flacQualityLabel(q) },
                    )
                }
                item {
                    EnumListPreference(
                        title = { Text(stringResource(R.string.flac_download_quality)) },
                        icon = { Icon(painterResource(R.drawable.graphic_eq), null) },
                        selectedValue = flacDownloadQuality,
                        onValueSelected = onFlacDownloadQualityChange,
                        valueText = { q -> flacQualityLabel(q) },
                    )
                }
                item {
                    SwitchPreference(
                        title = { Text(stringResource(R.string.memory_cache_toggle)) },
                        icon = { Icon(painterResource(R.drawable.cached), null) },
                        checked = memoryCacheToggle,
                        onCheckedChange = onMemoryCacheToggleChange,
                    )
                }
                item {
                    PreferenceEntry(
                        title = { Text(stringResource(R.string.select_flac_download_folder)) },
                        description = flacFolderPath,
                        icon = { Icon(painterResource(R.drawable.snippet_folder), null) },
                        onClick = { folderPickerLauncher.launch(null) },
                    )
                }
            }
        }
        if (losslessEnabled && !(enableQobuz && qobuzReady)) {
            Text(
                text = stringResource(R.string.monochrome_streaming_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    horizontal = SettingsDimensions.SectionHeaderHorizontalPadding,
                    vertical = SettingsDimensions.SectionHeaderBottomPadding,
                ),
            )
        }
        }

        when (activeSheet) {
            "monochrome" -> MonochromeConfigSheet(
                enabled = enableMonochrome,
                onEnabledChange = onEnableMonochromeChange,
                serversRaw = monochromeServers,
                onServersRawChange = onMonochromeServersChange,
                sessionState = MonochromeSessionUiState(monochromeSessionActive, monochromeExpirySec),
            ) { activeSheet = null }
            "qbdlx" -> QobuzConfigSheet(
                enabled = enableQobuz,
                onEnabledChange = onEnableQobuzChange,
                connectedEmail = qobuzAccountState.connectedEmail,
                isLoading = qobuzAccountState.isLoading,
                error = qobuzAccountState.error,
                onConnect = qobuzAccountViewModel::connect,
                onDisconnect = qobuzAccountViewModel::disconnect,
                onClearError = qobuzAccountViewModel::clearError,
                appId = qobuzAppId,
                onAppIdChange = onQobuzAppIdChange,
                appSecret = qobuzAppSecret,
                onAppSecretChange = onQobuzAppSecretChange,
                userAuthToken = qobuzUserAuthToken,
                onUserAuthTokenChange = onQobuzUserAuthTokenChange,
            ) { activeSheet = null }
            else -> AddonSheetHost(
                activeSheet = activeSheet,
                addonsState = addonsState,
                addonsById = addonsById,
                onAddRepository = { url, onSuccess ->
                    addonsViewModel.addRepository(url) { addedIds ->
                        onProviderOrderRawChange(normalizeProviderOrder(providerOrderRaw, addonIds + addedIds).joinToString(","))
                        onSuccess(addedIds)
                    }
                },
                onToggleRepository = addonsViewModel::setRepositoryEnabled,
                onSetRepositoryQuality = addonsViewModel::setRepositoryQuality,
                onRemoveRepository = addonsViewModel::removeRepository,
                onTestAddon = addonsViewModel::testAddon,
                onRefresh = addonsViewModel::refresh,
                onClearError = addonsViewModel::clearError,
                onDismiss = { activeSheet = null },
            )
        }
    }
}
