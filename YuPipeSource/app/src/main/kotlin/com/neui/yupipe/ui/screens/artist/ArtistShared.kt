/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.artist

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.neui.yupipe.R
import com.neui.yupipe.constants.CONTENT_TYPE_ALBUM
import com.neui.yupipe.constants.CONTENT_TYPE_ARTIST
import com.neui.yupipe.constants.CONTENT_TYPE_PLAYLIST
import com.neui.yupipe.constants.CONTENT_TYPE_SONG
import com.neui.yupipe.innertube.models.AlbumItem
import com.neui.yupipe.innertube.models.ArtistItem
import com.neui.yupipe.innertube.models.PlaylistItem
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.models.WatchEndpoint
import com.neui.yupipe.innertube.models.YTItem
import com.neui.yupipe.models.MediaMetadata
import com.neui.yupipe.models.toMediaMetadata
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.playback.queues.YouTubeQueue
import com.neui.yupipe.ui.component.MenuState
import com.neui.yupipe.ui.component.YuPipeBackButton
import com.neui.yupipe.ui.menu.YouTubeAlbumMenu
import com.neui.yupipe.ui.menu.YouTubeArtistMenu
import com.neui.yupipe.ui.menu.YouTubePlaylistMenu
import com.neui.yupipe.ui.menu.YouTubeSongMenu
import com.neui.yupipe.ui.utils.backToMain

@Composable
fun TopAppBarBackButton(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    YuPipeBackButton(
        onClick = navController::navigateUp,
        onLongClick = navController::backToMain,
        modifier = modifier.padding(start = 8.dp),
    )
}

@Composable
fun ArtistBackButton(
    navController: NavController,
    modifier: Modifier = Modifier,
) = TopAppBarBackButton(navController = navController, modifier = modifier)

val YTItem.contentKey: String
    get() {
        val type =
            when (this) {
                is SongItem -> "song"
                is AlbumItem -> "album"
                is ArtistItem -> "artist"
                is PlaylistItem -> "playlist"
            }
        return "${type}_$id"
    }

val YTItem.contentType: Int
    get() =
        when (this) {
            is SongItem -> CONTENT_TYPE_SONG
            is AlbumItem -> CONTENT_TYPE_ALBUM
            is ArtistItem -> CONTENT_TYPE_ARTIST
            is PlaylistItem -> CONTENT_TYPE_PLAYLIST
        }

fun YTItem.isActive(mediaMetadata: MediaMetadata?): Boolean =
    when (this) {
        is SongItem -> mediaMetadata?.id == id
        is AlbumItem -> mediaMetadata?.album?.id == id
        else -> false
    }

fun isYTItemActive(
    item: YTItem,
    mediaMetadata: MediaMetadata?,
): Boolean = item.isActive(mediaMetadata)

@Composable
fun YTItemMenu(
    item: YTItem,
    navController: NavController,
    coroutineScope: CoroutineScope,
    onDismiss: () -> Unit,
) {
    when (item) {
        is SongItem -> {
            YouTubeSongMenu(
                song = item,
                navController = navController,
                onDismiss = onDismiss,
            )
        }

        is AlbumItem -> {
            YouTubeAlbumMenu(
                albumItem = item,
                navController = navController,
                onDismiss = onDismiss,
            )
        }

        is ArtistItem -> {
            YouTubeArtistMenu(
                artist = item,
                onDismiss = onDismiss,
            )
        }

        is PlaylistItem -> {
            YouTubePlaylistMenu(
                playlist = item,
                coroutineScope = coroutineScope,
                onDismiss = onDismiss,
            )
        }
    }
}

fun showYTItemMenu(
    menuState: MenuState,
    item: YTItem,
    navController: NavController,
    coroutineScope: CoroutineScope,
) {
    menuState.show {
        YTItemMenu(
            item = item,
            navController = navController,
            coroutineScope = coroutineScope,
            onDismiss = menuState::dismiss,
        )
    }
}

fun onYTItemClick(
    item: YTItem,
    navController: NavController,
    playerConnection: PlayerConnection,
) {
    when (item) {
        is SongItem -> {
            playerConnection.playQueue(
                YouTubeQueue(
                    item.endpoint ?: WatchEndpoint(videoId = item.id),
                    item.toMediaMetadata(),
                ),
            )
        }

        is AlbumItem -> {
            navController.navigate("album/${item.id}")
        }

        is ArtistItem -> {
            navController.navigate("artist/${item.id}")
        }

        is PlaylistItem -> {
            navController.navigate("online_playlist/${item.id}")
        }
    }
}
