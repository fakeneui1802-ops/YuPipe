/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.neui.yupipe.R
import com.neui.yupipe.db.entities.ListeningSummary
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalAccentFontFamily
import com.neui.yupipe.ui.theme.yupipeGlassCard
import com.neui.yupipe.utils.makeTimeString

@Composable
internal fun StatsSummarySection(
    summary: ListeningSummary,
    modifier: Modifier = Modifier,
) {
    if (summary.totalPlayCount == 0) return

    val context = LocalContext.current
    val totalTimeText = makeTimeString(summary.totalTimeListened, context) ?: "-"

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatBentoCard(
                label = stringResource(R.string.stats_total_time_listened),
                value = totalTimeText,
                isPrimary = true,
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
            )
            StatBentoCard(
                label = stringResource(R.string.stats_total_plays),
                value = summary.totalPlayCount.toString(),
                isPrimary = false,
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
            )
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatBentoCard(
                label = stringResource(R.string.stats_unique_songs),
                value = summary.uniqueSongsCount.toString(),
                isPrimary = false,
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
            )
            StatBentoCard(
                label = stringResource(R.string.stats_unique_artists),
                value = summary.uniqueArtistsCount.toString(),
                isPrimary = false,
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun StatBentoCard(
    label: String,
    value: String,
    isPrimary: Boolean,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(SettingsDimensions.SegmentedCornerLarge)
    Box(
        modifier =
            modifier
                .yupipeGlassCard(shape = cardShape)
                .clip(cardShape),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = LocalAccentFontFamily.current,
                fontWeight = FontWeight.Bold,
                color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
