/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3Api::class)

package com.neui.yupipe.ui.screens.settings.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.neui.yupipe.ui.component.PreferenceSelectionOption
import com.neui.yupipe.ui.component.YuPipePopupSheet
import com.neui.yupipe.ui.screens.settings.components.segmentedSettingsItemShape
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.yupipeSegmentPosition
import com.neui.yupipe.sponsorblock.SponsorBlockCategoryUiModel

@Composable
internal fun SponsorBlockCategoryBottomSheet(
    title: @Composable () -> Unit,
    values: List<SponsorBlockCategoryUiModel>,
    checkedValues: List<SponsorBlockCategoryUiModel>,
    onDismiss: () -> Unit,
    onValueCheckedChange: (SponsorBlockCategoryUiModel, Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    YuPipePopupSheet(
        visible = true,
        onDismiss = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {

            ProvideTextStyle(
                MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = SettingsDimensions.BottomSheetTitleBottomPadding),
                ) {
                    title()
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = SettingsDimensions.BottomSheetListMaxHeight),
                verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SegmentedItemGap),
            ) {
                itemsIndexed(
                    items = values,
                    key = { _, item -> item.category.name },
                ) { index, option ->
                    val isChecked = option in checkedValues
                    val shape = remember(index, values.size) {
                        segmentedSettingsItemShape(index, values.size)
                    }
                    val position = remember(index, values.size) {
                        yupipeSegmentPosition(index, values.size)
                    }
                    PreferenceSelectionOption(
                        text = stringResource(option.labelRes),
                        selected = isChecked,
                        shape = shape,
                        position = position,
                        onClick = { onValueCheckedChange(option, !isChecked) },
                    )
                }
            }

            Spacer(Modifier.height(SettingsDimensions.BottomSheetActionRowSpacing))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Text(
                        text = stringResource(android.R.string.cancel),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(Modifier.width(SettingsDimensions.BottomSheetActionButtonSpacing))
                TextButton(
                    onClick = onConfirm,
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Text(
                        text = stringResource(android.R.string.ok),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
    }
}
