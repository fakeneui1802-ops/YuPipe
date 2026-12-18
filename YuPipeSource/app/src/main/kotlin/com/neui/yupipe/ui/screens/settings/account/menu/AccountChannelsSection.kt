/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.settings.account.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.neui.yupipe.R
import com.neui.yupipe.home.state.AccountChannelUiModel
import com.neui.yupipe.home.state.AccountChannelsState
import com.neui.yupipe.ui.component.YuPipeButton
import com.neui.yupipe.ui.component.YuPipeButtonVariant
import com.neui.yupipe.ui.screens.settings.components.segmentedSettingsItemShape
import com.neui.yupipe.ui.settings.SettingsAnimations
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.yupipeClickable
import com.neui.yupipe.ui.theme.yupipeGlassCard
import com.neui.yupipe.ui.theme.yupipeSegmentPosition

@Composable
internal fun AccountChannelsSection(
    accountChannelsState: AccountChannelsState,
    activeDataSyncId: String?,
    onSwitchAccountChannel: (AccountChannelUiModel) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
) {
    when (accountChannelsState) {
        is AccountChannelsState.Loading -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                )
            }
        }

        is AccountChannelsState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SpaceS),
            ) {
                Text(
                    text = accountChannelsState.message.ifBlank { stringResource(R.string.error_unknown) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                YuPipeButton(
                    onClick = onRetry,
                    variant = YuPipeButtonVariant.Secondary,
                ) {
                    Text(text = stringResource(R.string.retry))
                }
            }
        }

        is AccountChannelsState.Success -> {
            val channelList: List<AccountChannelUiModel> = accountChannelsState.channels.items
            if (channelList.isNotEmpty()) {
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentedItemGap),
                ) {
                    Text(
                        text = stringResource(R.string.youtube_channels),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                    )
                    channelList.forEachIndexed { index, channel ->
                        val isSelected = channel.isSelected || channel.dataSyncId == activeDataSyncId
                        val shape = segmentedSettingsItemShape(index, channelList.size)
                        val position = yupipeSegmentPosition(index, channelList.size)
                        val baseBackground = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        }
                        val borderColor = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.White
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .yupipeClickable(pressedScale = SettingsAnimations.PressScale) {
                                    onDismissRequest()
                                    onSwitchAccountChannel(channel)
                                }
                                .yupipeGlassCard(
                                    shape = shape,
                                    position = position,
                                    backgroundColor = baseBackground,
                                    borderColor = borderColor,
                                    strokeWidth = SettingsDimensions.GlassBorderThickness,
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.person),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = channel.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (isSelected) {
                                Icon(
                                    painter = painterResource(R.drawable.check),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        AccountChannelsState.Empty -> Unit
    }
}
