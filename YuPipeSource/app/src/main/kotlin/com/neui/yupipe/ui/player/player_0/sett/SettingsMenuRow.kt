/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.player.player_0.sett

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neui.yupipe.R
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.yupipeClickable
import com.neui.yupipe.ui.theme.yupipeGlassCard
import com.neui.yupipe.ui.theme.yupipeSegmentPosition

@Composable
fun SettingsMenuRow(
    title: String,
    subtitle: String,
    iconResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showArrow: Boolean = false,
    index: Int = 0,
    count: Int = 1,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val shape = remember(index, count) {
        val large = SettingsDimensions.SegmentedCornerLarge
        val small = SettingsDimensions.SegmentedCornerSmall
        when {
            count <= 1 -> RoundedCornerShape(large)
            index == 0 -> RoundedCornerShape(topStart = large, topEnd = large, bottomEnd = small, bottomStart = small)
            index == count - 1 -> RoundedCornerShape(topStart = small, topEnd = small, bottomEnd = large, bottomStart = large)
            else -> RoundedCornerShape(small)
        }
    }
    val position = remember(index, count) { yupipeSegmentPosition(index, count) }
    val colors = LocalYuPipeColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .yupipeClickable(pressedScale = 0.96f, onClick = onClick)
            .yupipeGlassCard(
                shape = shape,
                backgroundColor = colors.glassBackground,
                borderColor = colors.glassBorder.copy(alpha = 0.35f),
                strokeWidth = SettingsDimensions.GlassBorderThickness,
                position = position,
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = iconResId),
                contentDescription = title,
                tint = colors.textPrimary.copy(alpha = SettingsDimensions.YuPipeRowIconAlpha),
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingContent()
            } else if (showArrow) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_right),
                    contentDescription = stringResource(R.string.action_go),
                    tint = colors.textPrimary.copy(alpha = SettingsDimensions.YuPipeRowArrowAlpha),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
