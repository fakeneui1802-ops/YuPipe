/*
 * YuPipe (2026) | Modified work by MuwMix
 * Mochy-Music (2026) | Original work by © Mochy
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.lossless

import android.content.Context
import com.neui.yupipe.constants.EnableMonochromeKey
import com.neui.yupipe.constants.LosslessProviderOrderKey
import com.neui.yupipe.constants.MonochromeServersKey
import com.neui.yupipe.flaccore.monochrome.MonochromeConfig
import com.neui.yupipe.utils.dataStore
import com.neui.yupipe.utils.getAsync

class MonochromeConfigImpl(private val context: Context) : MonochromeConfig {
    override suspend fun monochromeEnabled(): Boolean {
        return context.dataStore.getAsync(EnableMonochromeKey, true)
    }

    override suspend fun customServers(): List<String> {
        val raw = context.dataStore.getAsync(MonochromeServersKey, "")
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    override suspend fun providerOrder(): List<String> {
        val raw = context.dataStore.getAsync(LosslessProviderOrderKey, "monochrome,qbdlx")
        if (raw.isBlank()) return listOf("monochrome", "qbdlx")
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
}
