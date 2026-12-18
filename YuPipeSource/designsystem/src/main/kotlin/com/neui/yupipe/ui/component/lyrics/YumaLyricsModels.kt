/*
 * YuPipe (2026) | Original work by MuwMix
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.component.lyrics

import androidx.compose.runtime.Immutable

@Immutable
data class YuPipeLyricsWord(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val isBackground: Boolean = false,
)

@Immutable
data class YuPipeLyricsLine(
    val timeMs: Long,
    val endTimeMs: Long,
    val text: String,
    val words: List<YuPipeLyricsWord> = emptyList(),
    val agent: String? = null,
    val isInstrumental: Boolean = false,
    val romanizedText: String? = null,
    val romanizedWords: List<YuPipeLyricsWord> = emptyList(),
    val translationText: String? = null,
)

@Immutable
data class YuPipeLyricsDocument(
    val lines: List<YuPipeLyricsLine>,
    val songwriters: List<String> = emptyList(),
    val isWordSynced: Boolean = false,
)

enum class YuPipeLyricsAlignment {
    Start,
    Center,
    End,
    AutoByAgent,
}
