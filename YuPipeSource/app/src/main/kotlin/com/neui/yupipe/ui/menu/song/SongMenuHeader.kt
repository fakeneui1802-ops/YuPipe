/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.menu.song

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.core.net.toUri
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import com.neui.yupipe.R
import com.neui.yupipe.constants.LikeSource
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.playback.ExoDownloadService
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.ui.component.YuPipeIconButton
import com.neui.yupipe.ui.component.YuPipeTrackRow
import com.neui.yupipe.ui.menu.MenuSecondaryTileGrid
import com.neui.yupipe.ui.menu.MenuSecondaryTileItem
import com.neui.yupipe.ui.theme.yupipeGlassCard
import com.neui.yupipe.utils.LikeSourceResolver
import com.neui.yupipe.utils.SyncUtils
import com.neui.yupipe.utils.shareLocalAudio

@Composable
internal fun SongMenuHeader(
    song: Song,
    likeSource: LikeSource,
    isLiked: Boolean,
    database: MusicDatabase,
    syncUtils: SyncUtils,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .yupipeGlassCard(shape = RoundedCornerShape(28.dp)),
    ) {
        YuPipeTrackRow(
            song = song,
            showBadges = false,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            trailingContent = {
                YuPipeIconButton(
                    onClick = {
                        val s = song.song.localToggleLike(likeSource)
                        database.query {
                            update(s)
                        }
                        val spotifyId = if (LikeSourceResolver.isSpotifyId(s.id, s.isLocal)) s.id else null
                        syncUtils.likeSong(s, likeSource, spotifyId)
                    },
                ) {
                    Icon(
                        painter = painterResource(if (isLiked) R.drawable.favorite else R.drawable.favorite_border),
                        tint = if (isLiked) MaterialTheme.colorScheme.error else LocalContentColor.current,
                        contentDescription = null,
                    )
                }
            },
        )
    }
}

@Composable
internal fun SongMenuBentoTileGrid(
    song: Song,
    isLocalSong: Boolean,
    download: Download?,
    playerConnection: PlayerConnection,
    context: Context,
    onDismiss: () -> Unit,
    onShowChoosePlaylistDialog: () -> Unit,
) {
    val addToQueueText = stringResource(R.string.add_to_queue)
    val addToPlaylistText = stringResource(R.string.add_to_playlist)
    val shareText = stringResource(R.string.share)
    val downloadText = when (download?.state) {
        Download.STATE_COMPLETED -> stringResource(R.string.remove_download)
        Download.STATE_QUEUED, Download.STATE_DOWNLOADING -> stringResource(R.string.downloading)
        else -> stringResource(R.string.action_download)
    }

    val tileItems =
        remember(
            song,
            isLocalSong,
            download?.state,
            addToQueueText,
            addToPlaylistText,
            downloadText,
            shareText,
            context,
            onDismiss,
            playerConnection,
            onShowChoosePlaylistDialog,
        ) {
            listOf(
                MenuSecondaryTileItem(
                    iconResId = R.drawable.queue_music,
                    text = addToQueueText,
                    onClick = {
                        onDismiss()
                        playerConnection.addToQueue(song.toMediaItem())
                    },
                ),
                MenuSecondaryTileItem(
                    iconResId = R.drawable.playlist_add,
                    text = addToPlaylistText,
                    onClick = onShowChoosePlaylistDialog,
                ),
                MenuSecondaryTileItem(
                    iconResId = if (download?.state == Download.STATE_COMPLETED) R.drawable.offline else R.drawable.download,
                    text = downloadText,
                    enabled = !isLocalSong,
                    isLoading = !isLocalSong && (download?.state == Download.STATE_QUEUED || download?.state == Download.STATE_DOWNLOADING),
                    isError = !isLocalSong && download?.state == Download.STATE_COMPLETED,
                    onClick = {
                        when (download?.state) {
                            Download.STATE_COMPLETED,
                            Download.STATE_QUEUED,
                            Download.STATE_DOWNLOADING,
                            -> {
                                DownloadService.sendRemoveDownload(
                                    context,
                                    ExoDownloadService::class.java,
                                    song.id,
                                    false,
                                )
                            }

                            else -> {
                                val downloadRequest =
                                    DownloadRequest
                                        .Builder(song.id, song.id.toUri())
                                        .setCustomCacheKey(song.id)
                                        .setData(song.song.title.toByteArray())
                                        .build()
                                DownloadService.sendAddDownload(
                                    context,
                                    ExoDownloadService::class.java,
                                    downloadRequest,
                                    false,
                                )
                            }
                        }
                    },
                ),
                MenuSecondaryTileItem(
                    iconResId = R.drawable.ic_share,
                    text = shareText,
                    onClick = {
                        onDismiss()
                        if (isLocalSong) {
                            shareLocalAudio(context, song.id, song.format?.mimeType)
                        } else {
                            val intent =
                                Intent().apply {
                                    action = Intent.ACTION_SEND
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "https://music.youtube.com/watch?v=${song.id}",
                                    )
                                }
                            context.startActivity(Intent.createChooser(intent, null))
                        }
                    },
                ),
            )
        }

    MenuSecondaryTileGrid(items = tileItems)
}
