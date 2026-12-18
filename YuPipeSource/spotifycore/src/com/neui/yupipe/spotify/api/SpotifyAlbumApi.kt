/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.spotify.api

import com.neui.yupipe.spotify.Spotify.SpotifyException
import com.neui.yupipe.spotify.auth.SpotifyProto
import com.neui.yupipe.spotify.models.SpotifyAlbum
import com.neui.yupipe.spotify.models.SpotifyPaging

object SpotifyAlbumApi {
    suspend fun album(albumId: String): Result<SpotifyAlbum> =
        runCatching {
            val cleanId = albumId.substringAfterLast(':').trim()
            val uri = "spotify:album:$cleanId"
            val raw = SpotifySpclientMetadata.fetchMetadata(listOf(uri))[uri]
                ?: throw SpotifyException(404, "Album metadata unavailable for $cleanId")
            val albumProto = SpotifyProto(raw)
            val album =
                SpotifySpclientMetadata.decodeMetadataAlbum(albumProto)
                    ?: throw SpotifyException(500, "Failed to decode album metadata for $cleanId")
            val trackUris =
                albumProto
                    .messages(11)
                    .flatMap { disc -> disc.messages(3) }
                    .mapNotNull { SpotifySpclientMetadata.gidUri("track", it.bytes(1)) }
            val hydrated = SpotifySpclientMetadata.hydrateTracks(trackUris)
            val tracks = trackUris.mapNotNull { hydrated[it] }
            album.copy(
                totalTracks = tracks.size.coerceAtLeast(album.totalTracks),
                tracks = SpotifyPaging(items = tracks, total = tracks.size),
            )
        }
}
