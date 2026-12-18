/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.menu.album

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.neui.yupipe.R
import com.neui.yupipe.db.entities.Album
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.playback.queues.ListQueue
import com.neui.yupipe.ui.component.MenuSurfaceSection
import com.neui.yupipe.ui.component.NewMenuItem
import com.neui.yupipe.ui.menu.MenuSegmentedGlassRow
import com.neui.yupipe.ui.settings.SettingsDimensions

@Composable
internal fun AlbumMenuSecondaryNavigationSection(
    isLocalAlbum: Boolean,
    rotationAnimation: Float,
    onViewArtist: () -> Unit,
    onRefetch: () -> Unit,
) {
    val itemCount = if (!isLocalAlbum) 2 else 1
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentedItemGap),
    ) {
        MenuSegmentedGlassRow(
            title = stringResource(R.string.view_artist),
            iconResId = R.drawable.artist,
            onClick = onViewArtist,
            index = 0,
            count = itemCount,
        )

        if (!isLocalAlbum) {
            MenuSegmentedGlassRow(
                title = stringResource(R.string.refetch),
                iconResId = R.drawable.sync,
                iconRotationZ = rotationAnimation,
                showArrow = false,
                onClick = onRefetch,
                index = 1,
                count = itemCount,
            )
        }
    }
}

@Composable
internal fun AlbumMenuPlaybackAndPinSection(
    album: Album,
    songs: List<Song>,
    isInSpeedDial: Boolean,
    playerConnection: PlayerConnection,
    onToggleSpeedDial: () -> Unit,
    onDismiss: () -> Unit,
) {
    val actionCount = 3
    MenuSurfaceSection {
        NewMenuItem(
            headlineContent = { Text(text = stringResource(R.string.play)) },
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.play),
                    contentDescription = null,
                )
            },
            onClick = {
                onDismiss()
                if (songs.isNotEmpty()) {
                    playerConnection.playQueue(
                        ListQueue(
                            title = album.album.title,
                            items = songs.map(Song::toMediaItem),
                        ),
                    )
                }
            },
            index = 0,
            count = actionCount,
        )

        NewMenuItem(
            headlineContent = { Text(text = stringResource(R.string.shuffle)) },
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.shuffle),
                    contentDescription = null,
                )
            },
            onClick = {
                onDismiss()
                if (songs.isNotEmpty()) {
                    playerConnection.playQueue(
                        ListQueue(
                            title = album.album.title,
                            items = songs.shuffled().map(Song::toMediaItem),
                        ),
                    )
                }
            },
            index = 1,
            count = actionCount,
        )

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
            onClick = onToggleSpeedDial,
            index = 2,
            count = actionCount,
        )
    }
}
