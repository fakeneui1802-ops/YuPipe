/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.neui.yupipe.LocalAnimationsDisabled
import com.neui.yupipe.R
import com.neui.yupipe.constants.PlaylistSongSortType
import com.neui.yupipe.constants.PlaylistSortType
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.TestThemeWrapper
import com.neui.yupipe.ui.theme.ThemePreviews
import com.neui.yupipe.ui.theme.yupipeClickable
import com.neui.yupipe.ui.theme.yupipeGlassCard

@Composable
fun YuPipeSortPill(
    sortTypeLabel: String,
    sortDescending: Boolean,
    onSortTypeClick: () -> Unit,
    onSortDescendingToggle: () -> Unit,
    modifier: Modifier = Modifier,
    showSortDirection: Boolean = true,
) {
    val animationsDisabled = LocalAnimationsDisabled.current
    val rotationState = animateFloatAsState(
        targetValue = if (sortDescending) 0f else 180f,
        animationSpec = if (animationsDisabled) {
            snap()
        } else {
            spring(dampingRatio = 0.62f, stiffness = 320f)
        },
        label = "yupipeSortPillDirection",
    )

    val hasArtworkSurface = LocalArtworkSurfaceColor.current != null
    val yupipeColors = LocalYuPipeColors.current
    val pillBackground =
        if (hasArtworkSurface) {
            yupipeColors.artworkGlassBackground
        } else {
            yupipeColors.glassBackground
        }
    val pillBorder =
        if (hasArtworkSurface) {
            yupipeColors.artworkGlassBorder
        } else {
            yupipeColors.glassBorder
        }

    Row(
        modifier = modifier
            .height(40.dp)
            .yupipeGlassCard(
                shape = CircleShape,
                backgroundColor = pillBackground,
                borderColor = pillBorder,
            )
            .padding(start = 14.dp, end = if (showSortDirection) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .yupipeClickable(
                    pressedScale = 0.975f,
                    onClick = onSortTypeClick,
                )
                .clip(CircleShape)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = sortTypeLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Icon(
                painter = painterResource(R.drawable.expand_more),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }

        if (showSortDirection) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .yupipeClickable(onClick = onSortDescendingToggle)
                    .clip(CircleShape)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_downward),
                    contentDescription = stringResource(
                        if (sortDescending) {
                            R.string.sort_order_descending
                        } else {
                            R.string.sort_order_ascending
                        },
                    ),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = rotationState.value },
                )
            }
        }
    }
}

@Composable
inline fun <reified T : Enum<T>> YuPipeSortHeader(
    sortType: T,
    sortDescending: Boolean,
    crossinline onSortTypeChange: (T) -> Unit,
    noinline onSortDescendingChange: (Boolean) -> Unit,
    crossinline sortTypeText: (T) -> Int,
    modifier: Modifier = Modifier,
    showDescending: Boolean? = true,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val allowDescending = when (sortType) {
        is PlaylistSongSortType -> sortType != PlaylistSongSortType.CUSTOM
        is PlaylistSortType -> sortType != PlaylistSortType.CUSTOM
        else -> true
    }
    val showSortDirection = showDescending == true && allowDescending

    Box(modifier = modifier.padding(vertical = 8.dp)) {
        YuPipeSortPill(
            sortTypeLabel = stringResource(sortTypeText(sortType)),
            sortDescending = sortDescending,
            onSortTypeClick = { menuExpanded = true },
            onSortDescendingToggle = { onSortDescendingChange(!sortDescending) },
            showSortDirection = showSortDirection,
        )

        YuPipeDropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.widthIn(min = 172.dp),
        ) {
            enumValues<T>().forEach { type ->
                YuPipeDropdownMenuItem(
                    text = stringResource(sortTypeText(type)),
                    selected = sortType == type,
                    onClick = {
                        onSortTypeChange(type)
                        menuExpanded = false
                    },
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun YuPipeSortPillPreview() {
    TestThemeWrapper {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            YuPipeSortPill(
                sortTypeLabel = "Date added",
                sortDescending = true,
                onSortTypeClick = {},
                onSortDescendingToggle = {},
            )
            YuPipeSortPill(
                sortTypeLabel = "Name",
                sortDescending = false,
                onSortTypeClick = {},
                onSortDescendingToggle = {},
            )
        }
    }
}
