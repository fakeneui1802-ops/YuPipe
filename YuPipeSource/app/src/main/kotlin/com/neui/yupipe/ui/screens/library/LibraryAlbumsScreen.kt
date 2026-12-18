/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.neui.yupipe.LocalPlayerAwareWindowInsets
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.constants.AlbumFilter
import com.neui.yupipe.constants.AlbumFilterKey
import com.neui.yupipe.constants.AlbumSortDescendingKey
import com.neui.yupipe.constants.AlbumSortType
import com.neui.yupipe.constants.AlbumSortTypeKey
import com.neui.yupipe.constants.HideExplicitKey
import com.neui.yupipe.constants.YtmSyncKey
import com.neui.yupipe.ui.component.ExpressivePullToRefreshBox
import com.neui.yupipe.ui.component.rememberRevealSeenState
import com.neui.yupipe.ui.component.revealOnAppear
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.utils.rememberEnumPreference
import com.neui.yupipe.utils.rememberPreference
import com.neui.yupipe.ui.screens.library.LibraryAlbumsViewModel

@Composable
fun LibraryAlbumsScreen(
    navController: NavController,
    onDeselect: () -> Unit,
    viewModel: LibraryAlbumsViewModel = hiltViewModel(),
) {
    LocalPlayerConnection.current ?: return

    var filter by rememberEnumPreference(AlbumFilterKey, AlbumFilter.LIKED)
    val (sortType, onSortTypeChange) =
        rememberEnumPreference(
            AlbumSortTypeKey,
            AlbumSortType.CREATE_DATE,
        )
    val (sortDescending, onSortDescendingChange) = rememberPreference(AlbumSortDescendingKey, true)
    val (ytmSync) = rememberPreference(YtmSyncKey, true)
    val hideExplicit by rememberPreference(key = HideExplicitKey, defaultValue = false)

    var isGridView by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (ytmSync) {
            withContext(Dispatchers.IO) {
                viewModel.sync()
            }
        }
    }

    val albums by viewModel.allAlbums.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val featuredAlbum = albums.firstOrNull()

    val filteredAlbums =
        if (hideExplicit) {
            albums.filter { !it.album.explicit }
        } else {
            albums
        }

    ExpressivePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.sync() },
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AlbumsControlsRow(
                filter = filter,
                sortType = sortType,
                sortDescending = sortDescending,
                isGridView = isGridView,
                onFilterChange = { filter = it },
                onSortTypeChange = onSortTypeChange,
                onSortDescendingChange = onSortDescendingChange,
                onViewModeChange = { isGridView = it },
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isGridView) {
                val revealSeenState = rememberRevealSeenState()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom).asPaddingValues(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
                ) {
                    item(span = { GridItemSpan(4) }, key = KEY_FEATURED_ALBUM_CARD) {
                        featuredAlbum?.let { album ->
                            FeaturedAlbumCard(
                                album = album,
                                navController = navController,
                            )
                        }
                    }

                    if (filteredAlbums.isEmpty()) {
                        item(span = { GridItemSpan(4) }, key = KEY_EMPTY_ALBUMS_GRID) {
                            AlbumsEmptySection()
                        }
                    } else {
                        itemsIndexed(
                            items = filteredAlbums,
                            key = { _, it -> it.id },
                            contentType = { _, _ -> CONTENT_TYPE_ALBUM_GRID_ITEM },
                        ) { index, album ->
                            AlbumGridItem(
                                album = album,
                                navController = navController,
                                modifier =
                                    Modifier.revealOnAppear(
                                        key = "library_album_${album.id}_$index",
                                        seenState = revealSeenState,
                                        delayMillis = minOf(index, 4) * 60,
                                    ),
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom).asPaddingValues(),
                    verticalArrangement = Arrangement.spacedBy(SettingsDimensions.LibraryItemGap),
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
                ) {
                    if (filteredAlbums.isEmpty()) {
                        item(key = KEY_EMPTY_ALBUMS_LIST) {
                            AlbumsEmptySection()
                        }
                    } else {
                        itemsIndexed(
                            items = filteredAlbums,
                            key = { _, it -> it.id },
                            contentType = { _, _ -> CONTENT_TYPE_ALBUM_LIST_ITEM },
                        ) { _, album ->
                            AlbumListRow(
                                album = album,
                                navController = navController,
                            )
                        }
                    }
                }
            }
        }
    }
}
