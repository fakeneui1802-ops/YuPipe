/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.search

import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.neui.yupipe.R
import com.neui.yupipe.db.entities.Album
import com.neui.yupipe.db.entities.Artist
import com.neui.yupipe.db.entities.Playlist
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.extensions.togglePlayPause
import com.neui.yupipe.models.MediaMetadata
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.playback.queues.ListQueue
import com.neui.yupipe.ui.component.AlbumListItem
import com.neui.yupipe.ui.component.ArtistListItem
import com.neui.yupipe.ui.component.EmptyPlaceholder
import com.neui.yupipe.ui.component.ItemLocalSourceBadge
import com.neui.yupipe.ui.component.MenuState
import com.neui.yupipe.ui.component.PlaylistListItem
import com.neui.yupipe.ui.component.YuPipeTrackRow
import com.neui.yupipe.ui.menu.SongMenu
import com.neui.yupipe.ui.navigation.containerTransformSource

internal fun LazyListScope.localSearchArtistBranch(
    artists: List<Artist>,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    items(
        items = artists.distinctBy { it.id },
        key = { it.id },
        contentType = { CONTENT_TYPE_LOCAL_SEARCH_ITEM },
    ) { artist ->
        LocalSearchArtistItem(
            artist = artist,
            navController = navController,
            onDismiss = onDismiss,
        )
    }
}
internal fun LazyListScope.localSearchPlaylistBranch(
    playlists: List<Playlist>,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    items(
        items = playlists.distinctBy { it.id },
        key = { it.id },
        contentType = { CONTENT_TYPE_LOCAL_SEARCH_ITEM },
    ) { playlist ->
        LocalSearchPlaylistItem(
            playlist = playlist,
            navController = navController,
            onDismiss = onDismiss,
        )
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LazyItemScope.LocalSearchSongItem(
    song: Song,
    allSongs: List<Song>,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    playerConnection: PlayerConnection,
    navController: NavController,
    menuState: MenuState,
    onDismiss: () -> Unit,
    isFromCache: Boolean,
    context: Context,
) {
    YuPipeTrackRow(
        song = song,
        onClick = {
            if (song.id == mediaMetadata?.id) {
                playerConnection.player.togglePlayPause()
            } else {
                val songs = allSongs.map { it.toMediaItem() }
                playerConnection.playQueue(
                    ListQueue(
                        title = context.getString(R.string.queue_searched_songs),
                        items = songs,
                        startIndex = songs.indexOfFirst { it.mediaId == song.id },
                    ),
                )
            }
        },
        onLongClick = {
            menuState.show {
                SongMenu(
                    originalSong = song,
                    navController = navController,
                    onDismiss = {
                        onDismiss()
                        menuState.dismiss()
                    },
                    isFromCache = isFromCache,
                )
            }
        },
        onMenuClick = {
            menuState.show {
                SongMenu(
                    originalSong = song,
                    navController = navController,
                    onDismiss = {
                        onDismiss()
                        menuState.dismiss()
                    },
                    isFromCache = isFromCache,
                )
            }
        },
        showInLibraryIcon = true,
        sourceBadge = { ItemLocalSourceBadge() },
        isActive = song.id == mediaMetadata?.id,
        isPlaying = isPlaying,
        modifier = Modifier.animateItem(),
    )
}
@Composable
internal fun LazyItemScope.LocalSearchAlbumItem(
    album: Album,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    AlbumListItem(
        album = album,
        isActive = album.id == mediaMetadata?.album?.id,
        isPlaying = isPlaying,
        badges = { ItemLocalSourceBadge() },
        modifier =
            Modifier
                .containerTransformSource(
                    key = "album-${album.id}",
                    coverUrl = album.album.thumbnailUrl,
                )
                .clickable {
                    onDismiss()
                    navController.navigate("album/${album.id}")
                }.animateItem(),
    )
}
@Composable
internal fun LazyItemScope.LocalSearchArtistItem(
    artist: Artist,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    ArtistListItem(
        artist = artist,
        modifier =
            Modifier
                .containerTransformSource(
                    key = "artist-${artist.id}",
                    coverUrl = artist.artist.thumbnailUrl,
                )
                .clickable {
                    onDismiss()
                    navController.navigate("artist/${artist.id}")
                }.animateItem(),
    )
}
@Composable
internal fun LazyItemScope.LocalSearchPlaylistItem(
    playlist: Playlist,
    navController: NavController,
    onDismiss: () -> Unit,
) {
    PlaylistListItem(
        playlist = playlist,
        badges = { ItemLocalSourceBadge() },
        modifier =
            Modifier
                .containerTransformSource(
                    key = "playlist-${playlist.id}",
                    coverUrl = playlist.thumbnails.firstOrNull(),
                )
                .clickable {
                    onDismiss()
                    navController.navigate("local_playlist/${playlist.id}")
                }.animateItem(),
    )
}
internal fun LazyListScope.localSearchEmptyItem() {
    item(key = KEY_LOCAL_SEARCH_EMPTY) {
        EmptyPlaceholder(
            icon = R.drawable.ic_search,
            text = stringResource(R.string.no_results_found),
        )
    }
}
