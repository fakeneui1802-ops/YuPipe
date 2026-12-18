/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.menu.song

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.neui.yupipe.R
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.db.entities.ArtistEntity
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.innertube.YouTube
import com.neui.yupipe.models.toMediaMetadata
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.playback.queues.YouTubeQueue
import com.neui.yupipe.spotify.SpotifyPageTargets
import com.neui.yupipe.ui.component.BottomSheetPageState
import com.neui.yupipe.ui.component.LocalMenuState
import com.neui.yupipe.ui.component.MenuSurfaceSection
import com.neui.yupipe.ui.component.NewMenuItem
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.ui.main.LocalSnackbarHostState
import com.neui.yupipe.ui.main.LocalSyncUtils
import com.neui.yupipe.ui.menu.MenuSegmentedGlassRow
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.utils.ShowMediaInfoContent
import com.neui.yupipe.ui.utils.isArtistInMarkedList
import com.neui.yupipe.ui.utils.showDislikeUndoSnackbar
import com.neui.yupipe.utils.SpeedDialPin
import com.neui.yupipe.utils.serializeSpeedDialPins
import com.neui.yupipe.utils.toggleSpeedDialPin

@Composable
internal fun SongMenuLibraryAndSpeedDialSection(
    song: Song,
    isLocalSong: Boolean,
    isInSpeedDial: Boolean,
    songPin: SpeedDialPin,
    speedDialPins: List<SpeedDialPin>,
    database: MusicDatabase,
    onSpeedDialSongIdsChange: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val playerConnection = LocalPlayerConnection.current
    val syncUtils = LocalSyncUtils.current
    val snackbarHostState = LocalSnackbarHostState.current
    val fallbackScope = rememberCoroutineScope()
    val snackbarScope = playerConnection?.scope ?: fallbackScope
    val dislikedIds by (playerConnection?.dislikedIds ?: remember { MutableStateFlow<Set<String>>(emptySet()) }).collectAsStateWithLifecycle()
    val isDisliked = song.id in dislikedIds
    val dislikedTrackText = stringResource(R.string.disliked_track)
    val undoText = stringResource(R.string.undo)
    val primaryArtist = remember(song.artists) { song.artists.firstOrNull { it.name.isNotBlank() } }
    val markedAiArtists by (playerConnection?.markedAiArtists ?: remember { MutableStateFlow(emptyList()) }).collectAsStateWithLifecycle()
    val hasMarkAiAction = playerConnection != null && primaryArtist != null
    val isMarkedAi = primaryArtist != null && isArtistInMarkedList(markedAiArtists, primaryArtist.id, primaryArtist.name)
    val markedArtistText = primaryArtist?.let { stringResource(R.string.ai_content_filter_artist_marked, it.name) }.orEmpty()

    val sectionCount = (if (!isLocalSong) 3 else 2) + (if (hasMarkAiAction) 1 else 0)
    MenuSurfaceSection {
        if (!isLocalSong) {
            NewMenuItem(
                headlineContent = {
                    Text(
                        text =
                            stringResource(
                                if (song.song.inLibrary == null) {
                                    R.string.add_to_library
                                } else {
                                    R.string.remove_from_library
                                },
                            ),
                    )
                },
                leadingContent = {
                    Icon(
                        painter =
                            painterResource(
                                if (song.song.inLibrary == null) {
                                    R.drawable.library_add
                                } else {
                                    R.drawable.library_add_check
                                },
                            ),
                        contentDescription = null,
                    )
                },
                onClick = {
                    onDismiss()
                    database.query {
                        update(song.song.toggleLibrary())
                    }
                },
                index = 0,
                count = sectionCount,
            )
        }

        NewMenuItem(
            headlineContent = {
                Text(
                    text =
                        stringResource(
                            if (isInSpeedDial) {
                                R.string.remove_from_speed_dial
                            } else {
                                R.string.pin_to_speed_dial
                            },
                        ),
                )
            },
            leadingContent = {
                Icon(
                    painter = painterResource(if (isInSpeedDial) R.drawable.bookmark_filled else R.drawable.bookmark),
                    contentDescription = null,
                )
            },
            onClick = {
                val updatedPins = toggleSpeedDialPin(speedDialPins, songPin)
                onSpeedDialSongIdsChange(serializeSpeedDialPins(updatedPins))
                onDismiss()
            },
            index = if (!isLocalSong) 1 else 0,
            count = sectionCount,
        )

        NewMenuItem(
            headlineContent = {
                Text(
                    text =
                        stringResource(
                            if (isDisliked) R.string.remove_dislike else R.string.dislike,
                        ),
                )
            },
            leadingContent = {
                Icon(
                    imageVector = if (isDisliked) Icons.Rounded.ThumbDown else Icons.Outlined.ThumbDown,
                    contentDescription = null,
                )
            },
            onClick = {
                val targetDisliked = !isDisliked
                if (playerConnection != null) {
                    playerConnection.setDislike(song.id, targetDisliked)
                } else {
                    syncUtils.dislikeSong(song.id, targetDisliked)
                }
                onDismiss()
                if (targetDisliked) {
                    showDislikeUndoSnackbar(
                        scope = snackbarScope,
                        snackbarHostState = snackbarHostState,
                        message = dislikedTrackText,
                        undoLabel = undoText,
                        onUndo = {
                            if (playerConnection != null) {
                                playerConnection.setDislike(song.id, false)
                            } else {
                                syncUtils.dislikeSong(song.id, false)
                            }
                        },
                    )
                }
            },
            index = if (!isLocalSong) 2 else 1,
            count = sectionCount,
        )

        if (playerConnection != null && primaryArtist != null) {
            NewMenuItem(
                headlineContent = {
                    Text(
                        text =
                            stringResource(
                                if (isMarkedAi) {
                                    R.string.ai_content_filter_unmark_artist
                                } else {
                                    R.string.ai_content_filter_mark_artist
                                },
                            ),
                    )
                },
                leadingContent = {
                    Icon(
                        painter = painterResource(if (isMarkedAi) R.drawable.block else R.drawable.auto_awesome),
                        contentDescription = null,
                    )
                },
                onClick = {
                    val targetMarked = !isMarkedAi
                    if (targetMarked) {
                        playerConnection.markArtistAsAi(primaryArtist.id, primaryArtist.name)
                    } else {
                        playerConnection.unmarkArtistAsAi(primaryArtist.id, primaryArtist.name)
                    }
                    onDismiss()
                    if (targetMarked) {
                        showDislikeUndoSnackbar(
                            scope = snackbarScope,
                            snackbarHostState = snackbarHostState,
                            message = markedArtistText,
                            undoLabel = undoText,
                            onUndo = {
                                playerConnection.unmarkArtistAsAi(primaryArtist.id, primaryArtist.name)
                            },
                        )
                    }
                },
                index = if (!isLocalSong) 3 else 2,
                count = sectionCount,
            )
        }
    }
}

