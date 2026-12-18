/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.neui.yupipe.innertube.YouTube
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.pages.PlaylistPage
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepLinkMediaRepository @Inject constructor() {
    suspend fun getAlbumSongs(playlistId: String): Result<List<SongItem>> =
        withContext(Dispatchers.IO) {
            YouTube.albumSongs(playlistId)
        }

    suspend fun getQueue(videoId: String, playlistId: String?): Result<List<SongItem>> =
        withContext(Dispatchers.IO) {
            YouTube.queue(listOf(videoId), playlistId)
        }

    suspend fun getPlaylist(playlistId: String): Result<PlaylistPage> =
        withContext(Dispatchers.IO) {
            YouTube.playlist(playlistId)
        }
}
