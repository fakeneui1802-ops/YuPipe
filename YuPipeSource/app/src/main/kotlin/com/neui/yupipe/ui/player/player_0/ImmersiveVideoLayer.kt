// YuPipe (2026) | Original work by MuwMix / GPL-3.0 License

package com.neui.yupipe.ui.player.player_0

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import com.neui.yupipe.playback.video.YouTubeVideoModeState
import com.neui.yupipe.playback.video.YouTubeVideoSessions
import com.neui.yupipe.ui.component.glass.glassRoot
import com.neui.yupipe.ui.player.video.LocalResolvedTrackVideo
import com.neui.yupipe.ui.player.video.YouTubeVideoSurface
import com.neui.yupipe.ui.player.video.rememberResolvedTrackVideo
import com.neui.yupipe.ui.state.PlayerUiState

private const val IMMERSIVE_VIDEO_FADE_MS = 350

@Composable
internal fun ImmersiveVideoLayer(
    state: PlayerUiState,
    isOverlayVisible: Boolean,
    expansionFractionProvider: () -> Float,
    lyricsFractionProvider: () -> Float,
    queueFractionProvider: () -> Float,
    immersiveAlphaProvider: () -> Float,
    queueArtworkFadeProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val resolved = LocalResolvedTrackVideo.current ?: rememberResolvedTrackVideo(state)
    val omv = resolved.omv
    val streams = resolved.streams

    val isLayerVisible by remember(
        state.isImmersiveEnabled,
        isOverlayVisible,
        expansionFractionProvider,
        queueFractionProvider,
        lyricsFractionProvider,
    ) {
        derivedStateOf {
            state.isImmersiveEnabled &&
                !isOverlayVisible &&
                expansionFractionProvider() > 0.95f &&
                queueFractionProvider().coerceIn(0f, 1f) < 0.05f &&
                lyricsFractionProvider().coerceIn(0f, 1f) < 0.05f
        }
    }

    val hasLiveBackdrop = state.isBlurBackgroundEnabled || state.isLiveBackgroundEnabled
    val keepAliveForLiveBackdrop by remember(
        hasLiveBackdrop,
        state.isImmersiveEnabled,
        state.isPlaying,
        expansionFractionProvider,
    ) {
        derivedStateOf {
            hasLiveBackdrop &&
                state.isImmersiveEnabled &&
                state.isPlaying &&
                expansionFractionProvider() > 0.95f
        }
    }

    val activeSession = YouTubeVideoSessions.showing
    val isSameVideo = activeSession != null && activeSession.videoId == omv?.targetVideoId
    val hasFatalFailure = isSameVideo && activeSession.failures > 0
    val hasValidFrame = isSameVideo &&
        activeSession.hasFrame &&
        activeSession.failures == 0

    val videoAlpha by animateFloatAsState(
        targetValue = if (hasValidFrame) 1f else 0f,
        animationSpec = tween(durationMillis = IMMERSIVE_VIDEO_FADE_MS),
        label = "ImmersiveVideoFade",
    )

    val shouldMountSurface = (isLayerVisible || keepAliveForLiveBackdrop) &&
        resolved.hasCandidate &&
        !hasFatalFailure

    if (!shouldMountSurface || omv == null || streams == null) return

    val context = LocalContext.current
    val autoCap = remember(context) { YouTubeVideoModeState.computeAutoCap(context) }
    val canvasGlassState = LocalCanvasGlassState.current
    val isGlassActive by rememberUpdatedState(state.isImmersiveEnabled && hasValidFrame)

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = (videoAlpha * immersiveAlphaProvider() * queueArtworkFadeProvider()).coerceIn(0f, 1f)
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f)
                .align(Alignment.TopCenter)
                .artworkBottomFade(1f),
        ) {
            YouTubeVideoSurface(
                videoId = omv.targetVideoId,
                streams = streams,
                positionMap = omv.positionMap,
                lyricsOffsetMs = state.lyricsSyncOffset.toLong(),
                isPlaying = state.isPlaying,
                isOverlayVisible = isOverlayVisible,
                slideOffset = expansionFractionProvider,
                queueFractionProvider = queueFractionProvider,
                lyricsFractionProvider = lyricsFractionProvider,
                autoCap = autoCap,
                liveBackgroundEnabled = hasLiveBackdrop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (canvasGlassState != null) {
                            Modifier.glassRoot(
                                state = canvasGlassState,
                                isActive = { isGlassActive },
                            )
                        } else {
                            Modifier
                        }
                    ),
            )
        }
    }
}
