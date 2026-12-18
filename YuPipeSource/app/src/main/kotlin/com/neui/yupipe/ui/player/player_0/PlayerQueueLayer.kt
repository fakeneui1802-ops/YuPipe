/*
 * YuPipe (2026) | Original work by MuwMix
 * https://github.com/MuwMx/YuPipe
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.player.player_0

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.ui.player.player_0.buttons.PlayerAction
import com.neui.yupipe.ui.player.player_0.scoped.ActiveDragSheet
import com.neui.yupipe.ui.player.player_0.scoped.SheetVerticalDragGestureHandler
import com.neui.yupipe.ui.player.queue_0.QueueScreen
import com.neui.yupipe.ui.state.PlayerUiState
import com.neui.yupipe.ui.state.QueueUiState

@Composable
internal fun PlayerQueueLayer(
    state: PlayerUiState,
    queueState: QueueUiState,
    queueFractionProvider: () -> Float,
    onAction: (PlayerAction) -> Unit,
    onCloseQueueClick: () -> Unit = {},
    onMoreQueueClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    dragHandler: SheetVerticalDragGestureHandler? = null,
) {
    val playerConnection = LocalPlayerConnection.current
    var isQueueReordering by remember { mutableStateOf(false) }
    val initialTrackIndex = remember {
        queueState.currentWindowIndex.takeIf { it in queueState.queueWindows.indices } ?: 0
    }
    val queueListState = rememberLazyListState(initialFirstVisibleItemIndex = initialTrackIndex)

    val isQueueVisible by remember {
        derivedStateOf { queueFractionProvider() > 0.05f }
    }

    val currentPlayingUid =
        queueState.queueWindows.getOrNull(queueState.currentWindowIndex)?.uid

    LaunchedEffect(isQueueVisible, currentPlayingUid) {
        if (isQueueVisible && currentPlayingUid != null) {
            val targetIndex = (queueState.currentWindowIndex - 1).coerceAtLeast(0)
            queueListState.scrollToItem(targetIndex)
        }
    }

    val canDragQueue by remember(queueListState, isQueueReordering) {
        derivedStateOf {
            queueFractionProvider() > 0.05f &&
                    !isQueueReordering &&
                    queueListState.firstVisibleItemIndex == 0 &&
                    queueListState.firstVisibleItemScrollOffset == 0
        }
    }
    val queueNestedScrollConnection = remember(dragHandler, playerConnection) {
        dragHandler?.createNestedScrollConnection(
            canDragProvider = {
                canDragQueue &&
                        playerConnection?.service?.hasPreviousQueuePage() != true
            },
            targetSheet = ActiveDragSheet.QUEUE
        )
    }

    PlayerOverlaySheet(
        fractionProvider = queueFractionProvider,
        backgroundColor = Color.Transparent,
        modifier = modifier,
        showDragHandle = true,
        matchVisibleHeight = true,
        dragHandler = dragHandler,
        headerContent = {
            val isHeaderVisible by remember {
                derivedStateOf { queueFractionProvider() > 0.85f }
            }

            if (isHeaderVisible) {
                QueueSheetHeader(
                    queueState = queueState,
                    queueFractionProvider = queueFractionProvider,
                    onCloseClick = onCloseQueueClick,
                    onMoreQueueClick = onMoreQueueClick,
                    onToggleAutoMix = { onAction(PlayerAction.ToggleAutoMix) },
                    isAutoMixEnabled = state.isAutoMixEnabled,
                    state = state,
                    isVisible = true,
                    onAction = onAction,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (queueNestedScrollConnection != null && !isQueueReordering) {
                        Modifier.nestedScroll(queueNestedScrollConnection)
                    } else {
                        Modifier
                    }
                )
        ) {
            val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val contentPadding = remember(navBottomPadding) {
                PaddingValues(
                    top = 28.dp,
                    bottom = navBottomPadding + 24.dp,
                )
            }

            QueueScreen(
                state = queueState,
                onAction = onAction,
                queueFractionProvider = queueFractionProvider,
                isSheetActive = isQueueVisible,
                onCloseClick = onCloseQueueClick,
                lazyListState = queueListState,
                contentPadding = contentPadding,
                onReorderStateChange = { isQueueReordering = it },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
