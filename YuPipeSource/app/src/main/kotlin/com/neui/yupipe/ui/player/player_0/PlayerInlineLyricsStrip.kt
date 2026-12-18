/*
 * YuPipe (2026) | Original work by MuwMix
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.player.player_0

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToLong
import com.neui.yupipe.R
import com.neui.yupipe.lyrics.model.LyricsEntry
import com.neui.yupipe.ui.ParsedLyricsState
import com.neui.yupipe.ui.component.lyrics.LocalParsedLyrics
import com.neui.yupipe.ui.component.lyrics.MAX_SYLLABLES_PER_LINE
import com.neui.yupipe.ui.component.lyrics.YuPipeKaraokeSingleLine
import com.neui.yupipe.ui.component.lyrics.YuPipeLyricsAlignment
import com.neui.yupipe.ui.component.lyrics.YuPipeLyricsLine
import com.neui.yupipe.ui.component.lyrics.YuPipeLyricsStyle
import com.neui.yupipe.ui.component.lyrics.YuPipeLyricsTokens
import com.neui.yupipe.ui.component.lyrics.YuPipeLyricsWord
import com.neui.yupipe.ui.component.lyrics.insertInstrumentalBreaks
import com.neui.yupipe.ui.theme.LocalYuPipeFontFamily
import com.neui.yupipe.ui.theme.yupipeClickable

private val InlineLyricsSlotHeight = 30.dp

@Composable
internal fun PlayerInlineLyricsStrip(
    trackId: String,
    playbackProgress: StateFlow<Long>,
    isPlaying: Boolean,
    lyricsSyncOffset: Int,
    visible: Boolean,
    enabled: Boolean = true,
    onOpenLyrics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val parsedLyricsFlow = LocalParsedLyrics.current
    val fallbackLyricsFlow = remember { MutableStateFlow(ParsedLyricsState()) }
    val parsedLyrics by (parsedLyricsFlow ?: fallbackLyricsFlow).collectAsStateWithLifecycle()

    val hasValidLyrics =
        trackId.isNotEmpty() &&
            parsedLyrics.trackId.isNotEmpty() &&
            parsedLyrics.trackId == trackId &&
            !parsedLyrics.isParsing &&
            parsedLyrics.entries.isNotEmpty()

    val yupipeLines = remember(hasValidLyrics, parsedLyrics) {
        if (!hasValidLyrics) {
            emptyList()
        } else {
            parsedLyrics.entries.toInlineYuPipeLines(isSynced = parsedLyrics.isSynced)
        }
    }

    val progressMs by playbackProgress.collectAsStateWithLifecycle()
    var smoothProgressMs by remember(trackId) { mutableLongStateOf(progressMs) }
    var animFrameNanos by remember(trackId) { mutableLongStateOf(0L) }

    LaunchedEffect(progressMs, isPlaying, hasValidLyrics) {
        smoothProgressMs = progressMs
        if (!isPlaying || !hasValidLyrics) return@LaunchedEffect
        val anchorMs = progressMs
        val anchorNanos = System.nanoTime()
        while (true) {
            withFrameNanos { frameNanos ->
                animFrameNanos = frameNanos
                val elapsedMs = (frameNanos - anchorNanos) / 1_000_000L
                if (elapsedMs in 0..1000L) {
                    smoothProgressMs = anchorMs + elapsedMs
                }
            }
        }
    }

    val adjustedProgressMs = (smoothProgressMs + lyricsSyncOffset).coerceAtLeast(0L)
    val activeIndex: Int = remember(hasValidLyrics, yupipeLines, parsedLyrics.isSynced, progressMs, lyricsSyncOffset) {
        if (!hasValidLyrics || yupipeLines.isEmpty()) {
            -1
        } else if (parsedLyrics.isSynced) {
            val baseAdjusted = (progressMs + lyricsSyncOffset).coerceAtLeast(0L)
            findActiveYuPipeLineIndex(yupipeLines, baseAdjusted)
        } else {
            yupipeLines.indexOfFirst { !it.isInstrumental && it.text.isNotBlank() }
        }
    }
    val activeLine: YuPipeLyricsLine? = yupipeLines.getOrNull(activeIndex)
    val nextLineStartMs: Long? =
        if (activeIndex >= 0) yupipeLines.getOrNull(activeIndex + 1)?.timeMs else null

    val isLineVisible = hasValidLyrics && activeLine != null
    val contentAlpha by animateFloatAsState(
        targetValue = if (isLineVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (isLineVisible) 220 else 180),
        label = "InlineLyricsVisibility",
    )

    var lastLine by remember(trackId) { mutableStateOf<YuPipeLyricsLine?>(null) }
    LaunchedEffect(activeLine) {
        if (activeLine != null) {
            lastLine = activeLine
        }
    }
    val displayLine = activeLine ?: lastLine

    val fontFamily = LocalYuPipeFontFamily.current
    val inlineLyricsStyle = remember(fontFamily) {
        YuPipeLyricsStyle(
            textScale = 15f / YuPipeLyricsTokens.Default.visual.baseFontSizeSp,
            alignment = YuPipeLyricsAlignment.Start,
            blurEnabled = false,
            showTranslation = false,
            showRomanization = false,
            textColor = Color.White,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = InlineLyricsSlotHeight),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (displayLine != null && contentAlpha > 0.001f) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = contentAlpha }
                    .yupipeClickable(enabled = enabled && isLineVisible, onClick = onOpenLyrics)
                    .clip(RoundedCornerShape(10.dp))
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedContent(
                    targetState = displayLine,
                    contentKey = { "${it.timeMs}:${it.isInstrumental}:${it.text}" },
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220)) + slideInVertically(animationSpec = tween(220)) { it / 3 })
                            .togetherWith(
                                fadeOut(animationSpec = tween(180)) + slideOutVertically(animationSpec = tween(180)) { -it / 3 }
                            )
                    },
                    label = "InlineLyricsLine",
                    modifier = Modifier.weight(1f, fill = false),
                ) { yupipeLine ->
                    val nextStartSec = if (parsedLyrics.isSynced) {
                        (nextLineStartMs ?: yupipeLine.endTimeMs) / 1000.0
                    } else {
                        60.0
                    }
                    YuPipeKaraokeSingleLine(
                        line = yupipeLine,
                        nextLineStartSec = nextStartSec,
                        positionMsProvider = {
                            if (parsedLyrics.isSynced) adjustedProgressMs else 1000L
                        },
                        style = inlineLyricsStyle,
                        animFrameProvider = { animFrameNanos },
                        maxLines = 2,
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private fun List<LyricsEntry>.toInlineYuPipeLines(isSynced: Boolean): List<YuPipeLyricsLine> {
    if (isEmpty()) return emptyList()
    if (!isSynced) {
        val firstText = firstOrNull { !it.isInstrumental && it.text.isNotBlank() }?.text?.trim() ?: return emptyList()
        return listOf(
            YuPipeLyricsLine(
                timeMs = 0L,
                endTimeMs = 60_000L,
                text = firstText,
            )
        )
    }

    val mapped = ArrayList<YuPipeLyricsLine>(size)
    for (index in indices) {
        val entry = this[index]
        if (entry.time < 0L) continue
        val isInst = entry.isInstrumental || (entry.text.isBlank() && entry.words.isNullOrEmpty())
        val mappedWords = if (isInst) {
            emptyList()
        } else {
            entry.words
                ?.filter { !it.isBackground }
                ?.take(MAX_SYLLABLES_PER_LINE)
                ?.map { word ->
                    YuPipeLyricsWord(
                        text = if (word.text.length > 100) word.text.take(100) else word.text,
                        startMs = (word.startTime * 1000.0).roundToLong().coerceAtLeast(0L),
                        endMs = (word.endTime * 1000.0).roundToLong().coerceAtLeast(0L),
                        isBackground = false,
                    )
                }
                .orEmpty()
        }
        val nextTimeMs = getOrNull(index + 1)?.time
        val endTimeMs = when {
            mappedWords.isNotEmpty() -> mappedWords.last().endMs.coerceAtLeast(entry.time + 1L)
            entry.durationMs > 0L -> entry.time + entry.durationMs
            nextTimeMs != null && nextTimeMs > entry.time -> (nextTimeMs - 1L).coerceAtLeast(entry.time + 1L)
            else -> entry.time + 4000L
        }
        mapped.add(
            YuPipeLyricsLine(
                timeMs = entry.time,
                endTimeMs = endTimeMs,
                text = if (isInst) "" else entry.text.trim(),
                words = mappedWords,
                isInstrumental = isInst,
            )
        )
    }

    if (mapped.isEmpty()) return emptyList()
    val withBreaks = insertInstrumentalBreaks(mapped)
    val first = withBreaks.first()
    return if (!first.isInstrumental && first.timeMs > 0L) {
        buildList(withBreaks.size + 1) {
            add(
                YuPipeLyricsLine(
                    timeMs = 0L,
                    endTimeMs = first.timeMs,
                    text = "",
                    isInstrumental = true,
                )
            )
            addAll(withBreaks)
        }
    } else {
        withBreaks
    }
}

private fun findActiveYuPipeLineIndex(
    lines: List<YuPipeLyricsLine>,
    positionMs: Long,
): Int {
    if (lines.isEmpty()) return -1
    var low = 0
    var high = lines.lastIndex
    var result = -1
    while (low <= high) {
        val mid = (low + high) ushr 1
        if (lines[mid].timeMs <= positionMs) {
            result = mid
            low = mid + 1
        } else {
            high = mid - 1
        }
    }
    return result
}
