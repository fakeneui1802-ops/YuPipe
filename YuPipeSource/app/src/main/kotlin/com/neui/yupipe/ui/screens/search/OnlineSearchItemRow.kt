/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.neui.yupipe.R
import com.neui.yupipe.extensions.togglePlayPause
import com.neui.yupipe.innertube.models.AlbumItem
import com.neui.yupipe.innertube.models.ArtistItem
import com.neui.yupipe.innertube.models.PlaylistItem
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.models.YTItem
import com.neui.yupipe.models.MediaMetadata
import com.neui.yupipe.models.toMediaMetadata
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.playback.queues.YouTubeQueue
import com.neui.yupipe.ui.component.LocalMenuState
import com.neui.yupipe.ui.component.MenuState
import com.neui.yupipe.ui.component.YouTubeListItem
import com.neui.yupipe.ui.haptics.YuPipeHaptics
import com.neui.yupipe.ui.haptics.rememberYuPipeHaptics
import com.neui.yupipe.ui.menu.YouTubeAlbumMenu
import com.neui.yupipe.ui.menu.YouTubeArtistMenu
import com.neui.yupipe.ui.menu.YouTubePlaylistMenu
import com.neui.yupipe.ui.menu.YouTubeSongMenu
import com.neui.yupipe.ui.navigation.containerTransformSource

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LazyItemScope.OnlineSearchItemRow(
    item: YTItem,
    navController: NavController,
    playerConnection: PlayerConnection,
    isPlaying: Boolean,
    mediaMetadata: MediaMetadata?,
    coroutineScope: CoroutineScope,
    modifier: Modifier = Modifier,
    menuState: MenuState = LocalMenuState.current,
    haptics: YuPipeHaptics = rememberYuPipeHaptics(),
) {
    val longClick = {
        haptics.longPress()
        menuState.show {
            when (item) {
                is SongItem -> {
                    YouTubeSongMenu(
                        song = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }

                is AlbumItem -> {
                    YouTubeAlbumMenu(
                        albumItem = item,
                        navController = navController,
                        onDismiss = menuState::dismiss,
                    )
                }

                is ArtistItem -> {
                    YouTubeArtistMenu(
                        artist = item,
                        onDismiss = menuState::dismiss,
                    )
                }

                is PlaylistItem -> {
                    YouTubePlaylistMenu(
                        playlist = item,
                        coroutineScope = coroutineScope,
                        onDismiss = menuState::dismiss,
                    )
                }
            }
        }
    }
    YouTubeListItem(
        item = item,
        viewCountText = (item as? SongItem)?.viewCountText,
        isActive =
            when (item) {
                is SongItem -> mediaMetadata?.id == item.id
                is AlbumItem -> mediaMetadata?.album?.id == item.id
                else -> false
            },
        isPlaying = isPlaying,
        trailingContent = {
            IconButton(
                onClick = longClick,
            ) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .containerTransformSource(
                    key =
                        when (item) {
                            is AlbumItem -> "album-${item.id}"
                            is ArtistItem -> "artist-${item.id}"
                            is PlaylistItem -> "playlist-${item.id}"
                            else -> null
                        },
                    coverUrl = item.thumbnail,
                )
                .combinedClickable(
                    onClick = {
                        when (item) {
                            is SongItem -> {
                                if (item.id == mediaMetadata?.id) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                                }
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
                    },
                    onLongClick = longClick,
                ).animateItem(),
    )
}
