/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.innertube.models.body

import kotlinx.serialization.Serializable
import com.neui.yupipe.innertube.models.Context

@Serializable
data class SearchBody(
    val context: Context,
    val query: String?,
    val params: String?,
)
