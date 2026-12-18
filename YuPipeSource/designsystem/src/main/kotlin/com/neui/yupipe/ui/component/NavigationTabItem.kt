/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.neui.yupipe.ui.screens.Screens
import com.neui.yupipe.ui.theme.yupipeCombinedClickable

import com.neui.yupipe.constants.NavigationTabContentPaddingVertical
import com.neui.yupipe.constants.NavigationTabIconSize
import com.neui.yupipe.constants.NavigationTabLabelSize
import com.neui.yupipe.constants.NavigationTabLabelTopPadding
import com.neui.yupipe.constants.NavigationTabPressedScale
import com.neui.yupipe.constants.NavigationTabSelectorInitialScale
import com.neui.yupipe.constants.NavigationTabSelectorVisibleThreshold
import com.neui.yupipe.constants.NavigationTabSelectorAlpha
import com.neui.yupipe.constants.NavigationTabSelectionDurationMs
import com.neui.yupipe.constants.NavigationTabContentDurationMs
import com.neui.yupipe.constants.NavigationTabSlotPaddingHorizontal
import com.neui.yupipe.constants.NavigationTabSlotPaddingVertical

@Composable
internal fun RowScope.NavigationTabItem(
    screen: Screens,
    selected: Boolean,
    pureBlack: Boolean,
    onClick: () -> Unit,
    onDoubleClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    drawSelector: Boolean = false,
) {
    val selectionFactor by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(
            durationMillis = NavigationTabSelectionDurationMs,
            easing = LinearOutSlowInEasing,
        ),
        label = "SelectionFactor",
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            NavBarColors.iconActive(pureBlack)
        } else {
            NavBarColors.iconInactive(pureBlack)
        },
        animationSpec = tween(durationMillis = NavigationTabContentDurationMs),
        label = "ContentColor",
    )

    Box(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(
                horizontal = NavigationTabSlotPaddingHorizontal,
                vertical = NavigationTabSlotPaddingVertical,
            )
            .clip(CircleShape)
            .yupipeCombinedClickable(
                pressedScale = NavigationTabPressedScale,
                onClick = onClick,
                onDoubleClick = onDoubleClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (drawSelector && selectionFactor > NavigationTabSelectorVisibleThreshold) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = lerp(NavigationTabSelectorInitialScale, 1.0f, selectionFactor)
                        scaleX = scale
                        scaleY = scale
                        alpha = selectionFactor
                    }
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = NavigationTabSelectorAlpha),
                        shape = CircleShape,
                    ),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = NavigationTabContentPaddingVertical),
        ) {
            Icon(
                painter = painterResource(if (selected) screen.iconIdActive else screen.iconIdInactive),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(NavigationTabIconSize),
            )
            Text(
                text = stringResource(screen.titleId),
                color = contentColor,
                fontSize = NavigationTabLabelSize,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier.padding(top = NavigationTabLabelTopPadding),
            )
        }
    }
}