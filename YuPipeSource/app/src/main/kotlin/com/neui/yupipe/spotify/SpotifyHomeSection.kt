/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.spotify

import androidx.compose.runtime.Immutable
import com.neui.yupipe.spotify.models.SpotifyAlbum
import com.neui.yupipe.spotify.models.SpotifyArtist
import com.neui.yupipe.spotify.models.SpotifyPlaylist
import com.neui.yupipe.spotify.models.SpotifyTrack

@Immutable
data class SpotifyHomeSection(
    val title: String,
    val type: SectionType,
    val tracks: List<SpotifyTrack> = emptyList(),
    val artists: List<SpotifyArtist> = emptyList(),
    val albums: List<SpotifyAlbum> = emptyList(),
    val playlists: List<SpotifyPlaylist> = emptyList()
)

enum class SectionType {
    TRACKS,
    ARTISTS,
    ALBUMS,
    PLAYLISTS
}