@Composable
internal fun SongMenuSecondaryNavigationSection(
    song: Song,
    isLocalSong: Boolean,
    splitArtists: List<SongMenuSplitArtist>,
    albumId: String?,
    albumTitle: String?,
    rotationAnimation: Float,
    database: MusicDatabase,
    coroutineScope: CoroutineScope,
    context: Context,
    navController: NavController,
    onRotateRefetch: () -> Unit,
    onDismiss: () -> Unit,
    onShowSelectArtistDialog: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val menuState = LocalMenuState.current
    LaunchedEffect(song.id) {
        splitArtists.mapNotNull { it.originalArtist }.take(4).forEach { artist ->
            launch { SpotifyPageTargets.artistId(song.id, artist.id, artist.name, database) }
        }
        if (albumId != null) {
            launch { SpotifyPageTargets.albumId(song.id, albumId, albumTitle, splitArtists.firstOrNull()?.name, database) }
        }
    }

    val itemCount = 2 + (if (albumId != null) 1 else 0) + (if (!isLocalSong) 1 else 0)
    var rowIndex = 0
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentedItemGap),
    ) {
        MenuSegmentedGlassRow(
            title = stringResource(R.string.view_artist),
            iconResId = R.drawable.artist,
            onClick = {
                val artist = splitArtists.singleOrNull()?.originalArtist
                if (artist != null) {
                    openArtistPage(scope, context, database, navController, song.id, artist, onOpened = onDismiss)
                } else {
                    onShowSelectArtistDialog()
                }
            },
            index = rowIndex++,
            count = itemCount,
        )

        if (albumId != null) {
            MenuSegmentedGlassRow(
                title = stringResource(R.string.view_album),
                iconResId = R.drawable.album,
                onClick = {
                    scope.launch {
                        val target =
                            SpotifyPageTargets.albumId(
                                songId = song.id,
                                albumId = albumId,
                                albumTitle = albumTitle,
                                artistName = splitArtists.firstOrNull()?.name,
                                database = database,
                            )
                        if (target == null) {
                            Toast.makeText(context, R.string.page_not_found_on_youtube, Toast.LENGTH_SHORT).show()
                        } else {
                            navController.navigate("album/$target")
                            onDismiss()
                        }
                    }
                },
                index = rowIndex++,
                count = itemCount,
            )
        }

        MenuSegmentedGlassRow(
            title = stringResource(R.string.details),
            iconResId = R.drawable.ic_about,
            onClick = {
                menuState.show {
                    ShowMediaInfoContent(
                        videoId = song.id,
                        onDismiss = { menuState.dismiss() },
                    )
                }
            },
            index = rowIndex++,
            count = itemCount,
        )

        if (!isLocalSong) {
            MenuSegmentedGlassRow(
                title = stringResource(R.string.refetch),
                iconResId = R.drawable.sync,
                iconRotationZ = rotationAnimation,
                showArrow = false,
                onClick = {
                    onRotateRefetch()
                    coroutineScope.launch(Dispatchers.IO) {
                        YouTube.queue(listOf(song.id)).onSuccess {
                            val newSong = it.firstOrNull()
                            if (newSong != null) {
                                database.transaction {
                                    update(song, newSong.toMediaMetadata())
                                }
                            }
                        }
                    }
                },
                index = rowIndex,
                count = itemCount,
            )
        }
    }
}

