/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import com.neui.yupipe.BuildConfig
import com.neui.yupipe.constants.UpdateChannel
import com.neui.yupipe.defaultUpdateChannel
import com.neui.yupipe.musicrecognition.MusicRecognitionRoute
import com.neui.yupipe.ui.component.glass.GlassState
import com.neui.yupipe.ui.component.glass.glassRoot
import com.neui.yupipe.ui.navigation.navigationEnterTransition
import com.neui.yupipe.ui.navigation.navigationExitTransition
import com.neui.yupipe.ui.navigation.navigationPopEnterTransition
import com.neui.yupipe.ui.navigation.navigationPopExitTransition
import com.neui.yupipe.ui.screens.Screens
import com.neui.yupipe.ui.screens.settings.NavigationTab
import com.neui.yupipe.ui.screens.settings.SettingsScreen
import com.neui.yupipe.ui.screens.settings.UpdateScreen
import com.neui.yupipe.ui.state.UpdateState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun NavigationHost(
    navController: NavHostController,
    topAppBarScrollBehavior: TopAppBarScrollBehavior,
    glassState: GlassState? = null,
    isGlassActive: () -> Boolean = { true },
    updateState: UpdateState,
    modifier: Modifier = Modifier,
    homeScrollConnection: NestedScrollConnection? = null,
    searchScrollConnection: NestedScrollConnection? = null,
    onClearUpdateBadge: () -> Unit = {},
    disableAnimations: Boolean = false,
    isTvDevice: Boolean = false,
    contentAreaFocusRequester: FocusRequester = remember { FocusRequester() },
    launchMusicRecognitionFromShortcut: Boolean = false,
    tabOpenedFromShortcut: NavigationTab? = null,
    defaultOpenTab: NavigationTab = NavigationTab.HOME,
    navigationItems: List<Screens> = remember(isTvDevice) {
        if (isTvDevice) Screens.TvMainScreens else Screens.MainScreens
    },
    @Suppress("UNUSED_PARAMETER") updateChannel: UpdateChannel = defaultUpdateChannel,
) {
    val topLevelScreens = remember(navigationItems) {
        navigationItems.map(Screens::route)
    }

    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavHost(
                navController = navController,
                startDestination =
                    if (launchMusicRecognitionFromShortcut) {
                        MusicRecognitionRoute
                    } else {
                        when (tabOpenedFromShortcut ?: defaultOpenTab) {
                            NavigationTab.HOME -> Screens.Home.route
                            NavigationTab.LIBRARY -> Screens.Library.route
                            else -> Screens.Home.route
                        }
                    },
                enterTransition = {
                    navigationEnterTransition(
                        disableAnimations = disableAnimations,
                        topLevelScreens = topLevelScreens,
                    )
                },
                exitTransition = {
                    navigationExitTransition(
                        disableAnimations = disableAnimations,
                        topLevelScreens = topLevelScreens,
                    )
                },
                popEnterTransition = {
                    navigationPopEnterTransition(
                        disableAnimations = disableAnimations,
                        topLevelScreens = topLevelScreens,
                    )
                },
                popExitTransition = {
                    navigationPopExitTransition(
                        disableAnimations = disableAnimations,
                        topLevelScreens = topLevelScreens,
                    )
                },
                modifier =
                    modifier
                        .then(if (glassState != null) Modifier.glassRoot(glassState, isGlassActive) else Modifier)
                        .then(
                            if (isTvDevice) {
                                Modifier
                                    .focusRequester(contentAreaFocusRequester)
                                    .focusGroup()
                                    .focusable()
                            } else {
                                Modifier
                            },
                        ).nestedScroll(
                            topAppBarScrollBehavior.nestedScrollConnection,
                        ),
            ) {
                if (BuildConfig.UPDATER_AVAILABLE) {
                    yupipeComposable(
                        route = "settings/update?autostart={autostart}&download={download}",
                        arguments =
                            listOf(
                                navArgument("autostart") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                },
                                navArgument("download") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                },
                            ),
                    ) { backStackEntry ->
                        val autostart = backStackEntry.arguments?.let { args ->
                            val raw = args.getString("autostart") ?: args.getString("download")
                            raw == "1" || raw.equals("true", ignoreCase = true)
                        } ?: false

                        UpdateScreen(
                            navController = navController,
                            onUpToDate = onClearUpdateBadge,
                            autostart = autostart,
                        )
                    }
                }

                yupipeComposable("settings") {
                    SettingsScreen(
                        navController = navController,
                        updateState = updateState,
                        onClearUpdateBadge = onClearUpdateBadge,
                    )
                }

                navigationBuilder(
                    navController,
                    topAppBarScrollBehavior,
                    updateState,
                    disableAnimations,
                    homeScrollConnection = homeScrollConnection,
                    searchScrollConnection = searchScrollConnection,
                )
            }
        }
    }
}