/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.innertube.search

import com.neui.yupipe.innertube.SearchFilter
import com.neui.yupipe.innertube.models.SearchSuggestions
import com.neui.yupipe.innertube.models.YouTubeLocale
import com.neui.yupipe.innertube.pages.SearchResult
import com.neui.yupipe.innertube.pages.SearchSummaryPage

interface YouTubeSearchFacade {
    suspend fun searchSuggestions(query: String): Result<SearchSuggestions>

    suspend fun searchSummary(
        query: String,
        useAccountContext: Boolean = true,
    ): Result<SearchSummaryPage>

    suspend fun search(
        query: String,
        filter: SearchFilter? = null,
        useAccountContext: Boolean = true,
        localeOverride: YouTubeLocale? = null,
    ): Result<SearchResult>

    suspend fun searchContinuation(
        continuation: String,
        useAccountContext: Boolean = true,
    ): Result<SearchResult>
}
