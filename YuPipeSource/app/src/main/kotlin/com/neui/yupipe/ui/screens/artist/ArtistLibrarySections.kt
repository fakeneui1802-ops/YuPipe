/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.artist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neui.yupipe.models.MediaMetadata
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.neui.yupipe.R
import com.neui.yupipe.constants.CONTENT_TYPE_ALBUM
import com.neui.yupipe.constants.CONTENT_TYPE_SONG
import com.neui.yupipe.db.entities.Album
import com.neui.yupipe.db.entities.Artist
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.extensions.togglePlayPause
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.playback.queues.ListQueue
import com.neui.yupipe.ui.component.LibraryAlbumGridItem
import com.neui.yupipe.ui.component.MenuState
import com.neui.yupipe.ui.component.NavigationTitle
import com.neui.yupipe.ui.component.RevealSeenState
import com.neui.yupipe.ui.component.YuPipeTrackRow
import com.neui.yupipe.ui.component.revealOnAppear
import com.neui.yupipe.ui.haptics.YuPipeHaptics
import com.neui.yupipe.ui.menu.SongMenu

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.artistLibrarySections(
    artistId: String,
    libraryArtist: Artist?,
    librarySongs: List<Song>,
    libraryAlbums: List<Album>,
    hideExplicit: Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    menuState: MenuState,
    haptics: YuPipeHaptics,
    coroutineScope: CoroutineScope,
    revealSeenState: RevealSeenState,
) {
    if (librarySongs.isNotEmpty()) {
        item {
            NavigationTitle(
                title = stringResource(R.string.songs),
                onClick = {
                    navController.navigate("artist/$artistId/songs")
                },
            )
        }

        val filteredLibrarySongs =
            if (hideExplicit) {
                librarySongs.filter { !it.song.explicit }
            } else {
                librarySongs
            }

        itemsIndexed(
            items = filteredLibrarySongs.take(5),
            key = { index, item -> "local_song_${item.id}_$index" },
            contentType = { _, _ -> CONTENT_TYPE_SONG },
        ) { index, song ->
            val unknownArtistLabel = stringResource(R.string.unknown_artist)
            YuPipeTrackRow(
                song = song,
                onClick = {
                    if (song.id == mediaMetadata?.id) {
                        playerConnection.player.togglePlayPause()
                    } else {
                        playerConnection.playQueue(
                            ListQueue(
                                title = libraryArtist?.artist?.name ?: unknownArtistLabel,
                                items = librarySongs.map { it.toMediaItem() },
                                startIndex = index,
                            ),
                        )
                    }
                },
                onLongClick = {
                    haptics.longPress()
                    menuState.show {
                        SongMenu(
                            originalSong = song,
                            navController = navController,
                            onDismiss = menuState::dismiss,
                        )
                    }
                },
                onMenuClick = {
                    menuState.show {
                        SongMenu(
                            originalSong = song,
                            navController = navController,
                            onDismiss = menuState::dismiss,
                        )
                    }
                },
                showInLibraryIcon = true,
                isActive = song.id == mediaMetadata?.id,
                isPlaying = isPlaying,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .animateItem(),
            )
        }

        // Show "View All" if more songs available
        if (filteredLibrarySongs.size > 5) {
            item {
                Surface(
                    onClick = {
                        navController.navigate("artist/$artistId/songs")
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.view_all),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    if (libraryAlbums.isNotEmpty()) {
        item {
            NavigationTitle(
                title = stringResource(R.string.albums),
                onClick = {
                    navController.navigate("artist/$artistId/albums")
                },
            )
        }

        item {
            val filteredLibraryAlbums =
                if (hideExplicit) {
                    libraryAlbums.filter { !it.album.explicit }
                } else {
                    libraryAlbums
                }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(
                    items = filteredLibraryAlbums,
                    key = { index, album -> "local_album_${album.id}_$index" },
                    contentType = { _, _ -> CONTENT_TYPE_ALBUM },
                ) { index, album ->
                    LibraryAlbumGridItem(
                        navController = navController,
                        menuState = menuState,
                        coroutineScope = coroutineScope,
                        album = album,
                        isActive = mediaMetadata?.album?.id == album.id,
                        isPlaying = isPlaying,
                        modifier =
                            Modifier
                                .revealOnAppear(
                                    key = "artist_local_${artistId}_${album.id}_$index",
                                    seenState = revealSeenState,
                                    delayMillis = minOf(index, 4) * 60,
                                )
                                .animateItem(),
                    )
                }
            }
        }
    }
}
