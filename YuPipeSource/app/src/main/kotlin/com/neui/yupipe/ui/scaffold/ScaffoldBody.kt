/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.scaffold

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation.NavHostController
import com.neui.yupipe.LocalAnimationsDisabled
import com.neui.yupipe.constants.UpdateChannel
import com.neui.yupipe.ui.component.LocalMenuState
import com.neui.yupipe.ui.component.LocalYuPipePopupSheetHost
import com.neui.yupipe.ui.component.sheet.yupipeSheetBackdropRecession
import com.neui.yupipe.ui.navigation.NavigationHost
import com.neui.yupipe.ui.screens.recap.RecapTransitionState

@Composable
internal fun ScaffoldBody(
    navController: NavHostController,
    appState: ScaffoldAppState,
    scaffoldGlassState: ScaffoldGlassState,
    updateChannel: UpdateChannel,
    playerExpansionFraction: () -> Float = { 0f },
    modifier: Modifier = Modifier,
    disableAnimations: Boolean = LocalAnimationsDisabled.current,
) {
    val menuState = LocalMenuState.current
    val popupSheetHost = LocalYuPipePopupSheetHost.current
    // Discrete derived flag: composition re-runs only when the threshold flips,
    // while the continuous fraction itself stays in the draw phase below.
    val playerExpanded by remember(playerExpansionFraction, disableAnimations) {
        derivedStateOf {
            !disableAnimations && playerExpansionFraction().coerceIn(0f, 1f) > 0.9f
        }
    }

    NavigationHost(
        navController = navController,
        topAppBarScrollBehavior = appState.scrollController.topAppBarScrollBehavior,
        glassState = scaffoldGlassState.effectiveGlassState,
        isGlassActive = {
            if (disableAnimations) true else playerExpansionFraction() < 0.99f
        },
        updateState = appState.updateState,
        modifier = modifier
            .fillMaxSize()
            .yupipeSheetBackdropRecession(
                progressProvider = {
                    val playerProgress = if (disableAnimations) 0f else playerExpansionFraction().coerceIn(0f, 1f)
                    val menuProgress = if (disableAnimations) 0f else menuState.progressProvider().coerceIn(0f, 1f)
                    val popupProgress =
                        if (disableAnimations) 0f else (popupSheetHost?.progressProvider?.invoke() ?: 0f).coerceIn(0f, 1f)
                    val recapProgress = if (disableAnimations) 0f else RecapTransitionState.backdropProgress.coerceIn(0f, 1f)
                    maxOf(playerProgress, menuProgress, popupProgress, recapProgress)
                },
                alphaProvider = {
                    val playerProgress = if (disableAnimations) 0f else playerExpansionFraction().coerceIn(0f, 1f)
                    if (playerProgress > 0.9f) ((1f - playerProgress) / 0.1f).coerceIn(0f, 1f) else 1f
                },
                enabled = !disableAnimations,
                disableOffscreen = playerExpanded,
            )
            .graphicsLayer {
                val playerProgress = if (disableAnimations) 0f else playerExpansionFraction().coerceIn(0f, 1f)
                alpha = if (playerProgress > 0.9f) ((1f - playerProgress) / 0.1f).coerceIn(0f, 1f) else 1f
            },
        homeScrollConnection = appState.scrollController.homeScrollBehavior.nestedScrollConnection,
        searchScrollConnection = appState.scrollController.searchScrollBehavior.nestedScrollConnection,
        onClearUpdateBadge = { appState.updateViewModel.dismissUpdate() },
        disableAnimations = disableAnimations,
        isTvDevice = appState.isTvDevice,
        contentAreaFocusRequester = appState.searchState.contentAreaFocusRequester,
        launchMusicRecognitionFromShortcut = appState.launchMusicRecognitionFromShortcut,
        tabOpenedFromShortcut = appState.tabOpenedFromShortcut,
        defaultOpenTab = appState.defaultOpenTab,
        navigationItems = appState.navigationItems,
        updateChannel = updateChannel,
    )
}
