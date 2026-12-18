/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.home

import androidx.compose.foundation.lazy.LazyListScope
import com.neui.yupipe.home.HomeAction
import com.neui.yupipe.home.HomeUiState

internal fun LazyListScope.homeCategoryChipsSection(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
) {
    if (!uiState.showCategoryChips) return

    item(
        key = "home_category_chips",
        contentType = "category_chips",
    ) {
        val chips = uiState.homePage?.chips
        if (!chips.isNullOrEmpty()) {
            HomeCategoryChips(
                chips = chips,
                selectedChip = uiState.selectedChip,
                onChipSelected = { onAction(HomeAction.SelectChip(it)) },
            )
        }
    }
}