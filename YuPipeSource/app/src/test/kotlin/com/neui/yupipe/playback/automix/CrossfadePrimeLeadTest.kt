/*
 * Copyright (C) 2026 MuwMix <https://github.com/MuwMx> (YuPipe)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.neui.yupipe.playback.automix

import org.junit.Assert.assertTrue
import org.junit.Test
import com.neui.yupipe.audiodsp.CrossfadeConstants
import com.neui.yupipe.playback.PlaybackConstants

class CrossfadePrimeLeadTest {

    @Test
    fun primeLead_exceedsStandbyLoadControlMinBuffer() {
        assertTrue(
            "PRIME_LEAD_MS=${CrossfadeConstants.PRIME_LEAD_MS} must exceed " +
                "CROSSFADE_MIN_BUFFER_BEFORE_START_MS=${PlaybackConstants.CROSSFADE_MIN_BUFFER_BEFORE_START_MS}, " +
                "otherwise the incoming deck is still buffering when the fade opens",
            CrossfadeConstants.PRIME_LEAD_MS > PlaybackConstants.CROSSFADE_MIN_BUFFER_BEFORE_START_MS,
        )
    }

    @Test
    fun primeLead_fitsInsideThePrepareWindow() {
        assertTrue(
            "prepare window must cover the prime lead",
            PlaybackConstants.CROSSFADE_PREPARE_AHEAD_MS > CrossfadeConstants.PRIME_LEAD_MS,
        )
    }
}