@Composable
internal fun SongMenuQuickToolsSection(
    song: Song,
    isLocalSong: Boolean,
    playerConnection: PlayerConnection,
    onShowEditDialog: () -> Unit,
    onDismiss: () -> Unit,
) {
    val itemCount = if (!isLocalSong) 2 else 1
    MenuSurfaceSection {
        if (!isLocalSong) {
            NewMenuItem(
                headlineContent = { Text(text = stringResource(R.string.start_radio)) },
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.radio),
                        contentDescription = null,
                    )
                },
                onClick = {
                    onDismiss()
                    playerConnection.playQueue(YouTubeQueue.radio(song.toMediaMetadata()))
                },
                index = 0,
                count = itemCount,
            )
        }
        NewMenuItem(
            headlineContent = { Text(text = stringResource(R.string.edit)) },
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.edit),
                    contentDescription = null,
                )
            },
            onClick = onShowEditDialog,
            index = if (!isLocalSong) 1 else 0,
            count = itemCount,
        )
    }
}

internal fun openArtistPage(
    scope: CoroutineScope,
    context: Context,
    database: MusicDatabase,
    navController: NavController,
    songId: String,
    artist: ArtistEntity,
    onOpened: () -> Unit,
) {
    scope.launch {
        val target = SpotifyPageTargets.artistId(songId, artist.id, artist.name, database)
        if (target == null) {
            Toast.makeText(context, R.string.page_not_found_on_youtube, Toast.LENGTH_SHORT).show()
        } else {
            navController.navigate("artist/$target")
            onOpened()
        }
    }
}
