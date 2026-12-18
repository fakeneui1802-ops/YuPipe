/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.player.player_0

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.media3.ui.AspectRatioFrameLayout
import com.neui.yupipe.ui.component.glass.glassRoot
import com.neui.yupipe.ui.player.ambient.LocalAmbientColors
import com.neui.yupipe.ui.player.canvas.playback.CanvasPlaybackController
import com.neui.yupipe.ui.player.canvas.ui.CanvasArtworkPlayer
import com.neui.yupipe.ui.state.PlayerUiState

internal val LocalCanvasPlaybackController = staticCompositionLocalOf<CanvasPlaybackController?> { null }

@Composable
internal fun PlayerCanvasArtworkHost(
    state: PlayerUiState,
    canvasState: PlayerCanvasState,
    immersiveTransitionAlpha: Float,
    lyricsFractionProvider: () -> Float,
    queueFractionProvider: () -> Float,
    modifier: Modifier = Modifier,
    requireImmersive: Boolean = true,
    onReadyChange: (Boolean) -> Unit = {},
) {
    val sharedController = LocalCanvasPlaybackController.current
    val canvasGlassState = LocalCanvasGlassState.current
    val ambientColors = LocalAmbientColors.current
    val hasLiveBackdrop = state.isBlurBackgroundEnabled || state.isLiveBackgroundEnabled
    val canPlayCanvas by remember(
        state.isPlaying,
        state.isImmersiveEnabled,
        hasLiveBackdrop,
        immersiveTransitionAlpha,
        requireImmersive,
    ) {
        derivedStateOf {
            state.isPlaying &&
                (hasLiveBackdrop ||
                    (lyricsFractionProvider() < 0.05f && queueFractionProvider() <= 0.80f)) &&
                (!requireImmersive || (state.isImmersiveEnabled && (hasLiveBackdrop || immersiveTransitionAlpha > 0.05f)))
        }
    }

    if ((!requireImmersive || state.isImmersiveEnabled) && canvasState.isCanvasEnabled && canvasState.artwork != null) {
        key(state.trackUrl) {
            var isLocalVideoReady by remember { mutableStateOf(false) }
            CanvasArtworkPlayer(
                primaryUrl = canvasState.primaryUrl,
                fallbackUrl = canvasState.fallbackUrl,
                isPlaying = canPlayCanvas,
                modifier = modifier.then(
                    if (canvasGlassState != null) {
                        Modifier.glassRoot(
                            state = canvasGlassState,
                            isActive = {
                                canPlayCanvas && (sharedController?.isVideoReady ?: isLocalVideoReady)
                            },
                        )
                    } else {
                        Modifier
                    }
                ),
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                onReadyChange = { ready ->
                    isLocalVideoReady = ready
                    onReadyChange(ready)
                },
                externalController = sharedController,
                onFrameColors = if (hasLiveBackdrop && state.isPlaying) {
                    ambientColors?.let { it::live }
                } else {
                    null
                },
            )
        }
    }
}
