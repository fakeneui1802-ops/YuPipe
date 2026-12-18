/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.player.lyrics_0.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.neui.yupipe.R
import com.neui.yupipe.constants.PreferredLyricsProvider
import com.neui.yupipe.constants.PreferredLyricsProviderKey
import com.neui.yupipe.lyrics.CandidateState
import com.neui.yupipe.lyrics.LyricsCandidatesManager
import com.neui.yupipe.lyrics.LyricsSyncKind
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.ui.player.player_0.buttons.PlayerAction
import com.neui.yupipe.ui.player.player_0.sett.SettingsMenuRow
import com.neui.yupipe.ui.screens.settings.displayName
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.state.PlayerUiState
import com.neui.yupipe.ui.theme.LocalYuPipeFontFamily
import com.neui.yupipe.utils.rememberPreference

@Composable
internal fun LyricsMenuProviders(
    state: PlayerUiState,
    onAction: (PlayerAction) -> Unit,
    onBack: () -> Unit
) {
    val font = LocalYuPipeFontFamily.current
    val playerConnection = LocalPlayerConnection.current
    val mediaMetadata by playerConnection?.mediaMetadata?.collectAsState() ?: remember { mutableStateOf(null) }

    val (currentProviderStr, setProviderStr) = rememberPreference(
        PreferredLyricsProviderKey,
        PreferredLyricsProvider.BETTER_LYRICS.name
    )

    val currentProvider = PreferredLyricsProvider.entries.find { it.name == currentProviderStr }
        ?: PreferredLyricsProvider.BETTER_LYRICS

    val availableProviders = PreferredLyricsProvider.entries

    val songId = mediaMetadata?.id ?: state.trackUrl
    val title = mediaMetadata?.title ?: state.title
    val artist = mediaMetadata?.artists?.joinToString { it.name } ?: state.artist
    val album = mediaMetadata?.album?.title ?: state.album
    val duration = mediaMetadata?.duration ?: (state.durationMs / 1000).toInt()

    val cachedStates = LyricsCandidatesManager.getCached(songId)

    var providerStates by remember(songId) {
        mutableStateOf(
            cachedStates ?: availableProviders.associateWith { CandidateState(isChecking = true) }
        )
    }

    LaunchedEffect(songId) {
        if (songId.isBlank() || title.isBlank()) {
            providerStates = availableProviders.associateWith { CandidateState(isChecking = false) }
            return@LaunchedEffect
        }

        val hasCompletedCache = cachedStates?.values?.none { it.isChecking } == true
        if (hasCompletedCache) {
            return@LaunchedEffect
        }

        availableProviders.forEach { provider ->
            launch(Dispatchers.IO) {
                val newState = LyricsCandidatesManager.checkCandidate(
                    provider = provider,
                    songId = songId,
                    title = title,
                    artist = artist,
                    album = album,
                    duration = duration,
                )

                LyricsCandidatesManager.updateCache(songId, provider, newState)

                withContext(Dispatchers.Main) {
                    providerStates = providerStates + (provider to newState)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.lyrics_provider),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )

            TextButton(onClick = onBack) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = font,
                )
            }
        }

        val visibleProviders = availableProviders
            .filter { provider ->
                val providerState = providerStates[provider]
                providerState == null || providerState.isChecking || providerState.lyrics != null
            }
            .sortedWith(
                compareBy<PreferredLyricsProvider> { provider ->
                    val providerState = providerStates[provider]
                    when {
                        providerState == null || providerState.isChecking -> 3
                        else -> providerState.syncKind.priority()
                    }
                }.thenBy { availableProviders.indexOf(it) }
            )

        if (visibleProviders.isEmpty()) {
            Text(
                text = stringResource(R.string.lyrics_provider_not_found),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                fontFamily = font,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
            )
        } else {
            visibleProviders.forEachIndexed { index, provider ->
                val isSelected = currentProvider == provider
                val providerState = providerStates[provider] ?: CandidateState(isChecking = false)

                val subtitle = when {
                    isSelected -> stringResource(R.string.lyrics_provider_active)
                    providerState.isChecking -> stringResource(R.string.lyrics_provider_checking)
                    providerState.lyrics != null -> stringResource(R.string.lyrics_provider_found)
                    else -> stringResource(R.string.lyrics_provider_not_found)
                }

                SettingsMenuRow(
                    title = provider.displayName(),
                    subtitle = subtitle,
                    iconResId = if (isSelected) R.drawable.check else R.drawable.queue_music,
                    onClick = {
                        setProviderStr(provider.name)
                        val lyrics = providerState.lyrics
                        if (lyrics != null && songId.isNotBlank()) {
                            onAction(PlayerAction.ApplyLyrics(songId, lyrics))
                        } else {
                            onAction(PlayerAction.SearchLyrics)
                        }
                        onBack()
                    },
                    index = index,
                    count = visibleProviders.size,
                    trailingContent = {
                        if (providerState.isChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else if (providerState.syncKind != LyricsSyncKind.NONE) {
                            val badgeLabel = when (providerState.syncKind) {
                                LyricsSyncKind.WORD -> "SYNCED"
                                LyricsSyncKind.LINE -> "LRC"
                                else -> "PLAIN"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when (providerState.syncKind) {
                                            LyricsSyncKind.WORD -> MaterialTheme.colorScheme.primaryContainer
                                            LyricsSyncKind.LINE -> MaterialTheme.colorScheme.secondaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    color = when (providerState.syncKind) {
                                        LyricsSyncKind.WORD -> MaterialTheme.colorScheme.onPrimaryContainer
                                        LyricsSyncKind.LINE -> MaterialTheme.colorScheme.onSecondaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = font,
                                )
                            }
                        }
                    }
                )

                if (index < visibleProviders.size - 1) {
                    Spacer(modifier = Modifier.height(SettingsDimensions.SegmentedItemGap))
                }
            }
        }
    }
}

private fun LyricsSyncKind.priority(): Int = when (this) {
    LyricsSyncKind.WORD -> 0
    LyricsSyncKind.LINE -> 1
    LyricsSyncKind.PLAIN -> 2
    LyricsSyncKind.NONE -> 3
}
