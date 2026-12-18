/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 * Contributors: see git history
 */

package com.neui.yupipe.ui.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.neui.yupipe.R
import com.neui.yupipe.db.entities.PlaylistEntity
import com.neui.yupipe.models.PlaylistSource
import com.neui.yupipe.models.playlistSource
import com.neui.yupipe.playlistcopy.CopyFailure
import com.neui.yupipe.playlistcopy.CopyFailureReason
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.yupipeClickable
import com.neui.yupipe.ui.theme.yupipeGlassCard


private const val MAX_LISTED_FAILURES = 5


internal fun segmentedRowShape(
    index: Int,
    total: Int,
): RoundedCornerShape {
    val large = SettingsDimensions.SegmentedCornerLarge
    val small = SettingsDimensions.SegmentedCornerSmall
    return when {
        total <= 1 -> RoundedCornerShape(large)
        index == 0 ->
            RoundedCornerShape(
                topStart = large,
                topEnd = large,
                bottomEnd = small,
                bottomStart = small,
            )
        index == total - 1 ->
            RoundedCornerShape(
                topStart = small,
                topEnd = small,
                bottomEnd = large,
                bottomStart = large,
            )
        else -> RoundedCornerShape(small)
    }
}

@Composable
internal fun CopySheetFooterButton(
    text: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val yupipeColors = LocalYuPipeColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .height(46.dp)
                .yupipeClickable(onClick = onClick)
                .yupipeGlassCard(
                    shape = CircleShape,
                    backgroundColor =
                        if (isPrimary) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            yupipeColors.glassBackground
                        },
                    borderColor =
                        if (isPrimary) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            yupipeColors.glassBorder
                        },
                    strokeWidth = SettingsDimensions.GlassBorderThickness,
                )
                .clip(CircleShape),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Medium,
            color =
                if (isPrimary) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}


@Composable
internal fun PlaylistEntity.sourceLabel(): String =
    stringResource(
        when (playlistSource()) {
            PlaylistSource.SPOTIFY -> R.string.spotify_integration
            PlaylistSource.YOUTUBE -> R.string.youtube_synced
            PlaylistSource.PERSONAL -> R.string.personal_label
        },
    )

@Composable
internal fun FailureList(failed: List<CopyFailure>) {
    if (failed.isEmpty()) return
    Text(
        text = pluralStringResource(R.plurals.copy_missing, failed.size, failed.size),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp),
    )
    failed.take(MAX_LISTED_FAILURES).forEach { failure ->
        val reason =
            stringResource(
                when (failure.reason) {
                    CopyFailureReason.NO_MATCH -> R.string.copy_reason_no_match
                    CopyFailureReason.SEARCH_FAILED -> R.string.copy_reason_search_failed
                    CopyFailureReason.LOCAL_FILE -> R.string.copy_reason_local_file
                },
            )
        Text(
            text = stringResource(R.string.copy_failure_item, failure.title, failure.artist, reason),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
