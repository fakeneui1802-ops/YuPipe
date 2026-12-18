/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.neui.yupipe.ui.screens.album.AlbumScreen
import com.neui.yupipe.ui.screens.album.SpotifyAlbumScreen
import com.neui.yupipe.ui.screens.artist.ArtistAlbumsScreen
import com.neui.yupipe.ui.screens.artist.ArtistItemsScreen
import com.neui.yupipe.ui.screens.artist.ArtistScreen
import com.neui.yupipe.ui.screens.artist.ArtistSongsScreen
import com.neui.yupipe.ui.screens.browse.YouTubeBrowseScreen
import com.neui.yupipe.ui.screens.library.SpotifyLikedSongsScreen
import com.neui.yupipe.ui.screens.playlist.AutoPlaylistScreen
import com.neui.yupipe.ui.screens.playlist.CachePlaylistScreen
import com.neui.yupipe.ui.screens.playlist.LocalPlaylistScreen
import com.neui.yupipe.ui.screens.playlist.OnlinePlaylistScreen
import com.neui.yupipe.ui.screens.playlist.SpotifyPlaylistScreen
import com.neui.yupipe.ui.screens.playlist.TopPlaylistScreen

private val ArtworkDetailPrefixes = listOf(
    "album/",
    "artist/",
    "spotify_album/",
    "local_playlist/",
    "online_playlist/",
    "spotify_playlist/",
    "auto_playlist/",
    "cache_playlist/",
    "top_playlist/",
)

internal fun isArtworkDetailRoute(route: String?): Boolean {
    if (route == null) return false
    val cleanRoute = route.substringBefore('?')
    return ArtworkDetailPrefixes.any { cleanRoute.startsWith(it) } ||
            cleanRoute in setOf(
        "album/{albumId}",
        "artist/{artistId}",
        "spotify_album/{albumId}",
        "local_playlist/{playlistId}",
        "online_playlist/{playlistId}",
        "spotify_playlist/{playlistId}",
        "auto_playlist/{playlist}",
        "cache_playlist/{playlist}",
        "top_playlist/{top}",
    )
}

@OptIn(ExperimentalMaterial3Api::class)
internal fun NavGraphBuilder.mediaNavigationRoutes(
    navController: NavHostController,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    yupipeComposable(
        route = "album/{albumId}",
        arguments =
            listOf(
                navArgument("albumId") {
                    type = NavType.StringType
                },
            ),
    ) {
        AlbumScreen(navController, scrollBehavior)
    }

    yupipeComposable(
        route = "artist/{artistId}",
        arguments =
            listOf(
                navArgument("artistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        ArtistScreen(navController, scrollBehavior)
    }
    yupipeComposable(
        route = "artist/{artistId}/songs",
        arguments =
            listOf(
                navArgument("artistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        ArtistSongsScreen(navController, scrollBehavior)
    }
    yupipeComposable(
        route = "artist/{artistId}/albums",
        arguments =
            listOf(
                navArgument("artistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        ArtistAlbumsScreen(navController, scrollBehavior)
    }
    yupipeComposable(
        route = "artist/{artistId}/items?browseId={browseId}&params={params}",
        arguments =
            listOf(
                navArgument("artistId") {
                    type = NavType.StringType
                },
                navArgument("browseId") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("params") {
                    type = NavType.StringType
                    nullable = true
                },
            ),
    ) {
        ArtistItemsScreen(navController, scrollBehavior)
    }

    yupipeComposable(
        route = "online_playlist/{playlistId}",
        arguments =
            listOf(
                navArgument("playlistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        OnlinePlaylistScreen(navController)
    }

    yupipeComposable(
        route = "local_playlist/{playlistId}",
        arguments =
            listOf(
                navArgument("playlistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        LocalPlaylistScreen(navController, scrollBehavior)
    }

    yupipeComposable(
        route = "spotify_playlist/{playlistId}",
        arguments =
            listOf(
                navArgument("playlistId") {
                    type = NavType.StringType
                },
            ),
    ) {
        SpotifyPlaylistScreen(navController, scrollBehavior)
    }

    yupipeComposable(
        route = "spotify_album/{albumId}",
        arguments =
            listOf(
                navArgument("albumId") {
                    type = NavType.StringType
                },
            ),
    ) {
        SpotifyAlbumScreen(navController, scrollBehavior)
    }

    yupipeComposable("spotify_liked_songs") {
        SpotifyLikedSongsScreen(navController, scrollBehavior)
    }

    yupipeComposable(
        route = "auto_playlist/{playlist}?tab={tab}",
        arguments =
            listOf(
                navArgument("playlist") {
                    type = NavType.StringType
                },
                navArgument("tab") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) {
        AutoPlaylistScreen(navController, scrollBehavior)
    }

    yupipeComposable(
        route = "cache_playlist/{playlist}",
        arguments =
            listOf(
                navArgument("playlist") {
                    type = NavType.StringType
                },
            ),
    ) {
        CachePlaylistScreen(navController)
    }

    yupipeComposable(
        route = "top_playlist/{top}",
        arguments =
            listOf(
                navArgument("top") {
                    type = NavType.StringType
                },
            ),
    ) {
        TopPlaylistScreen(navController, scrollBehavior)
    }

    yupipeComposable(
        route = "youtube_browse/{browseId}?params={params}",
        arguments =
            listOf(
                navArgument("browseId") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("params") {
                    type = NavType.StringType
                    nullable = true
                },
            ),
    ) {
        YouTubeBrowseScreen(navController)
    }
}

internal fun encodeNavigationParam(value: String): String =
    java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8.name())
        .replace("+", "%20")

internal fun buildYouTubeBrowseRoute(
    browseId: String,
    params: String? = null,
): String {
    val encodedBrowseId = encodeNavigationParam(browseId)
    val trimmedParams = params?.takeIf { it.isNotBlank() }
    return if (trimmedParams != null) {
        "youtube_browse/$encodedBrowseId?params=${encodeNavigationParam(trimmedParams)}"
    } else {
        "youtube_browse/$encodedBrowseId"
    }
}

internal fun buildBrowseRoute(
    browseId: String,
    params: String? = null,
): String {
    val encodedBrowseId = encodeNavigationParam(browseId)
    val validParams = params?.takeIf { it.isNotBlank() }
    return if (validParams != null) {
        "browse/$encodedBrowseId?params=${encodeNavigationParam(validParams)}"
    } else {
        "browse/$encodedBrowseId"
    }
}
