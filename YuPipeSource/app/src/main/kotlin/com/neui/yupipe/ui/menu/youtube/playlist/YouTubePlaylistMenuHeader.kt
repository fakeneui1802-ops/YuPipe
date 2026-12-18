/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.menu.youtube.playlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.neui.yupipe.R
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.db.entities.Playlist
import com.neui.yupipe.db.entities.PlaylistEntity
import com.neui.yupipe.db.entities.PlaylistSongMap
import com.neui.yupipe.innertube.YouTube
import com.neui.yupipe.innertube.models.PlaylistItem
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.utils.completed
import com.neui.yupipe.models.toMediaMetadata
import com.neui.yupipe.ui.component.YouTubeListItem
import com.neui.yupipe.ui.component.YuPipeIconButton
import com.neui.yupipe.ui.theme.yupipeGlassCard

@Composable
internal fun YouTubePlaylistMenuHeader(
    playlist: PlaylistItem,
    songs: List<SongItem>,
    dbPlaylist: Playlist?,
    database: MusicDatabase,
    coroutineScope: CoroutineScope,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .yupipeGlassCard(shape = RoundedCornerShape(28.dp)),
    ) {
        YouTubeListItem(
            item = playlist,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            trailingContent = {
                if (playlist.id != "LM" && !playlist.isEditable) {
                    YuPipeIconButton(
                        onClick = {
                            if (dbPlaylist?.playlist == null) {
                                coroutineScope.launch(Dispatchers.IO) {
                                    val fetchedSongs =
                                        songs.ifEmpty {
                                            YouTube
                                                .playlist(playlist.id)
                                                .completed()
                                                .getOrNull()
                                                ?.songs
                                                .orEmpty()
                                        }
                                    database.withTransaction {
                                        val existingPlaylist = playlistEntityByBrowseId(playlist.id)
                                        val targetPlaylistId =
                                            if (existingPlaylist == null) {
                                                val playlistEntity =
                                                    PlaylistEntity(
                                                        name = playlist.title,
                                                        browseId = playlist.id,
                                                        thumbnailUrl = playlist.thumbnail,
                                                        isEditable = false,
                                                        remoteSongCount =
                                                            playlist.songCountText?.let {
                                                                Regex("""\d+""").find(it)?.value?.toIntOrNull()
                                                            },
                                                        playEndpointParams = playlist.playEndpoint?.params,
                                                        shuffleEndpointParams = playlist.shuffleEndpoint?.params,
                                                        radioEndpointParams = playlist.radioEndpoint?.params,
                                                    ).toggleLike()
                                                insert(playlistEntity)
                                                playlistEntityByBrowseId(playlist.id)?.id ?: playlistEntity.id
                                            } else {
                                                val refreshedPlaylist =
                                                    existingPlaylist.copy(
                                                        name = playlist.title,
                                                        browseId = playlist.id,
                                                        thumbnailUrl = playlist.thumbnail,
                                                        isEditable = playlist.isEditable,
                                                        remoteSongCount =
                                                            playlist.songCountText?.let {
                                                                Regex("""\d+""").find(it)?.value?.toIntOrNull()
                                                            },
                                                        playEndpointParams = playlist.playEndpoint?.params,
                                                        shuffleEndpointParams = playlist.shuffleEndpoint?.params,
                                                        radioEndpointParams = playlist.radioEndpoint?.params,
                                                    )
                                                update(
                                                    if (existingPlaylist.bookmarkedAt == null) {
                                                        refreshedPlaylist.toggleLike()
                                                    } else {
                                                        refreshedPlaylist
                                                    },
                                                )
                                                existingPlaylist.id
                                            }
                                        if (fetchedSongs.isNotEmpty()) {
                                            clearPlaylist(targetPlaylistId)
                                            fetchedSongs.forEach { song -> insert(song.toMediaMetadata()) }
                                            fetchedSongs
                                                .mapIndexed { index, song ->
                                                    PlaylistSongMap(
                                                        songId = song.id,
                                                        playlistId = targetPlaylistId,
                                                        position = index,
                                                        setVideoId = song.setVideoId,
                                                    )
                                                }.forEach(::insert)
                                        }
                                    }
                                }
                            } else {
                                database.transaction {
                                    val currentPlaylist = dbPlaylist.playlist
                                    update(currentPlaylist, playlist)
                                    update(currentPlaylist.toggleLike())
                                }
                            }
                        },
                    ) {
                        Icon(
                            painter =
                                painterResource(
                                    if (dbPlaylist?.playlist?.bookmarkedAt != null) {
                                        R.drawable.favorite
                                    } else {
                                        R.drawable.favorite_border
                                    },
                                ),
                            tint =
                                if (dbPlaylist?.playlist?.bookmarkedAt != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    LocalContentColor.current
                                },
                            contentDescription = null,
                        )
                    }
                }
            },
        )
    }
}
