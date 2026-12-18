/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.innertube

import com.neui.yupipe.innertube.browse.BrowseAlbumOps
import com.neui.yupipe.innertube.browse.BrowseArtistOps
import com.neui.yupipe.innertube.browse.BrowseChartItemConverter
import com.neui.yupipe.innertube.browse.BrowseChartsOps
import com.neui.yupipe.innertube.browse.BrowseFeedOps
import com.neui.yupipe.innertube.browse.BrowseGenericOps
import com.neui.yupipe.innertube.browse.BrowseLibraryOps
import com.neui.yupipe.innertube.browse.BrowsePlaylistOps
import com.neui.yupipe.innertube.browse.BrowseTwoRowItemConverter
import com.neui.yupipe.innertube.models.AlbumItem
import com.neui.yupipe.innertube.models.BrowseEndpoint
import com.neui.yupipe.innertube.models.MusicResponsiveListItemRenderer
import com.neui.yupipe.innertube.models.MusicTwoRowItemRenderer
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.models.YTItem
import com.neui.yupipe.innertube.pages.AlbumPage
import com.neui.yupipe.innertube.pages.ArtistItemsContinuationPage
import com.neui.yupipe.innertube.pages.ArtistItemsPage
import com.neui.yupipe.innertube.pages.ArtistPage
import com.neui.yupipe.innertube.pages.BrowseResult
import com.neui.yupipe.innertube.pages.ChartsPage
import com.neui.yupipe.innertube.pages.ExplorePage
import com.neui.yupipe.innertube.pages.HistoryPage
import com.neui.yupipe.innertube.pages.HomePage
import com.neui.yupipe.innertube.pages.LibraryContinuationPage
import com.neui.yupipe.innertube.pages.LibraryPage
import com.neui.yupipe.innertube.pages.MoodAndGenres
import com.neui.yupipe.innertube.pages.PlaylistContinuationPage
import com.neui.yupipe.innertube.pages.PlaylistPage

object BrowseClient {
    var traceLogger: ((String) -> Unit)? = null

    suspend fun album(browseId: String, withSongs: Boolean = true): Result<AlbumPage> =
        BrowseAlbumOps.album(browseId, withSongs)

    suspend fun albumSongs(playlistId: String, album: AlbumItem? = null): Result<List<SongItem>> =
        BrowseAlbumOps.albumSongs(playlistId, album)

    suspend fun artist(browseId: String): Result<ArtistPage> =
        BrowseArtistOps.artist(browseId)

    suspend fun artistItems(endpoint: BrowseEndpoint): Result<ArtistItemsPage> =
        BrowseArtistOps.artistItems(endpoint)

    suspend fun artistItemsContinuation(continuation: String): Result<ArtistItemsContinuationPage> =
        BrowseArtistOps.artistItemsContinuation(continuation)

    suspend fun playlist(playlistId: String): Result<PlaylistPage> =
        BrowsePlaylistOps.playlist(playlistId)

    suspend fun playlistContinuation(continuation: String, playlistId: String? = null): Result<PlaylistContinuationPage> =
        BrowsePlaylistOps.playlistContinuation(continuation, playlistId)

    suspend fun home(continuation: String? = null, params: String? = null): Result<HomePage> =
        BrowseFeedOps.home(continuation, params)

    suspend fun explore(): Result<ExplorePage> = BrowseFeedOps.explore()

    suspend fun newReleaseAlbums(): Result<List<AlbumItem>> = BrowseFeedOps.newReleaseAlbums()

    suspend fun moodAndGenres(): Result<List<MoodAndGenres>> = BrowseFeedOps.moodAndGenres()

    suspend fun browse(browseId: String, params: String? = null): Result<BrowseResult> =
        BrowseGenericOps.browse(browseId, params)

    suspend fun library(browseId: String, tabIndex: Int = 0): Result<LibraryPage> =
        BrowseLibraryOps.library(browseId, tabIndex)

    suspend fun libraryContinuation(continuation: String): Result<LibraryContinuationPage> =
        BrowseLibraryOps.libraryContinuation(continuation)

    suspend fun libraryRecentActivity(): Result<LibraryPage> =
        BrowseLibraryOps.libraryRecentActivity()

    suspend fun getChartsPage(continuation: String? = null): Result<ChartsPage> =
        BrowseChartsOps.getChartsPage(continuation)

    suspend fun musicHistory(): Result<HistoryPage> = BrowseLibraryOps.musicHistory()

    internal fun convertToChartItem(renderer: MusicResponsiveListItemRenderer): YTItem? =
        BrowseChartItemConverter.convertToChartItem(renderer)

    internal fun convertMusicTwoRowItem(renderer: MusicTwoRowItemRenderer): YTItem? =
        BrowseTwoRowItemConverter.convertMusicTwoRowItem(renderer)
}
