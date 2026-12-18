/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.search

import com.neui.yupipe.data.repository.SettingsRepository
import com.neui.yupipe.repository.SearchHistoryRepository
import javax.inject.Inject

class AddSearchHistoryUseCase @Inject constructor(
    private val searchHistoryRepository: SearchHistoryRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(query: String) {
        if (query.isNotEmpty() && !settingsRepository.isSearchHistoryPaused()) {
            searchHistoryRepository.insertSearchHistory(query)
        }
    }
}
