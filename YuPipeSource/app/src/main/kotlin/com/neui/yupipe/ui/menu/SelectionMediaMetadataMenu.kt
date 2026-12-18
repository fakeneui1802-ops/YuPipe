/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.neui.yupipe.ui.menu

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.Timeline
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadService
import com.neui.yupipe.ui.main.LocalDatabase
import com.neui.yupipe.ui.main.LocalDownloadUtil
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.ui.main.LocalSyncUtils
import com.neui.yupipe.R
import com.neui.yupipe.constants.LikeSource
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.models.MediaMetadata
import com.neui.yupipe.playback.ExoDownloadService
import com.neui.yupipe.playback.queues.ListQueue
import com.neui.yupipe.ui.menu.selection.SelectionMediaMetadataPrimaryMenuItems
import com.neui.yupipe.ui.menu.selection.SelectionMenuActionGrid
import com.neui.yupipe.ui.menu.selection.SelectionMenuDownloadSection
import com.neui.yupipe.ui.menu.selection.SelectionMenuRemoveDownloadDialog
import com.neui.yupipe.ui.utils.HeaderDownloadItem
import com.neui.yupipe.ui.utils.sendAddMissingDownloads

@SuppressLint("MutableCollectionMutableState")
@Composable
fun SelectionMediaMetadataMenu(
    songSelection: List<MediaMetadata>,
    currentItems: List<Timeline.Window>,
    onDismiss: () -> Unit,
    clearAction: () -> Unit,
    onRemoveFromQueue: ((List<Timeline.Window>) -> Unit)? = null,
    onRemoveFromHistory: (() -> Unit)? = null,
    likeSourceHint: LikeSource? = null,
) {
    val context = LocalContext.current
    val database = LocalDatabase.current
    val downloadUtil = LocalDownloadUtil.current
    val coroutineScope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current ?: return
    val syncUtils = LocalSyncUtils.current

    val allLiked by remember(songSelection) {
        mutableStateOf(songSelection.isNotEmpty() && songSelection.all { it.liked })
    }

    var showChoosePlaylistDialog by rememberSaveable { mutableStateOf(false) }

    AddToPlaylistDialog(
        isVisible = showChoosePlaylistDialog,
        onGetSong = {
            songSelection.map {
                database.insert(it)
                it.id
            }
        },
        onDismiss = { showChoosePlaylistDialog = false },
        onAddComplete = { songCount, playlistNames ->
            val message =
                when {
                    songCount == 1 && playlistNames.size == 1 -> {
                        context.getString(R.string.added_to_playlist, playlistNames.first())
                    }

                    songCount > 1 && playlistNames.size == 1 -> {
                        context.getString(
                            R.string.added_n_songs_to_playlist,
                            songCount,
                            playlistNames.first(),
                        )
                    }

                    songCount == 1 -> {
                        context.getString(R.string.added_to_n_playlists, playlistNames.size)
                    }

                    else -> {
                        context.getString(R.string.added_n_songs_to_n_playlists, songCount, playlistNames.size)
                    }
                }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        },
    )

    var downloadState by remember { mutableIntStateOf(Download.STATE_STOPPED) }

    LaunchedEffect(songSelection) {
        if (songSelection.isEmpty()) return@LaunchedEffect
        downloadUtil.downloads.collect { downloads ->
            downloadState =
                if (songSelection.all { downloads[it.id]?.state == Download.STATE_COMPLETED }) {
                    Download.STATE_COMPLETED
                } else if (songSelection.all {
                        downloads[it.id]?.state == Download.STATE_QUEUED ||
                            downloads[it.id]?.state == Download.STATE_DOWNLOADING ||
                            downloads[it.id]?.state == Download.STATE_COMPLETED
                    }
                ) {
                    Download.STATE_DOWNLOADING
                } else {
                    Download.STATE_STOPPED
                }
        }
    }

    var showRemoveDownloadDialog by remember { mutableStateOf(false) }

    SelectionMenuRemoveDownloadDialog(
        isVisible = showRemoveDownloadDialog,
        onDismiss = { showRemoveDownloadDialog = false },
        onConfirmRemove = {
            songSelection.forEach { song ->
                DownloadService.sendRemoveDownload(
                    context,
                    ExoDownloadService::class.java,
                    song.id,
                    false,
                )
            }
        },
    )

    LazyColumn(
        userScrollEnabled = true,
        contentPadding =
            PaddingValues(
                start = 0.dp,
                top = 0.dp,
                end = 0.dp,
                bottom = 8.dp + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding(),
            ),
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            SelectionMenuActionGrid(
                onPlay = {
                    onDismiss()
                    playerConnection.playQueue(
                        ListQueue(
                            title = context.getString(R.string.selection_title),
                            items = songSelection.map { it.toMediaItem() },
                        ),
                    )
                    clearAction()
                },
                onShuffle = {
                    onDismiss()
                    playerConnection.playQueue(
                        ListQueue(
                            title = context.getString(R.string.selection_title),
                            items = songSelection.shuffled().map { it.toMediaItem() },
                        ),
                    )
                    clearAction()
                },
                onAddToPlaylist = { showChoosePlaylistDialog = true },
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            SelectionMediaMetadataPrimaryMenuItems(
                songSelection = songSelection,
                currentItems = currentItems,
                allLiked = allLiked,
                likeSourceHint = likeSourceHint,
                playerConnection = playerConnection,
                database = database,
                syncUtils = syncUtils,
                coroutineScope = coroutineScope,
                onRemoveFromHistory = onRemoveFromHistory,
                onRemoveFromQueue = onRemoveFromQueue,
                onDismiss = onDismiss,
                clearAction = clearAction,
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            SelectionMenuDownloadSection(
                downloadState = downloadState,
                onShowRemoveDownloadDialog = { showRemoveDownloadDialog = true },
                onDownload = {
                    sendAddMissingDownloads(
                        context = context,
                        songs =
                            songSelection.map { song ->
                                HeaderDownloadItem(
                                    id = song.id,
                                    title = song.title,
                                )
                            },
                        downloads = downloadUtil.downloads.value,
                    )
                },
            )
        }
    }
}
