/* YuPipe (2026) | Original work by MuwMix / GPL-3.0 License */

package com.neui.yupipe.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neui.yupipe.ui.settings.SettingsAnimations
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.TestThemeWrapper
import com.neui.yupipe.ui.theme.ThemePreviews
import com.neui.yupipe.ui.theme.yupipeClickable

enum class YuPipeButtonVariant {
    Primary,
    Secondary,
    Ghost,
    Destructive,
}

@Composable
fun YuPipeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: YuPipeButtonVariant = YuPipeButtonVariant.Primary,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(SettingsDimensions.ButtonCornerRadius),
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = SettingsDimensions.ButtonHorizontalPadding,
        vertical = SettingsDimensions.ButtonVerticalPadding,
    ),
    onLongClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val yupipeColors = LocalYuPipeColors.current
    val baseContainer = when {
        containerColor.isSpecified -> containerColor
        else -> when (variant) {
            YuPipeButtonVariant.Primary -> yupipeColors.chipSelectedBackground
            YuPipeButtonVariant.Secondary -> yupipeColors.buttonSecondary
            YuPipeButtonVariant.Ghost -> Color.Transparent
            YuPipeButtonVariant.Destructive -> yupipeColors.buttonDestructiveBg
        }
    }
    val baseContent = when {
        contentColor.isSpecified -> contentColor
        else -> when (variant) {
            YuPipeButtonVariant.Primary -> yupipeColors.chipSelectedContent
            YuPipeButtonVariant.Secondary -> yupipeColors.textPrimary
            YuPipeButtonVariant.Ghost -> yupipeColors.textPrimary
            YuPipeButtonVariant.Destructive -> yupipeColors.buttonDestructiveContent
        }
    }

    val resolvedContainer = if (enabled) {
        baseContainer
    } else {
        baseContainer.copy(alpha = baseContainer.alpha * SettingsDimensions.AlphaDisabled)
    }
    val resolvedContent = if (enabled) {
        baseContent
    } else {
        baseContent.copy(alpha = baseContent.alpha * SettingsDimensions.AlphaDisabled)
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = SettingsDimensions.ButtonHeight)
            .semantics { role = Role.Button }
            .yupipeClickable(
                enabled = enabled,
                pressedScale = SettingsAnimations.PressScale,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .clip(shape)
            .background(resolvedContainer, shape)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            SettingsDimensions.SpaceS,
            Alignment.CenterHorizontally,
        ),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
            LocalTextStyle provides MaterialTheme.typography.labelLarge,
        ) {
            content()
        }
    }
}

@Composable
fun YuPipeIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = Color.Transparent,
    contentColor: Color = LocalContentColor.current,
    shape: Shape = CircleShape,
    size: Dp = SettingsDimensions.ButtonHeight,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val resolvedContainer = if (enabled) {
        containerColor
    } else {
        containerColor.copy(alpha = containerColor.alpha * SettingsDimensions.AlphaDisabled)
    }
    val resolvedContent = if (enabled) {
        contentColor
    } else {
        contentColor.copy(alpha = contentColor.alpha * SettingsDimensions.AlphaDisabled)
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics { role = Role.Button }
            .yupipeClickable(
                enabled = enabled,
                pressedScale = SettingsAnimations.PressScale,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .clip(shape)
            .background(resolvedContainer, shape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
            content = content,
        )
    }
}

@ThemePreviews
@Composable
private fun YuPipeButtonPreview() {
    TestThemeWrapper {
        Column(
            modifier = Modifier.padding(SettingsDimensions.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SpaceM),
        ) {
            YuPipeButton(onClick = {}, variant = YuPipeButtonVariant.Primary) {
                Text("Primary")
            }
            YuPipeButton(onClick = {}, variant = YuPipeButtonVariant.Secondary) {
                Text("Secondary")
            }
            YuPipeButton(onClick = {}, variant = YuPipeButtonVariant.Ghost) {
                Text("Ghost")
            }
            YuPipeButton(onClick = {}, variant = YuPipeButtonVariant.Destructive) {
                Text("Destructive")
            }
            YuPipeButton(onClick = {}, enabled = false) {
                Text("Disabled")
            }
            val previewColors = LocalYuPipeColors.current
            YuPipeIconButton(
                onClick = {},
                containerColor = previewColors.buttonSecondary,
                contentColor = previewColors.textPrimary,
            ) {
                Text("+", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
