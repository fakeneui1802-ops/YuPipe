/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.onboarding.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.neui.yupipe.App.Companion.forgetAccount
import com.neui.yupipe.R
import com.neui.yupipe.constants.EnableMonochromeKey
import com.neui.yupipe.constants.EnableQobuzKey
import com.neui.yupipe.constants.HomeBackgroundStyle
import com.neui.yupipe.constants.MonochromeServersKey
import com.neui.yupipe.constants.PlaybackSource
import com.neui.yupipe.constants.QobuzAppIdKey
import com.neui.yupipe.constants.QobuzAppSecretKey
import com.neui.yupipe.constants.QobuzUserAuthTokenKey
import com.neui.yupipe.onboarding.OnboardingUiState
import com.neui.yupipe.spotify.SpotifyAccountViewModel
import com.neui.yupipe.ui.component.LocalPreferenceGroupPosition
import com.neui.yupipe.ui.component.PreferenceEntry
import com.neui.yupipe.ui.component.PreferenceGroupPosition
import com.neui.yupipe.ui.component.SwitchPreference
import com.neui.yupipe.ui.screens.audiolab.quality.MonochromeConfigSheet
import com.neui.yupipe.ui.screens.audiolab.quality.QobuzConfigSheet
import com.neui.yupipe.ui.screens.login.LoginScreen
import com.neui.yupipe.ui.screens.onboarding.components.ExpressivePageHeader
import com.neui.yupipe.ui.screens.onboarding.components.OnboardingContentMaxWidth
import com.neui.yupipe.ui.screens.settings.DarkMode
import com.neui.yupipe.ui.screens.settings.SpotifyLoginSheet
import com.neui.yupipe.ui.screens.settings.account.component.ExpressiveSegmentedRow
import com.neui.yupipe.ui.screens.settings.account.providers.TokenEditorDialog
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalYuPipeFontFamily
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.yupipeClickable
import com.neui.yupipe.ui.theme.yupipeGlassCard
import com.neui.yupipe.utils.PreferenceStore
import com.neui.yupipe.utils.dataStore
import com.neui.yupipe.utils.putLegacyPoToken
import com.neui.yupipe.utils.rememberPreference
import com.neui.yupipe.viewmodels.QobuzAccountViewModel

