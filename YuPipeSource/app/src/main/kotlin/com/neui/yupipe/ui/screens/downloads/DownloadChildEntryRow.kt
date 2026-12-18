/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.downloads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.media3.exoplayer.offline.Download
import com.neui.yupipe.R
import com.neui.yupipe.downloads.DownloadEntryUiModel
import com.neui.yupipe.ui.component.YuPipeTrackRow
import com.neui.yupipe.ui.component.YuPipeTrackRowStyle
import com.neui.yupipe.ui.theme.yupipeSegmentPosition

@Composable
internal fun DownloadChildEntryRow(
    child: DownloadEntryUiModel,
    segmentIndex: Int,
    segmentCount: Int,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val failureLabel = if (child.failed) stringResource(child.failureReason.labelRes()) else null
    val subtitle =
        listOfNotNull(
            child.supportingText?.takeIf { it.isNotBlank() },
            failureLabel,
        ).joinToString(" · ")
    YuPipeTrackRow(
        title = child.title,
        subtitle = subtitle,
        thumbnailUrl = child.thumbnailUrl,
        durationMs = (child.durationSeconds ?: 0) * 1_000L,
        onClick = onOpen,
        showLikedIcon = false,
        showDownloadIcon = true,
        downloadState = child.downloadState,
        downloadProgress =
            if (child.downloadState == Download.STATE_DOWNLOADING) {
                child.progress.coerceIn(0f, 1f)
            } else {
                -1f
            },
        style = YuPipeTrackRowStyle.Segmented,
        segmentPosition = yupipeSegmentPosition(segmentIndex, segmentCount),
        segmentIndex = segmentIndex,
        segmentCount = segmentCount,
        trailingContent = {
            YdsHeaderActionButton(
                icon = R.drawable.delete,
                contentDescription = stringResource(R.string.remove_download),
                onClick = onRemove,
            )
        },
        modifier = modifier,
    )
}
