/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.neui.yupipe.ui.settings.SettingsDimensions

@Composable
internal fun AppearanceSettingsContent(
    state: AppearanceSettingsUiState,
    actions: AppearanceSettingsUiActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        AppearanceThemeSection(
            state = state,
            actions = actions,
        )
        AppearanceMiscSection(
            state = state,
            actions = actions,
        )
    }
}
