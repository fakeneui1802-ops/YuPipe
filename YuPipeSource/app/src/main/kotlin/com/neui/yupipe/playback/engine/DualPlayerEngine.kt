/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.playback.engine

import androidx.media3.exoplayer.ExoPlayer
import com.neui.yupipe.audiodsp.CrossfadeTarget
import com.neui.yupipe.playback.MusicService

internal fun MusicService.prepareNext(target: CrossfadeTarget): ExoPlayer? {
    val success = controller.prepareNext(target)
    return if (success) transitionDeck?.player as? ExoPlayer else null
}
