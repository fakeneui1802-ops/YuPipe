/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.menu.playlist

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.neui.yupipe.R
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.db.entities.Playlist
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.playback.queues.ListQueue
import com.neui.yupipe.ui.component.MenuSurfaceSection
import com.neui.yupipe.ui.component.NewAction
import com.neui.yupipe.ui.component.NewActionGrid
import com.neui.yupipe.ui.component.PlaylistListItem
import com.neui.yupipe.ui.component.YuPipeIconButton
import com.neui.yupipe.ui.theme.yupipeGlassCard

@Composable
internal fun PlaylistMenuHeader(
    playlist: Playlist,
    dbPlaylist: Playlist?,
    database: MusicDatabase,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .yupipeGlassCard(shape = RoundedCornerShape(28.dp)),
    ) {
        PlaylistListItem(
            playlist = playlist,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            trailingContent = {
                if (playlist.playlist.isEditable != true) {
                    YuPipeIconButton(
                        onClick = {
                            database.query {
                                dbPlaylist?.playlist?.toggleLike()?.let { update(it) }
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

@Composable
internal fun PlaylistMenuActionGrid(
    songs: List<Song>,
    playlist: Playlist,
    dbPlaylist: Playlist?,
    playerConnection: PlayerConnection,
    context: Context,
    onDismiss: () -> Unit,
) {
    val playText = stringResource(R.string.play)
    val shuffleText = stringResource(R.string.shuffle)
    val shareText = stringResource(R.string.share)

    val primaryActions =
        remember(
            songs,
            playText,
            shuffleText,
            shareText,
            playlist.playlist.name,
            dbPlaylist?.playlist?.browseId,
            onDismiss,
            playerConnection,
        ) {
            listOf(
                NewAction(
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.play),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    text = playText,
                    onClick = {
                        onDismiss()
                        if (songs.isNotEmpty()) {
                            playerConnection.playQueue(
                                ListQueue(
                                    title = playlist.playlist.name,
                                    items = songs.map(Song::toMediaItem),
                                ),
                            )
                        }
                    },
                ),
                NewAction(
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.shuffle),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    text = shuffleText,
                    onClick = {
                        onDismiss()
                        if (songs.isNotEmpty()) {
                            playerConnection.playQueue(
                                ListQueue(
                                    title = playlist.playlist.name,
                                    items = songs.shuffled().map(Song::toMediaItem),
                                ),
                            )
                        }
                    },
                ),
                NewAction(
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    text = shareText,
                    onClick = {
                        onDismiss()
                        val intent =
                            Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "https://music.youtube.com/playlist?list=${dbPlaylist?.playlist?.browseId}")
                            }
                        context.startActivity(Intent.createChooser(intent, null))
                    },
                ),
            )
        }

    MenuSurfaceSection {
        NewActionGrid(actions = primaryActions)
    }
}
