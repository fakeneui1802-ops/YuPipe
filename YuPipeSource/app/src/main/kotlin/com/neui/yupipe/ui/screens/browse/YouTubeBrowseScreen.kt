/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:Suppress("UNUSED_EXPRESSION")

package com.neui.yupipe.ui.screens.browse

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import com.neui.yupipe.ui.component.YuPipeButton
import com.neui.yupipe.ui.component.YuPipeButtonVariant
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.neui.yupipe.LocalPlayerAwareWindowInsets
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.R
import com.neui.yupipe.constants.ListItemHeight
import com.neui.yupipe.extensions.togglePlayPause
import com.neui.yupipe.innertube.models.AlbumItem
import com.neui.yupipe.innertube.models.ArtistItem
import com.neui.yupipe.innertube.models.PlaylistItem
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.models.toMediaMetadata
import com.neui.yupipe.playback.queues.YouTubeQueue
import com.neui.yupipe.ui.component.IconButton
import com.neui.yupipe.ui.component.LocalMenuState
import com.neui.yupipe.ui.component.NavigationTitle
import com.neui.yupipe.ui.navigation.containerTransformSource
import com.neui.yupipe.ui.component.YouTubeGridItem
import com.neui.yupipe.ui.component.YouTubeListItem
import com.neui.yupipe.ui.component.shimmer.GridItemPlaceHolder
import com.neui.yupipe.ui.component.shimmer.ShimmerHost
import com.neui.yupipe.ui.component.shimmer.TextPlaceholder
import com.neui.yupipe.ui.haptics.rememberYuPipeHaptics
import com.neui.yupipe.ui.menu.YouTubeAlbumMenu
import com.neui.yupipe.ui.menu.YouTubeArtistMenu
import com.neui.yupipe.ui.menu.YouTubePlaylistMenu
import com.neui.yupipe.ui.menu.YouTubeSongMenu
import com.neui.yupipe.ui.screens.browse.youtubeBrowseSongGridItem
import com.neui.yupipe.ui.utils.SnapLayoutInfoProvider
import com.neui.yupipe.ui.utils.backToMain
import com.neui.yupipe.ui.screens.browse.YouTubeBrowseUiState
import com.neui.yupipe.ui.screens.browse.YouTubeBrowseViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun YouTubeBrowseScreen(
    navController: NavController,
    viewModel: YouTubeBrowseViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val haptics = rememberYuPipeHaptics()
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()



    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    val title = (uiState as? YouTubeBrowseUiState.Success)?.result?.title.orEmpty()
                    Text(title)
                },
                navigationIcon = {
                    com.neui.yupipe.ui.component.YuPipeBackButton(
                        onClick = navController::navigateUp,
                        onLongClick = navController::backToMain,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { paddingValues ->
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
        ) {
            when (val state = uiState) {
                YouTubeBrowseUiState.Loading -> {
                    ShimmerHost(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        TextPlaceholder(
                            height = 36.dp,
                            modifier =
                                Modifier
                                    .padding(12.dp)
                                    .width(250.dp),
                        )
                        LazyRow {
                            items(4) {
                                GridItemPlaceHolder()
                            }
                        }
                    }
                }

                YouTubeBrowseUiState.Empty -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.no_results_found),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        YuPipeButton(
                            onClick = viewModel::retry,
                            variant = YuPipeButtonVariant.Primary,
                        ) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }

                is YouTubeBrowseUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(state.messageResId),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        YuPipeButton(
                            onClick = viewModel::retry,
                            variant = YuPipeButtonVariant.Primary,
                        ) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }

                is YouTubeBrowseUiState.Success -> {
                    val browseResult = state.result
                    val horizontalLazyGridItemWidthFactor = if (maxWidth * 0.475f >= 320.dp) 0.475f else 0.9f
                    val lazyGridState = rememberLazyGridState()
                    val snapLayoutInfoProvider =
                        remember(lazyGridState) {
                            SnapLayoutInfoProvider(
                                lazyGridState = lazyGridState,
                                positionInLayout = { layoutSize, itemSize ->
                                    (layoutSize * horizontalLazyGridItemWidthFactor / 2f - itemSize / 2f)
                                },
                            )
                        }
                    LazyColumn(
                        contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
                    ) {
                        browseResult.items.forEachIndexed { index, section ->
                            if (section.items.isNotEmpty()) {
                                val sectionKey = section.title ?: "browse_section_$index"

                                section.title?.let { title ->
                                    item(
                                        key = "title_$sectionKey",
                                        contentType = "section_title",
                                    ) {
                                        NavigationTitle(title)
                                    }
                                }

                                if (section.items.all { item -> item is SongItem }) {
                                    youtubeBrowseSongGridItem(
                                        sectionItems = section.items,
                                        lazyGridState = lazyGridState,
                                        snapLayoutInfoProvider = snapLayoutInfoProvider,
                                        mediaMetadata = mediaMetadata,
                                        isPlaying = isPlaying,
                                        menuState = menuState,
                                        navController = navController,
                                        playerConnection = playerConnection,
                                        sectionKey = "grid_$sectionKey",
                                    )
                                } else {
                                    item(
                                        key = "row_$sectionKey",
                                        contentType = "media_row",
                                    ) {
                                        LazyRow {
                                            items(
                                                items = section.items,
                                                key = { it.id },
                                                contentType = { it::class.java.simpleName },
                                            ) { item ->
                                                YouTubeGridItem(
                                                    item = item,
                                                    isActive =
                                                        when (item) {
                                                            is AlbumItem -> mediaMetadata?.album?.id == item.id
                                                            else -> false
                                                        },
                                                    isPlaying = isPlaying,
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
                                                            .combinedClickable(
                                                                onClick = {
                                                                    when (item) {
                                                                        is AlbumItem -> navController.navigate("album/${item.id}")
                                                                        is ArtistItem -> navController.navigate("artist/${item.id}")
                                                                        is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
                                                                        else -> Unit
                                                                    }
                                                                },
                                                                onLongClick = {
                                                                    haptics.longPress()
                                                                    menuState.show {
                                                                        when (item) {
                                                                            is SongItem -> YouTubeSongMenu(
                                                                                song = item,
                                                                                navController = navController,
                                                                                onDismiss = menuState::dismiss,
                                                                            )
                                                                            is AlbumItem -> YouTubeAlbumMenu(
                                                                                albumItem = item,
                                                                                navController = navController,
                                                                                onDismiss = menuState::dismiss,
                                                                            )
                                                                            is ArtistItem -> YouTubeArtistMenu(
                                                                                artist = item,
                                                                                onDismiss = menuState::dismiss,
                                                                            )
                                                                            is PlaylistItem -> YouTubePlaylistMenu(
                                                                                playlist = item,
                                                                                coroutineScope = coroutineScope,
                                                                                onDismiss = menuState::dismiss,
                                                                            )
                                                                            else -> Unit
                                                                        }
                                                                    }
                                                                },
                                                            )
                                                            .animateItem(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
