/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.history

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.neui.yupipe.LocalPlayerAwareWindowInsets
import com.neui.yupipe.R
import com.neui.yupipe.constants.SwipeToSongKey
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.pages.HistoryPage
import com.neui.yupipe.ui.component.NavigationTitle
import com.neui.yupipe.ui.component.SwipeToSongBox
import com.neui.yupipe.ui.component.YuPipeTrackRow
import com.neui.yupipe.ui.screens.history.RemoteHistoryUiState
import com.neui.yupipe.utils.rememberPreference

@Composable
internal fun RemoteHistoryFeed(
    listState: LazyListState,
    topPadding: Dp,
    headerContent: @Composable () -> Unit,
    remoteHistoryState: RemoteHistoryUiState,
    filteredSections: List<HistoryPage.HistorySection>,
    isPlaying: Boolean,
    activeMediaId: String?,
    navController: NavController,
    onRetry: () -> Unit,
    onSongMenu: (SongItem) -> Unit,
    onSongClick: (SongItem) -> Unit,
) {
    val swipeEnabled by rememberPreference(SwipeToSongKey, defaultValue = false)
    LazyColumn(
        state = listState,
        modifier =
            Modifier
                .fillMaxSize()
                .padding(top = topPadding)
                .windowInsetsPadding(
                    LocalPlayerAwareWindowInsets.current.only(
                        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                    ),
                ),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        item("history_header_spacer") {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item("history_overview") {
            headerContent()
        }

        when (remoteHistoryState) {
            RemoteHistoryUiState.Loading -> {
                item("remote_history_loading") {
                    HistoryStateCard(
                        title = stringResource(R.string.history_remote_loading),
                        description = stringResource(R.string.history_remote_summary),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        loading = true,
                    )
                }
            }

            RemoteHistoryUiState.Empty -> {
                item("remote_history_empty") {
                    HistoryStateCard(
                        title = stringResource(R.string.history_remote_empty_title),
                        description = stringResource(R.string.history_remote_empty_desc),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }

            RemoteHistoryUiState.Error -> {
                item("remote_history_error") {
                    HistoryStateCard(
                        title = stringResource(R.string.history_remote_error_title),
                        description = stringResource(R.string.history_remote_error_desc),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        actionLabel = stringResource(R.string.retry),
                        onActionClick = onRetry,
                    )
                }
            }

            is RemoteHistoryUiState.Success -> {
                if (filteredSections.isEmpty()) {
                    item("remote_history_search_empty") {
                        HistoryStateCard(
                            title = stringResource(R.string.history_no_results_title),
                            description = stringResource(R.string.history_no_results_desc),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                } else {
                    filteredSections.forEach { section ->
                        stickyHeader(key = "header_${section.title}") {
                            NavigationTitle(
                                title = section.title,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        itemsIndexed(
                            items = section.songs,
                            key = { index, song -> "${section.title}_${song.id}_$index" },
                            contentType = { _, _ -> "remote_history_song" },
                        ) { index, song ->
                            @Composable
                            fun rowContent(rowModifier: Modifier) {
                                YuPipeTrackRow(
                                    title = song.title,
                                    subtitle = song.artists.joinToString { it.name },
                                    thumbnailUrl = song.thumbnail,
                                    durationMs = (song.duration ?: 0) * 1000L,
                                    isExplicit = song.explicit,
                                    onClick = { onSongClick(song) },
                                    onLongClick = { onSongMenu(song) },
                                    onMenuClick = { onSongMenu(song) },
                                    isActive = song.id == activeMediaId,
                                    isPlaying = isPlaying,
                                    modifier = rowModifier,
                                )
                            }

                            if (swipeEnabled) {
                                SwipeToSongBox(
                                    mediaItem = song.toMediaItem(),
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp)
                                            .animateItem(),
                                ) {
                                    rowContent(Modifier)
                                }
                            } else {
                                rowContent(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp)
                                        .animateItem(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
