/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.navigation

import android.net.Uri
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.neui.yupipe.constants.UpdateChannel
import com.neui.yupipe.defaultUpdateChannel
import com.neui.yupipe.ui.screens.audiolab.AudioFxScreen
import com.neui.yupipe.ui.screens.audiolab.AudioLabEqualizerScreen
import com.neui.yupipe.ui.screens.audiolab.AudioLabScreen
import com.neui.yupipe.ui.screens.audiolab.AudioPassScreen
import com.neui.yupipe.ui.screens.audiolab.quality.AudioQualitySourcesScreen
import com.neui.yupipe.ui.screens.audiolab.stage.StageScreen
import com.neui.yupipe.ui.screens.audiolab.transitions.TransitionsScreen
import com.neui.yupipe.ui.screens.login.LOGIN_ROUTE
import com.neui.yupipe.ui.screens.login.LOGIN_URL_ARGUMENT
import com.neui.yupipe.ui.screens.login.LoginScreen
import com.neui.yupipe.ui.screens.settings.AboutScreen
import com.neui.yupipe.ui.screens.settings.AccountSettings
import com.neui.yupipe.ui.screens.settings.AiIntegrationSettings
import com.neui.yupipe.ui.screens.settings.AppearanceContract
import com.neui.yupipe.ui.screens.settings.AppearanceSettings
import com.neui.yupipe.ui.screens.settings.BackupAndRestore
import com.neui.yupipe.ui.screens.settings.ChangelogScreen
import com.neui.yupipe.ui.screens.settings.ContentSettings
import com.neui.yupipe.ui.screens.settings.DebugSettings
import com.neui.yupipe.ui.screens.settings.DiscordSettings
import com.neui.yupipe.ui.screens.settings.graphics.GraphicsContract
import com.neui.yupipe.ui.screens.settings.graphics.GraphicsSettings
import com.neui.yupipe.ui.screens.settings.HiddenPlaylistsScreen
import com.neui.yupipe.ui.screens.settings.IconScreen
import com.neui.yupipe.ui.screens.settings.IntegrationScreen
import com.neui.yupipe.ui.screens.settings.InternetSettings
import com.neui.yupipe.ui.screens.settings.LastFMSettings
import com.neui.yupipe.ui.screens.settings.LyricsSettings
import com.neui.yupipe.ui.screens.settings.MusicTogetherScreen
import com.neui.yupipe.ui.screens.settings.PalettePickerScreen
import com.neui.yupipe.ui.screens.settings.player.PlayerSettings
import com.neui.yupipe.ui.screens.settings.PoTokenScreen
import com.neui.yupipe.ui.screens.settings.PrivacySettings
import com.neui.yupipe.ui.screens.settings.StorageSettings
import com.neui.yupipe.ui.screens.settings.ThemeCreatorScreen
import com.neui.yupipe.ui.screens.settings.spotify.transfer.SpotifyTransferScreen
import com.neui.yupipe.ui.state.UpdateState

internal fun NavGraphBuilder.settingsNavigationRoutes(
    navController: NavHostController,
    updateState: UpdateState,
) {
    yupipeComposable("settings/account") {
        AccountSettings(navController, updateState)
    }
    yupipeComposable("settings/hidden_playlists") {
        HiddenPlaylistsScreen(navController)
    }
    yupipeComposable("settings/appearance") {
        AppearanceSettings(navController)
    }
    yupipeComposable(GraphicsContract.GRAPHICS_SETTINGS_ROUTE) {
        GraphicsSettings(navController)
    }
    yupipeComposable(AppearanceContract.CANVAS_ROUTE) {
        com.neui.yupipe.ui.screens.settings.canvas.CanvasSettings(navController)
    }
    yupipeComposable("settings/appearance/icon") {
        IconScreen(navController)
    }
    yupipeComposable("settings/appearance/palette_picker") {
        PalettePickerScreen(navController)
    }
    yupipeComposable("settings/appearance/theme_creator") {
        ThemeCreatorScreen(navController)
    }
    yupipeComposable("settings/content") {
        ContentSettings(navController)
    }
    yupipeComposable("settings/player") {
        PlayerSettings(navController)
    }
    yupipeComposable("settings/audio_lab") {
        AudioLabScreen(navController = navController)
    }
    yupipeComposable("settings/audio_lab/equalizer") {
        AudioLabEqualizerScreen(navController = navController)
    }
    yupipeComposable("settings/audio_lab/fx") {
        AudioFxScreen(navController = navController)
    }
    yupipeComposable("settings/audio_lab/stage") {
        StageScreen(navController = navController)
    }
    yupipeComposable("settings/audio_lab/quality") {
        AudioQualitySourcesScreen(navController = navController)
    }
    yupipeComposable("settings/audio_lab/pass") {
        AudioPassScreen(navController = navController)
    }
    yupipeComposable("settings/audio_lab/transitions") {
        TransitionsScreen(navController = navController)
    }
    yupipeComposable("settings/lyrics") {
        LyricsSettings(navController)
    }
    yupipeComposable("settings/internet") {
        InternetSettings(navController)
    }
    yupipeComposable("settings/storage") {
        StorageSettings(navController)
    }
    yupipeComposable("settings/privacy") {
        PrivacySettings(navController)
    }
    yupipeComposable("settings/backup_restore") {
        BackupAndRestore(navController)
    }
    yupipeComposable("settings/discord") {
        DiscordSettings(navController)
    }
    yupipeComposable("settings/integration") {
        IntegrationScreen(navController)
    }
    yupipeComposable("settings/spotify/transfer") {
        SpotifyTransferScreen(navController)
    }
    yupipeComposable("settings/ai_integration") {
        AiIntegrationSettings(navController)
    }
    yupipeComposable("settings/music_together") {
        MusicTogetherScreen(navController)
    }
    yupipeComposable("settings/lastfm") {
        LastFMSettings(navController)
    }
    yupipeComposable("settings/discord/experimental") {
        com.neui.yupipe.ui.screens.settings
            .DiscordExperimental(navController)
    }
    yupipeComposable("settings/misc") {
        DebugSettings(navController)
    }
    yupipeComposable(
        route = "settings/changelog?channel={channel}",
        arguments =
            listOf(
                navArgument("channel") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) { backStackEntry ->
        val channelName = backStackEntry.arguments?.getString("channel")
        val channel =
            channelName?.let {
                runCatching { UpdateChannel.valueOf(it) }.getOrNull()
            } ?: defaultUpdateChannel
        ChangelogScreen(navController, channel = channel)
    }
    yupipeComposable("settings/about") {
        AboutScreen(navController)
    }
    yupipeComposable("settings/po_token") {
        PoTokenScreen(navController)
    }
    yupipeComposable(
        route = "$LOGIN_ROUTE?$LOGIN_URL_ARGUMENT={$LOGIN_URL_ARGUMENT}",
        arguments =
            listOf(
                navArgument(LOGIN_URL_ARGUMENT) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
    ) { backStackEntry ->
        LoginScreen(
            navController,
            startUrl = backStackEntry.arguments?.getString(LOGIN_URL_ARGUMENT)?.let(Uri::decode),
        )
    }
}
