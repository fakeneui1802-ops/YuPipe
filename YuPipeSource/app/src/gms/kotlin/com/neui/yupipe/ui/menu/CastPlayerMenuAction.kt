/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.neui.yupipe.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.neui.yupipe.R
import com.neui.yupipe.cast.CastScreenState
import com.neui.yupipe.cast.CastUiState
import com.neui.yupipe.cast.CastViewModel
import com.neui.yupipe.ui.component.NewAction
import com.neui.yupipe.ui.component.YuPipePopupSheet
import com.neui.yupipe.ui.settings.SettingsDimensions

@Composable
fun rememberCastPlayerMenuAction(): NewAction? {
    val viewModel: CastViewModel = viewModel()
    val routePickerViewModel: CastRoutePickerViewModel = viewModel()
    val screenState by viewModel.screenState.collectAsStateWithLifecycle()
    val isRoutePickerVisible by viewModel.isRoutePickerVisible.collectAsStateWithLifecycle()
    val routePickerState by routePickerViewModel.screenState.collectAsStateWithLifecycle()
    val castState = (screenState as? CastScreenState.Success)?.uiState ?: return null
    if (!castState.isAvailable) return null

    if (isRoutePickerVisible) {
        CastRoutePickerBottomSheet(
            castState = castState,
            screenState = routePickerState,
            onDismissRequest = viewModel::hideRoutePicker,
            onStartDiscovery = routePickerViewModel::startDiscovery,
            onStopDiscovery = routePickerViewModel::stopDiscovery,
            onRouteClick =
                remember(routePickerViewModel, viewModel) {
                    { routeId: String ->
                        if (routePickerViewModel.selectRoute(routeId)) {
                            viewModel.hideRoutePicker()
                        }
                    }
                },
            onDisconnect =
                remember(viewModel) {
                    {
                        viewModel.disconnect()
                        viewModel.hideRoutePicker()
                    }
                },
        )
    }

    val text = stringResource(R.string.cast)
    return NewAction(
        icon = {
            Icon(
                painter = painterResource(androidx.media3.cast.R.drawable.media_route_button_disconnected),
                contentDescription = null,
                tint = Color.White.copy(alpha = SettingsDimensions.YuPipeRowIconAlpha),
                modifier = Modifier.size(SettingsDimensions.RowIconInnerSize),
            )
        },
        text = text,
        onClick = viewModel::showRoutePicker,
    )
}

@Composable
private fun CastRoutePickerBottomSheet(
    castState: CastUiState,
    screenState: CastRoutePickerScreenState,
    onDismissRequest: () -> Unit,
    onStartDiscovery: () -> Unit,
    onStopDiscovery: () -> Unit,
    onRouteClick: (String) -> Unit,
    onDisconnect: () -> Unit,
) {
    DisposableEffect(onStartDiscovery, onStopDiscovery) {
        onStartDiscovery()
        onDispose(onStopDiscovery)
    }

    YuPipePopupSheet(
        visible = true,
        onDismiss = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            CastRoutePickerHeader(onDismissRequest = onDismissRequest)

            CastRoutePickerStatus(
                castState = castState,
                screenState = screenState,
                onDisconnect = onDisconnect,
            )

            CastRoutePickerContent(
                screenState = screenState,
                onRouteClick = onRouteClick,
            )
        }
    }
}
