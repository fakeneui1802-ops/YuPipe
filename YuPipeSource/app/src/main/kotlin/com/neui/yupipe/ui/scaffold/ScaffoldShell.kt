/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.scaffold

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.valentinilk.shimmer.LocalShimmerTheme
import com.neui.yupipe.AnimationLevel
import com.neui.yupipe.LocalAnimationLevel
import com.neui.yupipe.LocalAnimationsDisabled
import com.neui.yupipe.LocalBlurDisabled
import com.neui.yupipe.LocalMarqueeEnabled
import com.neui.yupipe.LocalPlayerAwareWindowInsets
import com.neui.yupipe.LocalSettingsLayout
import com.neui.yupipe.SettingsLayout
import com.neui.yupipe.constants.CropThumbnailToSquareKey
import com.neui.yupipe.constants.DisableBlurKey
import com.neui.yupipe.constants.HomeBackgroundStyle
import com.neui.yupipe.constants.SearchSource
import com.neui.yupipe.constants.SwipeToSongKey
import com.neui.yupipe.constants.UpdateChannel
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.download.DownloadUtil
import com.neui.yupipe.home.effects.HomeBackgroundSettings
import com.neui.yupipe.home.effects.LocalHomeBackgroundStyle
import com.neui.yupipe.home.effects.ScreenBackground
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.playback.video.YouTubeVideoModeState
import com.neui.yupipe.ui.PlayerViewModel
import com.neui.yupipe.ui.component.BottomSheetPageState
import com.neui.yupipe.ui.component.LocalBottomSheetPageState
import com.neui.yupipe.ui.component.LocalMenuState
import com.neui.yupipe.ui.component.LocalYuPipePopupSheetHost
import com.neui.yupipe.ui.component.MenuState
import com.neui.yupipe.ui.component.YuPipePopupSheetHost
import com.neui.yupipe.ui.component.YuPipePopupSheetHostState
import com.neui.yupipe.ui.component.glass.GlassConfig
import com.neui.yupipe.ui.component.glass.LocalGlassConfig
import com.neui.yupipe.ui.component.glass.LocalGlassState
import com.neui.yupipe.ui.component.sheet.yupipeSheetBackdropRecession
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.utils.rememberPreference
import com.neui.yupipe.ui.component.shimmer.ShimmerTheme
import com.neui.yupipe.ui.component.splash.SplashConfig
import com.neui.yupipe.ui.component.splash.SplashOverlay
import com.neui.yupipe.ui.haptics.LocalYuPipeHaptics
import com.neui.yupipe.ui.main.LocalCropThumbnailToSquare
import com.neui.yupipe.ui.main.LocalDatabase
import com.neui.yupipe.ui.main.LocalDownloadUtil
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.ui.main.LocalPureBlack
import com.neui.yupipe.ui.main.LocalSnackbarHostState
import com.neui.yupipe.ui.main.LocalSwipeToSong
import com.neui.yupipe.ui.main.LocalSyncUtils
import com.neui.yupipe.ui.player.host.PlayerOverlayHost
import com.neui.yupipe.ui.player.video.LocalResolvedTrackVideo
import com.neui.yupipe.ui.player.video.VideoModeOverlay
import com.neui.yupipe.ui.player.video.rememberResolvedTrackVideo
import com.neui.yupipe.ui.system.SystemBarController
import com.neui.yupipe.ui.system.rememberBarScrollVisibility
import com.neui.yupipe.ui.theme.LocalScrollCurveSpec
import com.neui.yupipe.ui.theme.LocalScrollCurveViewport
import com.neui.yupipe.ui.theme.ScrollCurveSpec
import com.neui.yupipe.ui.theme.rememberScrollCurveViewport
import com.neui.yupipe.ui.theme.scrollCurveViewport
import com.neui.yupipe.ui.utils.LocalAppContentObscured
import com.neui.yupipe.ui.utils.LocalGlobalVisibility
import com.neui.yupipe.ui.utils.LocalPlayerIsExpanded
import com.neui.yupipe.utils.SyncUtils