@Composable
internal fun CustomizationPage(
    uiState: OnboardingUiState,
    pageIndex: Int,
) {
    val page = uiState.pages[pageIndex]
    val context = LocalContext.current

    val spotifyAccountViewModel: SpotifyAccountViewModel = hiltViewModel()
    val spotifyState by spotifyAccountViewModel.uiState.collectAsStateWithLifecycle()

    val qobuzAccountViewModel: QobuzAccountViewModel = hiltViewModel()
    val qobuzAccountState by qobuzAccountViewModel.uiState.collectAsStateWithLifecycle()

    val homeViewModel: com.neui.yupipe.home.HomeViewModel = hiltViewModel()
    val accountNameFromViewModel by homeViewModel.accountName.collectAsStateWithLifecycle()
    val accountImageUrl by homeViewModel.accountImageUrl.collectAsStateWithLifecycle()

    val (accountNamePref, onAccountNameChange) = com.neui.yupipe.utils.rememberPreference(com.neui.yupipe.constants.AccountNameKey, "")
    val (accountEmail, onAccountEmailChange) = com.neui.yupipe.utils.rememberPreference(com.neui.yupipe.constants.AccountEmailKey, "")
    val (accountChannelHandle, onAccountChannelHandleChange) = com.neui.yupipe.utils.rememberPreference(com.neui.yupipe.constants.AccountChannelHandleKey, "")
    val (innerTubeCookie, onInnerTubeCookieChange) = com.neui.yupipe.utils.rememberPreference(com.neui.yupipe.constants.InnerTubeCookieKey, "")
    val (visitorData, onVisitorDataChange) = com.neui.yupipe.utils.rememberPreference(com.neui.yupipe.constants.VisitorDataKey, "")
    val (dataSyncId, onDataSyncIdChange) = com.neui.yupipe.utils.rememberPreference(com.neui.yupipe.constants.DataSyncIdKey, "")

    val isLoggedIn = remember(innerTubeCookie) {
        com.neui.yupipe.innertube.utils.hasYouTubeLoginCookie(innerTubeCookie)
    }

    val displayName = when {
        accountNameFromViewModel.isNotBlank() -> accountNameFromViewModel
        accountNamePref.isNotBlank() -> accountNamePref
        isLoggedIn -> stringResource(R.string.account)
        else -> stringResource(R.string.login)
    }

    val (darkMode, onDarkModeChange) = com.neui.yupipe.utils.rememberEnumPreference<DarkMode>(com.neui.yupipe.constants.DarkModeKey, defaultValue = DarkMode.AUTO)
    val (homeBackgroundStyle, onHomeBackgroundStyleChange) = com.neui.yupipe.utils.rememberEnumPreference<HomeBackgroundStyle>(com.neui.yupipe.constants.HomeBackgroundStyleKey, defaultValue = HomeBackgroundStyle.PIXEL_SNOW)

    val (useSpotifyHome, onUseSpotifyHomeChange) = com.neui.yupipe.utils.rememberPreference(com.neui.yupipe.constants.UseSpotifyHomeKey, false)

    val (playbackSource, onPlaybackSourceChange) = com.neui.yupipe.utils.rememberEnumPreference<PlaybackSource>(
        com.neui.yupipe.constants.PlaybackSourceKey,
        defaultValue = PlaybackSource.YT_MUSIC,
    )
    val (enableLossless, onEnableLosslessChange) = com.neui.yupipe.utils.rememberPreference(com.neui.yupipe.constants.EnableLosslessKey, defaultValue = false)
    val (enableMonochrome, onEnableMonochromeChange) = rememberPreference(EnableMonochromeKey, true)
    val (monochromeServers, onMonochromeServersChange) = rememberPreference(MonochromeServersKey, "")
    val (enableQobuz, onEnableQobuzChange) = rememberPreference(EnableQobuzKey, true)
    val (qobuzAppId, onQobuzAppIdChange) = rememberPreference(QobuzAppIdKey, "")
    val (qobuzAppSecret, onQobuzAppSecretChange) = rememberPreference(QobuzAppSecretKey, "")
    val (qobuzUserAuthToken, onQobuzUserAuthTokenChange) = rememberPreference(QobuzUserAuthTokenKey, "")

    var activeLosslessSheet by remember { mutableStateOf<String?>(null) }
    var showTokenEditor by remember { mutableStateOf(false) }
    var showSpotifyLogin by rememberSaveable { mutableStateOf(false) }
    var showWebViewLogin by remember { mutableStateOf(false) }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            showWebViewLogin = false
        }
    }

    val onLegacyPoTokenChange: (String) -> Unit = { value ->
        PreferenceStore.launchEdit(context.dataStore) {
            putLegacyPoToken(value)
        }
    }

    val lazyListState = rememberLazyListState()

    LazyColumn(
        state = lazyListState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = page.id.name, contentType = "header") {
            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                ExpressivePageHeader(
                    iconResId = page.iconResId,
                    titleResId = page.titleResId,
                    subtitleResId = page.subtitleResId,
                )
            }
        }

        item(key = "customization_group", contentType = "customizationGroup") {
            com.neui.yupipe.ui.component.PreferenceGroup(
                modifier = Modifier.widthIn(max = OnboardingContentMaxWidth).fillMaxWidth()
            ) {
                item {
                    OnboardingAccountCard(
                        isLoggedIn = isLoggedIn,
                        accountName = displayName,
                        accountHandle = accountChannelHandle.ifBlank { accountEmail },
                        accountImageUrl = accountImageUrl,
                        onLoginClick = { showWebViewLogin = true },
                        onTokenLoginClick = { showTokenEditor = true },
                        onLogoutClick = {
                            onInnerTubeCookieChange("")
                            forgetAccount(context, clearWebAuthSession = true)
                        },
                    )
                }

                item {
                    ExpressiveSegmentedRow(
                        icon = painterResource(if (useSpotifyHome) R.drawable.spotify_icon else R.drawable.yt_music_icon),
                        title = stringResource(R.string.home_screen_provider),
                        subtitle = stringResource(R.string.home_screen_provider_desc),
                        selectedValue = useSpotifyHome,
                        onValueSelected = { isSpotify ->
                            if (isSpotify && !spotifyState.isAuthenticated) {
                                showSpotifyLogin = true
                            } else {
                                onUseSpotifyHomeChange(isSpotify)
                            }
                        },
                    )
                }

                item {
                    com.neui.yupipe.ui.screens.settings.DarkModeSelector(
                        darkMode = darkMode,
                        onDarkModeChange = onDarkModeChange
                    )
                }

                item {
                    com.neui.yupipe.ui.screens.settings.HomeBackgroundSelector(
                        homeBackgroundStyle = homeBackgroundStyle,
                        onHomeBackgroundStyleChange = onHomeBackgroundStyleChange
                    )
                }

                item {
                    SwitchPreference(
                        title = { Text(stringResource(R.string.enable_lossless)) },
                        description = stringResource(R.string.monochrome_streaming_notice),
                        icon = { Icon(painterResource(R.drawable.album), null) },
                        checked = enableLossless || playbackSource == PlaybackSource.FLAC,
                        onCheckedChange = { enabled ->
                            onEnableLosslessChange(enabled)
                            onPlaybackSourceChange(if (enabled) PlaybackSource.FLAC else PlaybackSource.YT_MUSIC)
                        },
                    )
                }

                item(visible = enableLossless || playbackSource == PlaybackSource.FLAC) {
                    PreferenceEntry(
                        title = { Text(stringResource(R.string.provider_monochrome)) },
                        icon = { Icon(painterResource(R.drawable.graphic_eq), null) },
                        onClick = { activeLosslessSheet = "monochrome" },
                        showChevron = true,
                    )
                }

                item(visible = enableLossless || playbackSource == PlaybackSource.FLAC) {
                    PreferenceEntry(
                        title = { Text(stringResource(R.string.provider_qobuz)) },
                        description = qobuzAccountState.connectedEmail.takeIf { it.isNotBlank() },
                        icon = { Icon(painterResource(R.drawable.graphic_eq), null) },
                        onClick = { activeLosslessSheet = "qbdlx" },
                        showChevron = true,
                    )
                }
            }
        }
    }

    if (showTokenEditor) {
        TokenEditorDialog(
            innerTubeCookie = innerTubeCookie,
            visitorData = visitorData,
            dataSyncId = dataSyncId,
            accountNamePref = accountNamePref,
            accountEmail = accountEmail,
            accountChannelHandle = accountChannelHandle,
            onInnerTubeCookieChange = onInnerTubeCookieChange,
            onPoTokenChange = onLegacyPoTokenChange,
            onVisitorDataChange = onVisitorDataChange,
            onDataSyncIdChange = onDataSyncIdChange,
            onAccountNameChange = onAccountNameChange,
            onAccountEmailChange = onAccountEmailChange,
            onAccountChannelHandleChange = onAccountChannelHandleChange,
            onDismiss = { showTokenEditor = false },
        )
    }

    if (showSpotifyLogin) {
        SpotifyLoginSheet(
            uiState = spotifyState,
            onLoginWithEmail = spotifyAccountViewModel::loginWithEmail,
            onLoginWithPassword = spotifyAccountViewModel::loginWithPassword,
            onSubmitOtpCode = spotifyAccountViewModel::submitOtpCode,
            onCancelLogin = spotifyAccountViewModel::cancelLogin,
            onDismiss = { showSpotifyLogin = false },
            onLoginWithGoogle = spotifyAccountViewModel::loginWithGoogle,
            onConnected = { onUseSpotifyHomeChange(true) },
        )
    }

    if (activeLosslessSheet == "monochrome") {
        MonochromeConfigSheet(enableMonochrome, onEnableMonochromeChange, monochromeServers, onMonochromeServersChange) { activeLosslessSheet = null }
    }

    if (activeLosslessSheet == "qbdlx") {
        QobuzConfigSheet(
            enabled = enableQobuz,
            onEnabledChange = onEnableQobuzChange,
            connectedEmail = qobuzAccountState.connectedEmail,
            isLoading = qobuzAccountState.isLoading,
            error = qobuzAccountState.error,
            onConnect = qobuzAccountViewModel::connect,
            onDisconnect = qobuzAccountViewModel::disconnect,
            onClearError = qobuzAccountViewModel::clearError,
            appId = qobuzAppId,
            onAppIdChange = onQobuzAppIdChange,
            appSecret = qobuzAppSecret,
            onAppSecretChange = onQobuzAppSecretChange,
            userAuthToken = qobuzUserAuthToken,
            onUserAuthTokenChange = onQobuzUserAuthTokenChange,
        ) { activeLosslessSheet = null }
    }

    if (showWebViewLogin) {
        Dialog(
            onDismissRequest = { showWebViewLogin = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            val loginNavController = remember(context) {
                object : NavHostController(context) {
                    override fun navigateUp(): Boolean {
                        showWebViewLogin = false
                        return true
                    }
                    override fun popBackStack(): Boolean {
                        showWebViewLogin = false
                        return true
                    }
                }.apply {
                    navigatorProvider.addNavigator(androidx.navigation.compose.ComposeNavigator())
                    navigatorProvider.addNavigator(androidx.navigation.compose.DialogNavigator())
                }
            }
            LoginScreen(
                navController = loginNavController,
            )
        }
    }
}

