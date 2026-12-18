/*
 * YuPipe (2026) | Modified work by MuwMix
 * Mochy-Music (2026) | Original work by © Mochy
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.playback.audio

import com.neui.yupipe.audiodsp.AudioFxConfigProvider
import com.neui.yupipe.audiodsp.EightDParams
import com.neui.yupipe.audiodsp.LoudnessParams
import com.neui.yupipe.audiodsp.ReverbParams
import com.neui.yupipe.audiodsp.SpatialParams
import com.neui.yupipe.audiodsp.StageParams
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioFxService @Inject constructor() : AudioFxConfigProvider {
    @Volatile
    override var reverb: ReverbParams = ReverbParams()

    @Volatile
    override var loudness: LoudnessParams = LoudnessParams()

    @Volatile
    override var spatial: SpatialParams = SpatialParams()

    @Volatile
    override var eightD: EightDParams = EightDParams()

    @Volatile
    override var stage: StageParams = StageParams.Off

    override val stageLevels: FloatArray = FloatArray(6)

    @Volatile
    override var loudnessReductionDb: Float = 0f
}
