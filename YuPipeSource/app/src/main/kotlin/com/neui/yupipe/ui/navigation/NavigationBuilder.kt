/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.getValue
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.neui.yupipe.constants.SpotifyConnectedKey
import com.neui.yupipe.constants.UseSpotifyHomeKey
import com.neui.yupipe.musicrecognition.MusicRecognitionRoute
import com.neui.yupipe.ui.screens.Screens
import com.neui.yupipe.ui.screens.account.AccountScreen
import com.neui.yupipe.ui.screens.browse.BrowseScreen
import com.neui.yupipe.ui.screens.charts.ChartsScreen
import com.neui.yupipe.ui.screens.history.HistoryScreen
import com.neui.yupipe.ui.screens.home.HomeScreen
import com.neui.yupipe.ui.screens.library.LibraryScreen
import com.neui.yupipe.ui.screens.library.LocalSongScreen
import com.neui.yupipe.ui.screens.moodandgenres.MoodAndGenresScreen
import com.neui.yupipe.ui.screens.musicrecognition.MusicRecognitionScreen
import com.neui.yupipe.ui.screens.newrelease.NewReleaseScreen
import com.neui.yupipe.ui.screens.news.NewsScreen
import com.neui.yupipe.ui.screens.news.ViewNewsScreen
import com.neui.yupipe.ui.screens.search.OnlineSearchResult
import com.neui.yupipe.ui.screens.search.OnlineSearchResultArgument
import com.neui.yupipe.ui.screens.search.OnlineSearchResultRoute
import com.neui.yupipe.ui.screens.search.SearchScreen
import com.neui.yupipe.ui.screens.spotifyhome.SpotifyHomeScreen
import com.neui.yupipe.ui.screens.stats.route.StatsScreen
import com.neui.yupipe.ui.screens.recap.RecapRoute
import com.neui.yupipe.ui.state.UpdateState
import com.neui.yupipe.utils.rememberPreference


@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.navigationBuilder(
    navController: NavHostController,
    scrollBehavior: TopAppBarScrollBehavior,
    updateState: UpdateState,
    disableAnimations: Boolean = false,
    homeScrollConnection: NestedScrollConnection? = null,
    searchScrollConnection: NestedScrollConnection? = null,
) {
    yupipeComposable(Screens.Home.route) {
        val useSpotify by rememberPreference(UseSpotifyHomeKey, defaultValue = false)
        val spotifyConnected by rememberPreference(SpotifyConnectedKey, defaultValue = false)
        if (useSpotify && spotifyConnected) {
            SpotifyHomeScreen(navController, headerScrollConnection = homeScrollConnection)
        } else {
            HomeScreen(navController, headerScrollConnection = homeScrollConnection)
        }
    }

    yupipeComposable(Screens.Library.route) {
        LibraryScreen(navController, scrollBehavior = scrollBehavior)
    }
    yupipeComposable(Screens.Search.route) {
        SearchScreen(
            navController = navController,
            onSearchClick = {
                navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.set("openSearch", true)
            },
            headerScrollConnection = searchScrollConnection,
        )
    }
    yupipeComposable("local_songs") {
        LocalSongScreen(navController)
    }
    yupipeComposable("history") {
        HistoryScreen(navController)
    }
    yupipeComposable("stats") {
        StatsScreen(navController)
    }
    yupipeComposable("news") {
        NewsScreen(navController)
    }
    yupipeComposable(
        route = "view_news/{newsId}",
        arguments =
            listOf(
                navArgument("newsId") { type = NavType.StringType },
            ),
    ) {
        ViewNewsScreen(navController)
    }
    yupipeComposable(
        route = "year_in_music?year={year}",
        arguments =
            listOf(
                navArgument("year") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
    ) { backStackEntry ->
        val selectedYear = backStackEntry.arguments?.getInt("year")?.takeIf { it > 0 }
        RecapRoute(
            navController = navController,
            initialYear = selectedYear,
        )
    }
    yupipeComposable(MusicRecognitionRoute) {
        MusicRecognitionScreen(navController)
    }
    yupipeComposable(Screens.MoodAndGenres.route) {
        MoodAndGenresScreen(navController)
    }
    yupipeComposable("account") {
        AccountScreen(navController, scrollBehavior)
    }
    yupipeComposable("new_release") {
        NewReleaseScreen(navController)
    }
    yupipeComposable("charts_screen") {
        ChartsScreen(navController)
    }
    yupipeComposable(
        route = "browse/{browseId}?params={params}",
        arguments =
            listOf(
                navArgument("browseId") {
                    type = NavType.StringType
                },
                navArgument("params") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) {
        BrowseScreen(
            navController,
            scrollBehavior,
            it.arguments?.getString("browseId"),
        )
    }
    yupipeComposable(
        route = OnlineSearchResultRoute,
        arguments =
            listOf(
                navArgument(OnlineSearchResultArgument) {
                    type = NavType.StringType
                },
            ),
    ) {
        OnlineSearchResult(navController)
    }

    mediaNavigationRoutes(navController, scrollBehavior)
    settingsNavigationRoutes(navController, updateState)
}
