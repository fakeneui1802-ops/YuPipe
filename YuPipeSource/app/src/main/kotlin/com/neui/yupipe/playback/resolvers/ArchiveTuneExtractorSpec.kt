/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.playback.resolvers

import androidx.core.net.toUri
import androidx.media3.common.PlaybackException
import androidx.media3.datasource.DataSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import com.neui.yupipe.R
import com.neui.yupipe.constants.PlaybackSource
import com.neui.yupipe.innertube.YouTube
import com.neui.yupipe.moriextractor.YuPipeExtractorException
import com.neui.yupipe.playback.MusicService
import com.neui.yupipe.utils.AuthScopedCacheValue

internal const val YuPipeExtractorCacheFingerprintPrefix = "archivetune_extractor:"
internal const val YuPipeExtractorCacheTtlMs = 5 * 60 * 1000L

internal fun MusicService.resolveYuPipeExtractorDataSpec(
    dataSpec: DataSpec,
    mediaId: String,
): DataSpec {
    val authState = YouTube.currentPlaybackAuthState()
    val authFingerprint = YuPipeExtractorCacheFingerprintPrefix + authState.fingerprint
    val userPoToken = authState.resolveExtractorPoToken()
    val userGvsToken = authState.resolveExtractorGvsToken()
    val userCookies = authState.resolveExtractorCookies()

    extractorPlaybackUrlCache[mediaId]
        ?.takeIf {
            it.isValidFor(
                authFingerprint = authFingerprint,
                minimumRemainingMs = 0L,
            )
        }?.let { cached ->
            scope.launch(Dispatchers.IO) { recoverSong(mediaId) }
            val targetDataKey = resolveTargetDataKey(mediaId, PlaybackSource.YT_MUSIC)
            val specWithKey = if (dataSpec.key != targetDataKey) dataSpec.buildUpon().setKey(targetDataKey).build() else dataSpec
            return specWithKey.withUri(cached.url.toUri())
        }

    val streamUrl =
        extractAudioUrl(
            mediaId = mediaId,
            userPoToken = userPoToken,
            cookies = userCookies,
            userGvsToken = userGvsToken,
        )

    val extractorCacheValue =
        AuthScopedCacheValue(
            url = streamUrl,
            expiresAtMs = System.currentTimeMillis() + YuPipeExtractorCacheTtlMs,
            authFingerprint = authFingerprint,
        )
    extractorPlaybackUrlCache[mediaId] = extractorCacheValue
    scope.launch(Dispatchers.IO) { recoverSong(mediaId) }
    val targetDataKey = resolveTargetDataKey(mediaId, PlaybackSource.YT_MUSIC)
    val specWithKey = if (dataSpec.key != targetDataKey) dataSpec.buildUpon().setKey(targetDataKey).build() else dataSpec
    return specWithKey.withUri(streamUrl.toUri())
}

private fun MusicService.extractAudioUrl(
    mediaId: String,
    userPoToken: String?,
    cookies: String?,
    userGvsToken: String?,
): String =
    runCatching {
        runBlocking(Dispatchers.IO) {
            streamingExtractionManager.extractAudioUrl(
                videoUrl = mediaId.toYouTubeWatchUrl(),
                userPoToken = userPoToken,
                cookies = cookies,
                userGvsToken = userGvsToken,
            )
        }
    }.getOrElse { throwable ->
        throw mapExtractorThrowable(throwable)
    }

private fun MusicService.mapExtractorThrowable(throwable: Throwable): PlaybackException =
    when {
        throwable.isNetworkConnectionFailure() -> {
            PlaybackException(
                getString(R.string.error_no_internet),
                throwable,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            )
        }

        throwable.isRequestTimeout() -> {
            PlaybackException(
                getString(R.string.error_timeout),
                throwable,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
            )
        }

        throwable is YuPipeExtractorException -> {
            PlaybackException(
                getString(R.string.error_no_stream),
                throwable,
                PlaybackException.ERROR_CODE_REMOTE_ERROR,
            )
        }

        throwable is PlaybackException -> {
            throwable
        }

        else -> {
            PlaybackException(
                getString(R.string.error_unknown),
                throwable,
                PlaybackException.ERROR_CODE_REMOTE_ERROR,
            )
        }
    }