@Composable
private fun OnboardingAccountCard(
    isLoggedIn: Boolean,
    accountName: String,
    accountHandle: String,
    accountImageUrl: String?,
    onLoginClick: () -> Unit,
    onTokenLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    val colors = LocalYuPipeColors.current
    val context = LocalContext.current
    val groupPosition = LocalPreferenceGroupPosition.current
    val shape =
        when (groupPosition) {
            null,
            PreferenceGroupPosition.Single -> RoundedCornerShape(SettingsDimensions.SegmentedCornerLarge)
            PreferenceGroupPosition.First ->
                RoundedCornerShape(
                    topStart = SettingsDimensions.SegmentedCornerLarge,
                    topEnd = SettingsDimensions.SegmentedCornerLarge,
                    bottomStart = SettingsDimensions.SegmentedCornerSmall,
                    bottomEnd = SettingsDimensions.SegmentedCornerSmall,
                )
            PreferenceGroupPosition.Middle -> RoundedCornerShape(SettingsDimensions.SegmentedCornerSmall)
            PreferenceGroupPosition.Last ->
                RoundedCornerShape(
                    topStart = SettingsDimensions.SegmentedCornerSmall,
                    topEnd = SettingsDimensions.SegmentedCornerSmall,
                    bottomStart = SettingsDimensions.SegmentedCornerLarge,
                    bottomEnd = SettingsDimensions.SegmentedCornerLarge,
                )
        }
    val buttonShape = RoundedCornerShape(14.dp)

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .yupipeGlassCard(
                    shape = shape,
                    backgroundColor = colors.glassBackground,
                    borderColor = colors.glassBorder,
                    strokeWidth = SettingsDimensions.GlassBorderThickness,
                )
                .clip(shape)
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val avatarRequest =
                remember(accountImageUrl, context) {
                    val url = accountImageUrl
                    if (url.isNullOrBlank()) {
                        null
                    } else {
                        ImageRequest.Builder(context)
                            .data(url)
                            .crossfade(true)
                            .build()
                    }
                }

            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoggedIn && avatarRequest != null) {
                    AsyncImage(
                        model = avatarRequest,
                        placeholder = painterResource(R.drawable.person),
                        error = painterResource(R.drawable.person),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        painter = painterResource(if (isLoggedIn) R.drawable.account else R.drawable.person),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (isLoggedIn) accountName else stringResource(R.string.login),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = LocalYuPipeFontFamily.current,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle =
                    if (isLoggedIn) {
                        accountHandle.ifBlank { stringResource(R.string.account) }
                    } else {
                        stringResource(R.string.not_logged_in)
                    }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (isLoggedIn) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .yupipeClickable(onClick = onLogoutClick)
                        .yupipeGlassCard(
                            shape = buttonShape,
                            backgroundColor = colors.glassBackground,
                            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.40f),
                            strokeWidth = SettingsDimensions.GlassBorderThickness,
                        )
                        .clip(buttonShape)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.action_logout),
                    fontFamily = LocalYuPipeFontFamily.current,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .yupipeClickable(onClick = onLoginClick)
                            .clip(buttonShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.login),
                        fontFamily = LocalYuPipeFontFamily.current,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .yupipeClickable(onClick = onTokenLoginClick)
                            .yupipeGlassCard(
                                shape = buttonShape,
                                backgroundColor = colors.glassBackground,
                                borderColor = colors.glassBorder,
                                strokeWidth = SettingsDimensions.GlassBorderThickness,
                            )
                            .clip(buttonShape)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.advanced_login),
                        fontFamily = LocalYuPipeFontFamily.current,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
