/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.innertube.playback

import io.ktor.client.statement.HttpResponse
import com.neui.yupipe.innertube.models.BrowseEndpoint
import com.neui.yupipe.innertube.models.MediaInfo
import com.neui.yupipe.innertube.models.ServerQueue
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.models.WatchEndpoint
import com.neui.yupipe.innertube.models.YouTubeClient
import com.neui.yupipe.innertube.models.response.PlayerResponse
import com.neui.yupipe.innertube.network.AuthSessionStore
import com.neui.yupipe.innertube.network.PlaybackAuthState
import com.neui.yupipe.innertube.pages.NextResult
import com.neui.yupipe.innertube.pages.RelatedPage

interface YouTubePlayerFacade {
    suspend fun player(
        videoId: String,
        playlistId: String? = null,
        client: YouTubeClient,
        signatureTimestamp: Int? = null,
        poToken: String? = null,
        setLogin: Boolean = true,
        authState: PlaybackAuthState = AuthSessionStore.currentPlaybackAuthState(),
    ): Result<PlayerResponse>

    suspend fun registerPlayback(
        playlistId: String? = null,
        playbackTracking: String,
        cpn: String = PlayerTrackingOps.newCpn(),
        authState: PlaybackAuthState = AuthSessionStore.currentPlaybackAuthState(),
    ): Result<String>

    suspend fun pingAtr(
        atrUrl: String,
        cpn: String,
        authState: PlaybackAuthState = AuthSessionStore.currentPlaybackAuthState(),
    ): Result<HttpResponse>

    suspend fun pingWatchtime(
        watchtimeUrl: String,
        cpn: String,
        seconds: Long,
        final: Boolean = false,
        authState: PlaybackAuthState = AuthSessionStore.currentPlaybackAuthState(),
    ): Result<HttpResponse>

    suspend fun next(
        endpoint: WatchEndpoint,
        continuation: String? = null,
        followAutomixPreview: Boolean = true,
    ): Result<NextResult>

    suspend fun serverQueue(): Result<ServerQueue?>

    suspend fun lyrics(endpoint: BrowseEndpoint): Result<String?>

    suspend fun related(endpoint: BrowseEndpoint): Result<RelatedPage>

    suspend fun queue(
        videoIds: List<String>? = null,
        playlistId: String? = null,
    ): Result<List<SongItem>>

    suspend fun transcript(videoId: String): Result<String>

    suspend fun visitorData(): Result<String>

    suspend fun getMediaInfo(videoId: String): Result<MediaInfo>
}
