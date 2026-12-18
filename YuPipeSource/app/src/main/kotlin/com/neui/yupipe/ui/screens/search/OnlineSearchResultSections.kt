/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.search

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neui.yupipe.R
import com.neui.yupipe.constants.ListThumbnailSize
import com.neui.yupipe.constants.YuPipeThumbnailCornerRadius
import com.neui.yupipe.innertube.pages.SearchSummary
import com.neui.yupipe.spotify.SpotifyMapper
import com.neui.yupipe.spotify.models.SpotifyAlbum
import com.neui.yupipe.spotify.models.SpotifyArtist
import com.neui.yupipe.spotify.models.SpotifyPlaylist
import com.neui.yupipe.spotify.models.SpotifyTrack
import com.neui.yupipe.ui.component.EmptyPlaceholder
import com.neui.yupipe.ui.component.ItemExplicitBadge
import com.neui.yupipe.ui.component.ItemSpotifySourceBadge
import com.neui.yupipe.ui.component.ItemThumbnail
import com.neui.yupipe.ui.component.ListItem
import com.neui.yupipe.ui.component.shimmer.ListItemPlaceHolder
import com.neui.yupipe.ui.component.shimmer.ShimmerHost
import com.neui.yupipe.ui.haptics.rememberYuPipeHaptics
import com.neui.yupipe.ui.navigation.containerTransformSource
import com.neui.yupipe.utils.joinByBullet
import com.neui.yupipe.utils.makeTimeString

@Composable
internal fun OnlineSearchSectionHeader(
    summary: SearchSummary,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text =
                when {
                    summary.isTopResults -> stringResource(R.string.top_results)
                    summary.title.isBlank() -> stringResource(R.string.search_section_other)
                    else -> summary.title
                },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
internal fun OnlineSearchLoadingBlock() {
    ShimmerHost {
        repeat(3) {
            ListItemPlaceHolder()
        }
    }
}

@Composable
internal fun OnlineSearchEmptyBlock() {
    EmptyPlaceholder(
        icon = R.drawable.ic_search,
        text = stringResource(R.string.no_results_found),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SpotifySearchTrackRow(
    track: SpotifyTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = rememberYuPipeHaptics()
    val subtitle =
        joinByBullet(
            track.artists.joinToString { it.name },
            makeTimeString(track.durationMs.toLong(), context),
        )
    ListItem(
        title = track.name,
        subtitle = subtitle,
        badges = {
            ItemSpotifySourceBadge()
            if (track.explicit) ItemExplicitBadge()
        },
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = SpotifyMapper.getTrackThumbnailMedium(track),
                isActive = isActive,
                isPlaying = isPlaying,
                shape = RoundedCornerShape(YuPipeThumbnailCornerRadius),
                modifier = Modifier.size(ListThumbnailSize),
            )
        },
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier.combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.longPress()
                    onMenuClick()
                },
            ),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SpotifySearchAlbumRow(
    album: SpotifyAlbum,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYuPipeHaptics()
    val thumbnailUrl = SpotifyMapper.getAlbumThumbnail(album)
    ListItem(
        title = album.name,
        subtitle = joinByBullet(album.artists.joinToString { it.name }, album.releaseDate?.take(4)),
        badges = {
            ItemSpotifySourceBadge()
        },
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = thumbnailUrl,
                isActive = false,
                isPlaying = false,
                shape = RoundedCornerShape(YuPipeThumbnailCornerRadius),
                modifier = Modifier.size(ListThumbnailSize),
            )
        },
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .containerTransformSource(
                    key = "spotify_album-${album.id}",
                    coverUrl = thumbnailUrl,
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptics.longPress()
                        onMenuClick()
                    },
                ),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SpotifySearchArtistRow(
    artist: SpotifyArtist,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYuPipeHaptics()
    ListItem(
        title = artist.name,
        subtitle = stringResource(R.string.spotify_integration),
        badges = {
            ItemSpotifySourceBadge()
        },
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = SpotifyMapper.getArtistThumbnail(artist),
                isActive = false,
                isPlaying = false,
                shape = CircleShape,
                modifier = Modifier.size(ListThumbnailSize),
            )
        },
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier.combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.longPress()
                    onMenuClick()
                },
            ),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SpotifySearchPlaylistRow(
    playlist: SpotifyPlaylist,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYuPipeHaptics()
    val thumbnailUrl = SpotifyMapper.getPlaylistThumbnail(playlist)
    val trackCount = playlist.tracks?.total ?: 0
    val countText = if (trackCount > 0) pluralStringResource(R.plurals.n_track, trackCount, trackCount) else null
    ListItem(
        title = playlist.name,
        subtitle = joinByBullet(playlist.owner?.displayName, countText),
        badges = {
            ItemSpotifySourceBadge()
        },
        thumbnailContent = {
            ItemThumbnail(
                thumbnailUrl = thumbnailUrl,
                isActive = false,
                isPlaying = false,
                shape = RoundedCornerShape(YuPipeThumbnailCornerRadius),
                modifier = Modifier.size(ListThumbnailSize),
            )
        },
        trailingContent = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    contentDescription = null,
                )
            }
        },
        modifier =
            modifier
                .containerTransformSource(
                    key = "spotify_playlist-${playlist.id}",
                    coverUrl = thumbnailUrl,
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptics.longPress()
                        onMenuClick()
                    },
                ),
    )
}
