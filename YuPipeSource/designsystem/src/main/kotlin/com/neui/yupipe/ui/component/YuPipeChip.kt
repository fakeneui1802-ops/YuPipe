/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.neui.yupipe.LocalAnimationsDisabled
import com.neui.yupipe.ui.settings.SettingsAnimations
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.TestThemeWrapper
import com.neui.yupipe.ui.theme.ThemePreviews
import com.neui.yupipe.ui.theme.yupipeClickable
import com.neui.yupipe.ui.theme.yupipeGlassCard

@Composable
fun YuPipeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) {
            SettingsDimensions.YuPipeChipSelectedCornerRadius
        } else {
            SettingsDimensions.YuPipeChipUnselectedCornerRadius
        },
        animationSpec = if (animationsDisabled) {
            snap()
        } else {
            spring(
                dampingRatio = SettingsAnimations.ChipMorphDampingRatio,
                stiffness = SettingsAnimations.ChipMorphStiffness,
            )
        },
        label = "yupipeChipCornerRadius",
    )
    val shape = RoundedCornerShape(cornerRadius)

    val yupipeColors = LocalYuPipeColors.current
    val contentColor = if (selected) {
        yupipeColors.chipSelectedContent
    } else {
        yupipeColors.chipUnselectedContent
    }

    val containerModifier = modifier
        .height(SettingsDimensions.YuPipeChipHeight)
        .yupipeClickable(onClick = onClick)
        .let { clickableModifier ->
            if (selected) {
                clickableModifier
                    .clip(shape)
                    .background(yupipeColors.chipSelectedBackground, shape)
            } else {
                clickableModifier.yupipeGlassCard(
                    shape = shape,
                    backgroundColor = yupipeColors.chipUnselectedBackground,
                    borderColor = yupipeColors.chipUnselectedBorder,
                )
            }
        }

    Row(
        modifier = containerModifier.padding(horizontal = SettingsDimensions.YuPipeChipPaddingH),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SettingsDimensions.YuPipeChipIconSpacing, Alignment.CenterHorizontally),
    ) {
        if (leadingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                leadingIcon()
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@ThemePreviews
@Composable
private fun YuPipeChipPreview() {
    TestThemeWrapper {
        Row(
            modifier = Modifier.padding(SettingsDimensions.ScreenHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(SettingsDimensions.YuPipeCategorySpacing),
        ) {
            YuPipeChip(
                label = "Playlists",
                selected = true,
                onClick = {},
            )
            YuPipeChip(
                label = "Albums",
                selected = false,
                onClick = {},
            )
            YuPipeChip(
                label = "Artists",
                selected = false,
                onClick = {},
            )
        }
    }
}