@Composable
fun ScaffoldShell(
    activity: ComponentActivity,
    navController: NavHostController,
    database: MusicDatabase,
    downloadUtil: DownloadUtil,
    syncUtils: SyncUtils,
    playerConnection: PlayerConnection?,
    systemBarController: SystemBarController,
    playerViewModel: PlayerViewModel,
    bottomSheetPageState: BottomSheetPageState,
    menuState: MenuState,
    updateChannel: UpdateChannel,
    isHomeScreenVisible: Boolean,
    playerExpansionFraction: () -> Float = { 0f },
    onExpansionFraction: (() -> Float) -> Unit,
    disableAnimations: Boolean,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    settingsLayout: SettingsLayout = SettingsLayout.LIST,
    marqueeEnabled: Boolean = true,
    scrollCurveEnabled: Boolean = true,
    splashEnabled: Boolean,
    useDarkTheme: Boolean,
    pureBlack: Boolean,
    homeBackgroundStyle: HomeBackgroundStyle,
    homeBackgroundParallaxEnabled: Boolean,
    homeBackgroundParallaxStrength: Float,
    homeBackgroundBrightness: Float,
    homeBackgroundDotGridWave: Boolean = false,
    contentAlpha: () -> Float,
    contentMounted: Boolean,
    contentVisible: Boolean,
    onPrewarmStart: () -> Unit,
    onBurstStart: () -> Unit,
    splashDone: Boolean,
    onSplashDismiss: () -> Unit,
    pendingIntent: Intent?,
    onClearPendingIntent: () -> Unit,
    pendingBackupRestoreUri: Uri?,
    onClearPendingBackupRestoreUri: () -> Unit,
    aodModeLaunchRequestCount: Int,
    onResetAodLaunchRequestCount: () -> Unit,
    onHandleIntent: (Intent?, NavHostController) -> Unit,
) {
    val rootBackgroundColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surface
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(rootBackgroundColor),
    ) {
        val appState = rememberScaffoldAppState(
            activity = activity,
            navController = navController,
            playerViewModel = playerViewModel,
            updateChannel = updateChannel,
            maxHeight = maxHeight,
            pendingIntent = pendingIntent,
            onClearPendingIntent = onClearPendingIntent,
            onHandleIntent = onHandleIntent,
        )

        val isAppContentObscuredState = remember(playerExpansionFraction) {
            derivedStateOf { playerExpansionFraction() >= 0.99f }
        }

        val scaffoldGlassState = rememberScaffoldGlassState(blurNavBar = appState.blurNavBar)
        val (disableBlur) = rememberPreference(DisableBlurKey, false)
        val (swipeToSongEnabled) = rememberPreference(SwipeToSongKey, false)
        val (cropThumbnailToSquare) = rememberPreference(CropThumbnailToSquareKey, false)
        val glassConfig = remember(disableBlur, appState.blurRadius, disableAnimations) {
            GlassConfig(
                disableBlur = disableBlur,
                blurStrengthPx = (appState.blurRadius / SettingsDimensions.BlurRadiusDefault) * 25f,
                enableProgressiveBlur = !disableAnimations,
            )
        }

        val snackbarHostState = remember { SnackbarHostState() }
        val popupSheetHost = remember { YuPipePopupSheetHostState() }
        val scrollCurveSpec = remember(scrollCurveEnabled) { ScrollCurveSpec(enabled = scrollCurveEnabled) }
        val scrollCurveViewport = rememberScrollCurveViewport()

        CompositionLocalProvider(
            LocalYuPipeHaptics provides appState.yupipeHaptics,
            LocalHapticFeedback provides appState.customHaptic,
            LocalAnimationsDisabled provides disableAnimations,
            LocalAnimationLevel provides animationLevel,
            LocalSettingsLayout provides settingsLayout,
            LocalPureBlack provides pureBlack,
            LocalSwipeToSong provides swipeToSongEnabled,
            LocalCropThumbnailToSquare provides cropThumbnailToSquare,
            LocalBlurDisabled provides (scaffoldGlassState.effectiveGlassState == null),
            LocalGlassConfig provides glassConfig,
            LocalMarqueeEnabled provides marqueeEnabled,
            LocalScrollCurveSpec provides scrollCurveSpec,
            LocalScrollCurveViewport provides scrollCurveViewport,
            LocalHomeBackgroundStyle provides HomeBackgroundSettings(
                style = homeBackgroundStyle,
                parallaxEnabled = homeBackgroundParallaxEnabled,
                parallaxSensitivity = homeBackgroundParallaxStrength,
                brightness = homeBackgroundBrightness,
                dotGridWave = homeBackgroundDotGridWave,
            ),
            LocalDatabase provides database,
            LocalContentColor provides if (pureBlack) Color.White else contentColorFor(MaterialTheme.colorScheme.surface),
            LocalPlayerConnection provides playerConnection,
            LocalPlayerAwareWindowInsets provides appState.playerAwareWindowInsets,
            LocalDownloadUtil provides downloadUtil,
            LocalShimmerTheme provides ShimmerTheme,
            LocalSyncUtils provides syncUtils,
            LocalSnackbarHostState provides snackbarHostState,
            LocalBottomSheetPageState provides bottomSheetPageState,
            LocalMenuState provides menuState,
            LocalYuPipePopupSheetHost provides popupSheetHost,
            LocalGlobalVisibility provides isHomeScreenVisible,
            LocalPlayerIsExpanded provides appState.playerBottomSheetState.isExpanded,
            LocalAppContentObscured provides isAppContentObscuredState,
        ) {
            ScreenBackground(
                isVisible = LocalGlobalVisibility.current && contentVisible && !LocalAppContentObscured.current.value,
                modifier = Modifier.fillMaxSize(),
            )
            if (contentMounted || !splashEnabled) {
                Row(
                    modifier = Modifier
                        .graphicsLayer {
                            val alphaValue = contentAlpha()
                            alpha = alphaValue
                            translationY = (1f - alphaValue) * SplashConfig.Reveal.RISE_DP.dp.toPx()
                            compositingStrategy = CompositingStrategy.ModulateAlpha
                        }
                        .pointerInput(contentVisible) {
                            if (!contentVisible) {
                                awaitPointerEventScope {
                                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                                }
                            }
                        },
                ) {
                    val barScrollVisibility = rememberBarScrollVisibility()

                    ScaffoldNavigationRailChrome(
                        appState = appState,
                        glassState = scaffoldGlassState.effectiveGlassState,
                        disableAnimations = disableAnimations,
                        pureBlack = pureBlack,
                    )

                    Box(
                        modifier = Modifier.fillMaxSize().nestedScroll(barScrollVisibility.nestedScrollConnection),
                    ) {
                        ScaffoldChrome(
                            appState = appState,
                            navController = navController,
                            scaffoldGlassState = scaffoldGlassState,
                            pureBlack = pureBlack,
                            splashDone = splashDone,
                            disableAnimations = disableAnimations,
                        ) {
                            val snackbarHostState = remember { SnackbarHostState() }

        CompositionLocalProvider(LocalGlassState provides scaffoldGlassState.effectiveGlassState) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .scrollCurveViewport(scrollCurveViewport),
                                ) {
                                    ScaffoldBody(
                                        navController = navController,
                                        appState = appState,
                                        scaffoldGlassState = scaffoldGlassState,
                                        updateChannel = updateChannel,
                                        playerExpansionFraction = playerExpansionFraction,
                                    )
                                }
                            }
                        }

                        val isPlayerSheetBackdropActive by remember(menuState, popupSheetHost, disableAnimations) {
                            derivedStateOf {
                                if (disableAnimations) {
                                    false
                                } else {
                                    val menuProgress = menuState.progressProvider().coerceIn(0f, 1f)
                                    val popupProgress =
                                        (popupSheetHost.progressProvider?.invoke() ?: 0f).coerceIn(0f, 1f)
                                    maxOf(menuProgress, popupProgress) > 0.001f
                                }
                            }
                        }

                        val playerUiState by playerViewModel.uiState.collectAsStateWithLifecycle()
                        val resolvedVideo = rememberResolvedTrackVideo(
                            playerUiState,
                            forceTrackEnabled = YouTubeVideoModeState.isFullscreen,
                        )
                        CompositionLocalProvider(LocalResolvedTrackVideo provides resolvedVideo) {
                            PlayerOverlayHost(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .yupipeSheetBackdropRecession(
                                        progressProvider = {
                                            val menuProgress =
                                                if (disableAnimations) 0f else menuState.progressProvider().coerceIn(0f, 1f)
                                            val popupProgress =
                                                if (disableAnimations) {
                                                    0f
                                                } else {
                                                    (popupSheetHost.progressProvider?.invoke() ?: 0f).coerceIn(0f, 1f)
                                                }
                                            maxOf(menuProgress, popupProgress)
                                        },
                                        alphaProvider = { 1f },
                                        enabled = !disableAnimations,
                                        disableOffscreen = !isPlayerSheetBackdropActive,
                                    ),
                                navController = navController,
                                sheetState = appState.playerBottomSheetState,
                                shouldShowNav = appState.shouldShowNavigationBar,
                                isYearInMusic = appState.isYearInMusicScreen,
                                useRail = appState.useRail,
                                glassState = scaffoldGlassState.effectiveGlassState,
                                blurRadius = appState.blurRadius,
                                pureBlack = pureBlack,
                                playerViewModel = playerViewModel,
                                blurNavBar = appState.blurNavBar,
                                homeViewModel = appState.homeViewModel,
                                systemBarController = systemBarController,
                                window = activity.window,
                                aodModeLaunchRequestCount = aodModeLaunchRequestCount,
                                onResetAodLaunchRequestCount = onResetAodLaunchRequestCount,
                                useDarkTheme = useDarkTheme,
                                shouldShowHomeShuffleButton = appState.shouldShowHomeShuffleButton,
                                navigationItems = appState.navigationItems,
                                navBackStackEntry = appState.navBackStackEntry,
                                handlePrimaryNavigationClick = appState.handlePrimaryNavigationClick,
                                onSearchItemDoubleClick = {
                                    appState.searchState.onSearchSourceChange(SearchSource.ONLINE)
                                    appState.searchState.openSearch()
                                },
                                disableAnimations = disableAnimations,
                                navVisibleHeight = appState.navVisibleHeight,
                                floatingToolbarBottomPadding = appState.floatingToolbarBottomPadding,
                                onExpansionFraction = onExpansionFraction,
                                scrollVisibilityFactor = barScrollVisibility.scrollVisibilityFactor,
                            )

                            if (YouTubeVideoModeState.isFullscreen) {
                                VideoModeOverlay(
                                    playerViewModel = playerViewModel,
                                    onExitFullscreen = { YouTubeVideoModeState.exitFullscreen() },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }

                        CompositionLocalProvider(LocalGlassState provides scaffoldGlassState.effectiveGlassState) {
                            YuPipePopupSheetHost(state = popupSheetHost, modifier = Modifier.fillMaxSize())
                        }

                        GlobalDialogsHost(
                            navController = navController,
                            networkBannerState = appState.networkBannerState,
                            pendingBackupRestoreUri = pendingBackupRestoreUri,
                            onDismissBackupRestore = onClearPendingBackupRestoreUri,
                            splashDone = splashDone,
                            shouldShowTopBar = appState.shouldShowTopBar,
                            topInset = appState.topInset,
                            updateChannel = updateChannel,
                            coroutineScope = appState.coroutineScope,
                        )

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp),
                        )
                    }
                }
            }
            if (splashEnabled) {
                SplashOverlay(
                    isDark = useDarkTheme,
                    onBurstStart = onBurstStart,
                    onPrewarmStart = onPrewarmStart,
                    onDismiss = onSplashDismiss,
                )
            }
        }
    }
}
