/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.home

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import com.neui.yupipe.constants.GridThumbnailHeight
import com.neui.yupipe.constants.HomeShelfThumbnailCornerRadius
import com.neui.yupipe.db.entities.Album
import com.neui.yupipe.db.entities.Artist
import com.neui.yupipe.db.entities.LocalItem
import com.neui.yupipe.db.entities.Playlist
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.extensions.togglePlayPause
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
import com.neui.yupipe.ui.component.AlbumGridItem
import com.neui.yupipe.ui.component.ArtistGridItem
import com.neui.yupipe.ui.component.MenuState
import com.neui.yupipe.ui.component.SongGridItem
import com.neui.yupipe.ui.component.YouTubeGridItem
import com.neui.yupipe.ui.haptics.rememberYuPipeHaptics
import com.neui.yupipe.ui.menu.AlbumMenu
import com.neui.yupipe.ui.menu.ArtistMenu
import com.neui.yupipe.ui.menu.SongMenu
import com.neui.yupipe.ui.menu.YouTubeAlbumMenu
import com.neui.yupipe.ui.menu.YouTubeArtistMenu
import com.neui.yupipe.ui.menu.YouTubePlaylistMenu
import com.neui.yupipe.ui.menu.YouTubeSongMenu
import com.neui.yupipe.ui.navigation.containerTransformSource
import com.neui.yupipe.ui.theme.yupipeClickable

@Composable
internal fun YouTubeGridItemWrapper(
    item: YTItem,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    visibleItems: List<YTItem>? = null,
    clickedIndex: Int = -1,
    sectionTitle: String? = null,
    cardWidth: Dp = GridThumbnailHeight,
    artistSize: Dp = GridThumbnailHeight,
) {
    val haptics = rememberYuPipeHaptics()
    val thumbnailHeight =
        when (item) {
            is ArtistItem -> artistSize
            else -> cardWidth
        }

    val currentMetadata = mediaMetadata()
    YouTubeGridItem(
        item = item,
        isActive = item.id in listOf(currentMetadata?.album?.id, currentMetadata?.id),
        isPlaying = isPlaying(),
        coroutineScope = scope,
        thumbnailRatio = 1f,
        thumbnailHeight = thumbnailHeight,
        thumbnailCornerRadius = HomeShelfThumbnailCornerRadius,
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
                .focusable()
                .yupipeClickable(
                    pressedScale = 0.96f,
                    onLongClick = {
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
                                        coroutineScope = scope,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            }
                        }
                    },
                    onClick = {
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
                    },
                ),
    )
}

@Composable
internal fun LocalGridItem(
    item: LocalItem,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
    cardWidth: Dp = GridThumbnailHeight,
    artistSize: Dp = GridThumbnailHeight,
) {
    val haptics = rememberYuPipeHaptics()
    when (item) {
        is Song -> {
            SongGridItem(
                song = item,
                thumbnailHeight = cardWidth,
                thumbnailCornerRadius = HomeShelfThumbnailCornerRadius,
                modifier =
                    modifier
                        .fillMaxWidth()
                        .focusable()
                        .yupipeClickable(
                            pressedScale = 0.96f,
                            onLongClick = {
                                haptics.longPress()
                                menuState.show {
                                    SongMenu(
                                        originalSong = item,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                            onClick = {
                                if (item.id == mediaMetadata()?.id) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(YouTubeQueue.radio(item.toMediaMetadata()))
                                }
                            },
                        ),
                isActive = item.id == mediaMetadata()?.id,
                isPlaying = isPlaying(),
            )
        }

        is Album -> {
            AlbumGridItem(
                album = item,
                isActive = item.id == mediaMetadata()?.album?.id,
                isPlaying = isPlaying(),
                coroutineScope = scope,
                thumbnailHeight = cardWidth,
                thumbnailCornerRadius = HomeShelfThumbnailCornerRadius,
                modifier =
                    modifier
                        .fillMaxWidth()
                        .containerTransformSource(
                            key = "album-${item.id}",
                            coverUrl = item.album.thumbnailUrl,
                        )
                        .focusable()
                        .yupipeClickable(
                            pressedScale = 0.96f,
                            onLongClick = {
                                haptics.longPress()
                                menuState.show {
                                    AlbumMenu(
                                        originalAlbum = item,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                            onClick = { navController.navigate("album/${item.id}") },
                        ),
            )
        }

        is Artist -> {
            ArtistGridItem(
                artist = item,
                thumbnailHeight = artistSize,
                modifier =
                    modifier
                        .fillMaxWidth()
                        .containerTransformSource(
                            key = "artist-${item.id}",
                            coverUrl = item.artist.thumbnailUrl,
                        )
                        .focusable()
                        .yupipeClickable(
                            pressedScale = 0.96f,
                            onLongClick = {
                                haptics.longPress()
                                menuState.show {
                                    ArtistMenu(
                                        originalArtist = item,
                                        coroutineScope = scope,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                            onClick = { navController.navigate("artist/${item.id}") },
                        ),
            )
        }

        is Playlist -> { /* Not displayed */ }
    }
}
