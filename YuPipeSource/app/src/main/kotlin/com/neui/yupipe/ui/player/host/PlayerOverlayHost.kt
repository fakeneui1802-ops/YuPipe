/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.player.host

import android.view.Window
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import com.neui.yupipe.constants.FloatingToolbarHeight
import com.neui.yupipe.constants.NavigationBarAnimationSpec
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.home.HomeViewModel
import com.neui.yupipe.home.launchHomeShuffle
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.ui.PlayerViewModel
import com.neui.yupipe.ui.component.BottomSheetState
import com.neui.yupipe.ui.component.glass.GlassState
import com.neui.yupipe.ui.main.LocalDatabase
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.ui.screens.Screens
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.system.SystemBarController
import com.neui.yupipe.ui.system.rememberPlayerBottomSheetState
import com.neui.yupipe.ui.theme.YdsInsets

@Composable
fun PlayerOverlayHost(
    navController: NavHostController,
    shouldShowNav: Boolean,
    isYearInMusic: Boolean,
    modifier: Modifier = Modifier,
    maxHeight: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    useRail: Boolean = false,
    glassState: GlassState? = null,
    blurNavBar: Boolean = true,
    blurRadius: Float = SettingsDimensions.BlurRadiusDefault,
    pureBlack: Boolean = false,
    playerViewModel: PlayerViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
    playerConnection: PlayerConnection? = LocalPlayerConnection.current,
    database: MusicDatabase? = LocalDatabase.current,
    systemBarController: SystemBarController? = null,
    window: Window? = null,
    sheetState: BottomSheetState = rememberPlayerBottomSheetState(
        maxHeight = maxHeight,
        bottomInset = bottomInset,
        shouldShowNav = shouldShowNav,
        useRail = useRail,
    ),
    aodModeLaunchRequestCount: Int = 0,
    onResetAodLaunchRequestCount: () -> Unit = {},
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    shouldShowHomeShuffleButton: Boolean = false,
    navigationItems: List<Screens> = Screens.MainScreens,
    navBackStackEntry: NavBackStackEntry? = null,
    handlePrimaryNavigationClick: (Screens, Boolean) -> Unit = { _, _ -> },
    onSearchItemDoubleClick: () -> Unit = {},
    disableAnimations: Boolean = false,
    navVisibleHeight: Dp = FloatingToolbarHeight,
    floatingToolbarBottomPadding: Dp = YdsInsets.floatingToolbarBottomPadding(),
    onExpansionFraction: (() -> Float) -> Unit = {},
    scrollVisibilityFactor: Float = 1f,
) {
    val playerExpansionAnimatable = remember { Animatable(0f) }
    val expansionFraction: () -> Float = remember { { playerExpansionAnimatable.value } }
    val isPlayerExpandedForZIndex by remember { derivedStateOf { playerExpansionAnimatable.value > 0.001f } }

    SideEffect {
        onExpansionFraction(expansionFraction)
    }

    val coroutineScope = rememberCoroutineScope()

    val onShuffleClick: (() -> Unit)? = remember(shouldShowHomeShuffleButton, coroutineScope, homeViewModel, playerConnection, database) {
        if (shouldShowHomeShuffleButton) {
            {
                launchHomeShuffle(
                    coroutineScope = coroutineScope,
                    homeViewModel = homeViewModel,
                    playerConnection = playerConnection,
                    database = database,
                )
            }
        } else {
            null
        }
    }

    PlayerEffectsCoordinator(
        playerViewModel = playerViewModel,
        playerConnection = playerConnection,
        navController = navController,
        sheetState = sheetState,
        playerExpansionAnimatable = playerExpansionAnimatable,
        window = window,
        systemBarController = systemBarController,
        useDarkTheme = useDarkTheme,
        aodModeLaunchRequestCount = aodModeLaunchRequestCount,
        onResetAodLaunchRequestCount = onResetAodLaunchRequestCount,
        isYearInMusic = isYearInMusic,
    )

    val bottomNavigationBarHeight by animateDpAsState(
        targetValue = if (shouldShowNav && !useRail) navVisibleHeight else 0.dp,
        animationSpec = if (disableAnimations) snap() else NavigationBarAnimationSpec,
        label = "",
    )

    val navSlideDistance = PlayerDockGeometry.navigationBarBottomOffset(
        floatingToolbarBottomPadding = floatingToolbarBottomPadding,
        navigationBarHeight = navVisibleHeight,
    )
    val dropState = rememberMiniPlayerDropState(
        navSlideDistance = navSlideDistance,
        scrollVisibilityFactor = scrollVisibilityFactor,
        bottomNavigationBarHeight = bottomNavigationBarHeight,
    )

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(if (isPlayerExpandedForZIndex) 2f else 0f),
        ) {
            ScopedPlayerSheet(
                playerViewModel = playerViewModel,
                playerConnection = playerConnection,
                navController = navController,
                bottomNavigationBarHeight = bottomNavigationBarHeight,
                dropState = dropState,
                glassState = glassState,
                pureBlack = pureBlack,
                blurRadius = blurRadius,
                useRail = useRail,
                onExpansionFractionChanged = { fraction ->
                    coroutineScope.launch {
                        playerExpansionAnimatable.snapTo(fraction)
                    }
                },
            )
        }

        PlayerDockHost(
            playerViewModel = playerViewModel,
            playerExpansionAnimatable = playerExpansionAnimatable,
            isPlayerExpandedForZIndex = isPlayerExpandedForZIndex,
            bottomNavigationBarHeight = bottomNavigationBarHeight,
            useRail = useRail,
            pureBlack = pureBlack,
            glassState = glassState,
            blurNavBar = blurNavBar,
            blurRadius = blurRadius,
            navVisibleHeight = navVisibleHeight,
            floatingToolbarBottomPadding = floatingToolbarBottomPadding,
            scrollVisibilityFactor = scrollVisibilityFactor,
            dropState = dropState,
            navigationItems = navigationItems,
            shouldShowHomeShuffleButton = shouldShowHomeShuffleButton,
            onShuffleClick = onShuffleClick,
            navController = navController,
            navBackStackEntry = navBackStackEntry,
            handlePrimaryNavigationClick = handlePrimaryNavigationClick,
            onSearchItemDoubleClick = onSearchItemDoubleClick,
        )
    }
}
