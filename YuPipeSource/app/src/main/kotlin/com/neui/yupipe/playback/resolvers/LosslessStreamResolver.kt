/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.playback.resolvers

import com.neui.yupipe.constants.FlacQuality
import com.neui.yupipe.db.entities.Song

data class StreamUrl(
    val url: String,
    val expiresAtMs: Long,
    val codec: String? = null,
    val bitsPerSample: Int? = null,
    val sampleRateHz: Int? = null,
    val bitrateKbps: Int? = null,
    val coverArtUrl: String? = null,
    val origin: String
)

interface LosslessStreamResolver {
    suspend fun resolve(song: Song, quality: FlacQuality): StreamUrl?
}
