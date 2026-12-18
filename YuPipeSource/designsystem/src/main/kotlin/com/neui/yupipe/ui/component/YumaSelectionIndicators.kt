/* YuPipe (2026) | Original work by MuwMix / GPL-3.0 License */

package com.neui.yupipe.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.neui.yupipe.designsystem.R
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.YuPipeMotion
import com.neui.yupipe.ui.theme.yupipeClickable
import com.neui.yupipe.ui.theme.yupipeToggleable

private val IndicatorSize = 22.dp
private val CheckboxCornerRadius = 7.dp
private val IndicatorBorderWidth = 1.5.dp
private val CheckIconSize = 14.dp
private val RadioInnerDotSize = 10.dp

@Composable
fun YuPipeCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val yupipeColors = LocalYuPipeColors.current
    val shape = RoundedCornerShape(CheckboxCornerRadius)
    val targetContainer = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent
    val targetBorder = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = YuPipeMotion.snappySpec(),
        label = "YuPipeCheckboxContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = YuPipeMotion.snappySpec(),
        label = "YuPipeCheckboxBorder",
    )

    val interactiveModifier = if (onCheckedChange != null) {
        Modifier.yupipeToggleable(
            value = checked,
            enabled = enabled,
            role = Role.Checkbox,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(interactiveModifier)
            .alpha(if (enabled) 1f else SettingsDimensions.AlphaDisabled)
            .size(IndicatorSize)
            .clip(shape)
            .background(containerColor, shape)
            .border(IndicatorBorderWidth, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = fadeIn(YuPipeMotion.snappySpec()) + scaleIn(YuPipeMotion.snappySpec(), initialScale = 0.6f),
            exit = fadeOut(YuPipeMotion.snappySpec()) + scaleOut(YuPipeMotion.snappySpec(), targetScale = 0.6f),
        ) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = null,
                tint = yupipeColors.chipSelectedContent,
                modifier = Modifier.size(CheckIconSize),
            )
        }
    }
}

@Composable
fun YuPipeRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val targetBorder = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = YuPipeMotion.snappySpec(),
        label = "YuPipeRadioBorder",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = YuPipeMotion.snappySpec(),
        label = "YuPipeRadioDotScale",
    )

    val interactiveModifier = if (onClick != null) {
        Modifier
            .semantics {
                this.role = Role.RadioButton
                this.selected = selected
            }
            .yupipeClickable(
                enabled = enabled,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(interactiveModifier)
            .alpha(if (enabled) 1f else SettingsDimensions.AlphaDisabled)
            .size(IndicatorSize)
            .clip(CircleShape)
            .border(IndicatorBorderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (dotScale > 0.01f) {
            Box(
                modifier = Modifier
                    .size(RadioInnerDotSize * dotScale)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
    }
}
