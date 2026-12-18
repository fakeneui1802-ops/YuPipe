/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.artist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.neui.yupipe.ui.component.glass.GlassState
import com.neui.yupipe.ui.component.glass.glassRoot
import com.neui.yupipe.ui.component.glass.rememberGlassState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.neui.yupipe.LocalPlayerAwareWindowInsets
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.R
import com.neui.yupipe.constants.GridThumbnailHeight
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.extensions.togglePlayPause
import com.neui.yupipe.innertube.models.AlbumItem
import com.neui.yupipe.innertube.models.ArtistItem
import com.neui.yupipe.innertube.models.PlaylistItem
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.pages.ArtistItemsPageLayout
import com.neui.yupipe.playback.queues.ListQueue
import com.neui.yupipe.ui.component.IconButton
import com.neui.yupipe.ui.component.LocalMenuState
import com.neui.yupipe.ui.component.YouTubeGridItem
import com.neui.yupipe.ui.component.YouTubeListItem
import com.neui.yupipe.ui.component.shimmer.GridItemPlaceHolder
import com.neui.yupipe.ui.component.shimmer.ListItemPlaceHolder
import com.neui.yupipe.ui.component.shimmer.ShimmerHost
import com.neui.yupipe.ui.navigation.containerTransformSource
import com.neui.yupipe.ui.screens.album.AlbumErrorContent
import com.neui.yupipe.ui.haptics.rememberYuPipeHaptics
import com.neui.yupipe.ui.scaffold.HeaderGlassBackdrop
import com.neui.yupipe.ui.scaffold.rememberHeaderScrollProgress
import com.neui.yupipe.ui.screens.artist.ArtistItemsViewModel
import com.neui.yupipe.ui.theme.yupipeClickable

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ArtistItemsScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: ArtistItemsViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val haptics = rememberYuPipeHaptics()
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val lazyListState = rememberLazyListState()
    val lazyGridState = rememberLazyGridState()
    val glassState = rememberGlassState()
    val listProgress = rememberHeaderScrollProgress(
        lazyListState = lazyListState,
        hasCollapsibleHeader = false,
        standardThreshold = 48.dp,
    )
    val gridProgress = rememberHeaderScrollProgress(
        lazyGridState = lazyGridState,
        hasCollapsibleHeader = false,
        standardThreshold = 48.dp,
    )
    val coroutineScope = rememberCoroutineScope()

    val title by viewModel.title.collectAsStateWithLifecycle()
    val itemsPage by viewModel.itemsPage.collectAsStateWithLifecycle()
    val itemsLayout by viewModel.itemsLayout.collectAsStateWithLifecycle()
    val loadFailed by viewModel.loadFailed.collectAsStateWithLifecycle()

    val headerProgress = if (itemsLayout == ArtistItemsPageLayout.GRID) gridProgress else listProgress

    LaunchedEffect(lazyListState) {
        snapshotFlow {
            lazyListState.layoutInfo.visibleItemsInfo.any { it.key == "loading" }
        }.collect { shouldLoadMore ->
            if (!shouldLoadMore) return@collect
            viewModel.loadMore()
        }
    }

    LaunchedEffect(lazyGridState) {
        snapshotFlow {
            lazyGridState.layoutInfo.visibleItemsInfo.any { it.key == "loading" }
        }.collect { shouldLoadMore ->
            if (!shouldLoadMore) return@collect
            viewModel.loadMore()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        if (itemsPage == null && loadFailed) {
            AlbumErrorContent(
                isNotFound = false,
                topPadding = 0.dp,
                onRetry = viewModel::retry,
                modifier = Modifier.windowInsetsPadding(LocalPlayerAwareWindowInsets.current),
            )
        } else if (itemsPage == null) {
            ShimmerHost(
                modifier = Modifier.windowInsetsPadding(LocalPlayerAwareWindowInsets.current),
            ) {
                repeat(8) {
                    ListItemPlaceHolder()
                }
            }
        } else if (itemsLayout == ArtistItemsPageLayout.LIST && itemsPage?.items?.firstOrNull() is SongItem) {
            LazyColumn(
                state = lazyListState,
                contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
                modifier = Modifier.fillMaxSize().glassRoot(glassState),
            ) {
                items(
                    items = itemsPage?.items.orEmpty().distinctBy { it.id },
                    key = { "artist_items_${it.contentKey}" },
                    contentType = { it.contentType },
                ) { item ->
                    YouTubeListItem(
                        item = item,
                        isActive = item.isActive(mediaMetadata),
                        isPlaying = isPlaying,
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    showYTItemMenu(
                                        menuState = menuState,
                                        item = item,
                                        navController = navController,
                                        coroutineScope = coroutineScope,
                                    )
                                },
                                onLongClick = {},
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_vert),
                                    contentDescription = null,
                                )
                            }
                        },
                        modifier =
                            Modifier
                                .containerTransformSource(
                                    key =
                                        when (item) {
                                            is AlbumItem -> "album-${item.id}"
                                            is ArtistItem -> "artist-${item.id}"
                                            is PlaylistItem -> "playlist-${item.id}"
                                            else -> null
                                        },
                                    coverUrl = item.thumbnail,
                                )
                                .clickable {
                                    if (item is SongItem) {
                                        if (item.id == mediaMetadata?.id) {
                                            playerConnection.player.togglePlayPause()
                                        } else {
                                            val songs =
                                                itemsPage
                                                    ?.items
                                                    .orEmpty()
                                                    .filterIsInstance<SongItem>()
                                            playerConnection.playQueue(
                                                ListQueue(
                                                    title = title,
                                                    items = songs.map { it.toMediaItem() },
                                                    startIndex = songs.indexOfFirst { it.id == item.id }.coerceAtLeast(0),
                                                ),
                                            )
                                        }
                                    } else {
                                        onYTItemClick(
                                            item = item,
                                            navController = navController,
                                            playerConnection = playerConnection,
                                        )
                                    }
                                },
                    )
                }

                if (itemsPage?.continuation != null) {
                    item(key = "loading") {
                        ShimmerHost {
                            repeat(3) {
                                ListItemPlaceHolder()
                            }
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                state = lazyGridState,
                columns = GridCells.Adaptive(minSize = GridThumbnailHeight + 24.dp),
                contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
                modifier = Modifier.fillMaxSize().glassRoot(glassState),
            ) {
                items(
                    items = itemsPage?.items.orEmpty().distinctBy { it.id },
                    key = { "artist_items_${it.contentKey}" },
                    contentType = { it.contentType },
                ) { item ->
                    YouTubeGridItem(
                        item = item,
                        isActive = item.isActive(mediaMetadata),
                        isPlaying = isPlaying,
                        fillMaxWidth = true,
                        coroutineScope = coroutineScope,
                        modifier =
                            Modifier
                                .containerTransformSource(
                                    key =
                                        when (item) {
                                            is AlbumItem -> "album-${item.id}"
                                            is ArtistItem -> "artist-${item.id}"
                                            is PlaylistItem -> "playlist-${item.id}"
                                            else -> null
                                        },
                                    coverUrl = item.thumbnail,
                                )
                                .yupipeClickable(
                                    pressedScale = 0.96f,
                                    onLongClick = {
                                        haptics.longPress()
                                        showYTItemMenu(
                                            menuState = menuState,
                                            item = item,
                                            navController = navController,
                                            coroutineScope = coroutineScope,
                                        )
                                    },
                                    onClick = {
                                        onYTItemClick(
                                            item = item,
                                            navController = navController,
                                            playerConnection = playerConnection,
                                        )
                                    },
                                ).animateItem(),
                    )
                }

                if (itemsPage?.continuation != null) {
                    item(key = "loading") {
                        ShimmerHost(Modifier.animateItem()) {
                            GridItemPlaceHolder(fillMaxWidth = true)
                        }
                    }
                }
            }
        }

        HeaderGlassBackdrop(
            progress = headerProgress,
            hasCollapsibleHeader = false,
            glassState = glassState,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        TopAppBar(
            modifier = Modifier.align(Alignment.TopCenter),
            scrollBehavior = scrollBehavior,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
            ),
            title = { Text(title) },
            navigationIcon = {
                TopAppBarBackButton(navController = navController)
            },
            actions = {
                val songs = itemsPage?.items.orEmpty().filterIsInstance<SongItem>()
                if (songs.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            playerConnection.playQueue(
                                ListQueue(
                                    title = title,
                                    items = songs.map { it.toMediaItem() },
                                ),
                            )
                        },
                        onLongClick = {},
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.play),
                            contentDescription = null,
                        )
                    }
                    IconButton(
                        onClick = {
                            playerConnection.playQueue(
                                ListQueue(
                                    title = title,
                                    items = songs.shuffled().map { it.toMediaItem() },
                                ),
                            )
                        },
                        onLongClick = {},
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.shuffle),
                            contentDescription = null,
                        )
                    }
                }
            },
        )
    }
}