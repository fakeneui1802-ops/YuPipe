/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.artist

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.neui.yupipe.constants.CONTENT_TYPE_ALBUM
import com.neui.yupipe.constants.CONTENT_TYPE_ARTIST
import com.neui.yupipe.constants.CONTENT_TYPE_HEADER
import com.neui.yupipe.constants.CONTENT_TYPE_LIST
import com.neui.yupipe.constants.CONTENT_TYPE_PLAYLIST
import com.neui.yupipe.constants.CONTENT_TYPE_SONG
import com.neui.yupipe.db.entities.Album
import com.neui.yupipe.db.entities.Artist
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.innertube.pages.ArtistPage
import com.neui.yupipe.ui.screens.artist.ArtistBlockState

internal const val ARTIST_KEY_SHIMMER = "shimmer"
internal const val ARTIST_KEY_HEADER = "header"
internal const val ARTIST_KEY_HERO_PAGER = "hero_pager"
internal const val ARTIST_KEY_ABOUT = "about"

@Immutable
data class ArtistUiState(
    val artistPage: ArtistPage? = null,
    val libraryArtist: Artist? = null,
    val librarySongs: List<Song> = emptyList(),
    val libraryAlbums: List<Album> = emptyList(),
    val blockState: ArtistBlockState = ArtistBlockState.Loading,
    val showLocal: Boolean = false,
)

@Immutable
data class ArtistActions(
    val onPlay: () -> Unit = {},
    val onShuffle: () -> Unit = {},
    val onRadio: () -> Unit = {},
    val onOpen: (String) -> Unit = {},
    val onMenu: (Any) -> Unit = {},
    val onBlock: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onShowLocal: (Boolean) -> Unit = {},
)

@Immutable
data class ArtistStatItemUiModel(
    val icon: ImageVector,
    val value: String,
    val contentDescription: String,
)
