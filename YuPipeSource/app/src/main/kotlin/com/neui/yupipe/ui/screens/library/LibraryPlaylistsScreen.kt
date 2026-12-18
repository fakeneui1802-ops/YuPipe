/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.neui.yupipe.ui.main.LocalDatabase
import com.neui.yupipe.LocalPlayerAwareWindowInsets
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.R
import com.neui.yupipe.constants.EnableSpotifyKey
import com.neui.yupipe.constants.PlaylistSortDescendingKey
import com.neui.yupipe.constants.PlaylistSortType
import com.neui.yupipe.constants.PlaylistSortTypeKey
import com.neui.yupipe.constants.PureBlackKey
import com.neui.yupipe.constants.SpotifyConnectedKey
import com.neui.yupipe.db.entities.Playlist
import com.neui.yupipe.extensions.move
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.playback.queues.ListQueue
import com.neui.yupipe.spotify.Spotify
import com.neui.yupipe.spotify.SpotifyAccountViewModel
import com.neui.yupipe.spotify.SpotifyLibraryViewModel
import com.neui.yupipe.ui.component.rememberRevealSeenState
import com.neui.yupipe.ui.component.revealOnAppear
import com.neui.yupipe.spotify.SpotifyLikedSongsQueue
import com.neui.yupipe.spotify.SpotifyPlaybackResolver
import com.neui.yupipe.spotify.models.SpotifyPlaylist
import com.neui.yupipe.spotify.spotifyAwareQueue
import com.neui.yupipe.spotify.toPlaceholderMetadata
import com.neui.yupipe.ui.component.CreatePlaylistDialog
import com.neui.yupipe.ui.component.ExpressivePullToRefreshBox
import com.neui.yupipe.ui.component.LibraryEmptyState
import com.neui.yupipe.ui.component.LocalMenuState
import com.neui.yupipe.ui.component.SpotifyLibraryPlaylistListItem
import com.neui.yupipe.ui.component.SpotifyLikedSongsListCard
import com.neui.yupipe.ui.haptics.rememberYuPipeHaptics
import com.neui.yupipe.ui.menu.SpotifyPlaylistMenu
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.YuPipeSegmentPosition
import com.neui.yupipe.utils.rememberEnumPreference
import com.neui.yupipe.utils.rememberPreference
import com.neui.yupipe.utils.reportException
import com.neui.yupipe.ui.screens.library.LibraryPlaylistsViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryPlaylistsScreen(
    navController: NavController,
    filterContent: (@Composable () -> Unit)?,
    selectedTagIds: Set<String>,
    viewModel: LibraryPlaylistsViewModel = hiltViewModel(),
    spotifyLibraryViewModel: SpotifyLibraryViewModel = hiltViewModel(),
    spotifyAccountViewModel: SpotifyAccountViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val menuState = LocalMenuState.current
    val coroutineScope = rememberCoroutineScope()
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current
    val haptics = rememberYuPipeHaptics()

    val (enableSpotify) = rememberPreference(EnableSpotifyKey, true)
    val spotifyConnected by rememberPreference(SpotifyConnectedKey, defaultValue = false)
    val spotifyAccountState by spotifyAccountViewModel.uiState.collectAsStateWithLifecycle()
    val spotifyPlaylists by spotifyLibraryViewModel.playlists.collectAsStateWithLifecycle()
    val likedSongsTotal by spotifyLibraryViewModel.likedSongsTotal.collectAsStateWithLifecycle()
    val isSpotifyActive = enableSpotify && (spotifyAccountState.isAuthenticated || spotifyConnected)
    val showSpotifyLikedSongs = isSpotifyActive && (likedSongsTotal > 0 || spotifyAccountState.isAuthenticated)

    val playSpotifyPlaylist: (SpotifyPlaylist) -> Unit = { playlist ->
        playerConnection?.let { conn ->
            coroutineScope.launch {
                val items =
                    try {
                        spotifyLibraryViewModel.playlistTracks(playlist.id).mapNotNull { it.toPlaceholderMetadata() }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        reportException(e)
                        return@launch
                    }
                if (items.isNotEmpty()) conn.playQueue(spotifyAwareQueue(playlist.name, items))
            }
        }
    }

    val showSpotifyPlaylistMenu: (SpotifyPlaylist) -> Unit = { playlist ->
        menuState.show {
            SpotifyPlaylistMenu(
                playlist = playlist,
                navController = navController,
                onOpen = { navController.navigate("spotify_playlist/${playlist.id}") },
                onDismiss = menuState::dismiss,
            )
        }
    }

    val playSpotifyLikedSongs: () -> Unit = {
        playerConnection?.let { conn ->
            coroutineScope.launch {
                val preloadTrack = Spotify.likedSongs(limit = 1, offset = 0).getOrNull()?.items?.firstOrNull()?.track
                val preloadItem = preloadTrack?.let { SpotifyPlaybackResolver.resolveToMetadata(it) }
                conn.playQueue(
                    SpotifyLikedSongsQueue(
                        title = context.getString(R.string.spotify_liked_songs),
                        preloadItem = preloadItem,
                    ),
                )
            }
        }
    }

    val (sortType, onSortTypeChange) =
        rememberEnumPreference(
            PlaylistSortTypeKey,
            PlaylistSortType.CUSTOM,
        )
    val (sortDescending, onSortDescendingChange) = rememberPreference(PlaylistSortDescendingKey, true)
    var locked by rememberSaveable { mutableStateOf(true) }
    val isDarkTheme = isSystemInDarkTheme()
    val pureBlack by rememberPreference(PureBlackKey, defaultValue = false)

    val playlists by viewModel.allPlaylists.collectAsStateWithLifecycle()
    val filteredPlaylistIds: List<String>? by database
        .playlistIdsByTags(
            if (selectedTagIds.isEmpty()) emptyList() else selectedTagIds.toList(),
        ).collectAsStateWithLifecycle(initialValue = null)

    var showHidden by rememberSaveable { mutableStateOf(false) }

    val visiblePlaylists =
        remember(playlists, selectedTagIds, filteredPlaylistIds, showHidden) {
            val filterIds = filteredPlaylistIds
            playlists.filter { playlist ->
                val name = playlist.playlist.name
                val matchesName = !name.contains("episode", ignoreCase = true)
                val matchesTags = selectedTagIds.isEmpty() || (filterIds != null && playlist.id in filterIds)
                val matchesVisibility = showHidden || !playlist.playlist.isHidden
                matchesName && matchesTags && matchesVisibility
            }
        }
    val displayedSpotifyPlaylists =
        remember(isSpotifyActive, spotifyPlaylists, visiblePlaylists) {
            if (!isSpotifyActive) {
                emptyList()
            } else {
                val localSpotifyIds = visiblePlaylists.mapNotNullTo(HashSet()) { it.playlist.spotifyId }
                spotifyPlaylists.filter { it.id !in localSpotifyIds }
            }
        }
    val mutablePlaylists = remember { mutableStateListOf<Playlist>() }

    var isGridView by rememberSaveable { mutableStateOf(false) }
    var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    var pendingPlaylistOrderUpdate by remember { mutableStateOf(false) }
    val listHeaderOffset = if (showSpotifyLikedSongs) 1 else 0
    val reorderableState =
        rememberReorderableLazyListState(
            lazyListState = lazyListState,
            scrollThresholdPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
        ) { from, to ->
            val fromIndex = from.index - listHeaderOffset
            val toIndex = to.index - listHeaderOffset
            if (fromIndex in mutablePlaylists.indices && toIndex in mutablePlaylists.indices) {
                mutablePlaylists.move(fromIndex, toIndex)
                pendingPlaylistOrderUpdate = true
            }
        }

    LaunchedEffect(visiblePlaylists) {
        mutablePlaylists.clear()
        mutablePlaylists.addAll(visiblePlaylists)
    }

    LaunchedEffect(reorderableState.isAnyItemDragging) {
        if (!reorderableState.isAnyItemDragging && pendingPlaylistOrderUpdate) {
            viewModel.updateCustomPlaylistOrder(
                mergeVisiblePlaylistOrder(
                    currentOrder = playlists,
                    visibleOrder = mutablePlaylists,
                ),
            )
            pendingPlaylistOrderUpdate = false
        }
    }

    // Dialog launcher
    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
        )
    }

    ExpressivePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.sync() },
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ControlRow(
                sortType = sortType,
                sortDescending = sortDescending,
                isGridView = isGridView,
                locked = locked,
                showHidden = showHidden,
                onSortTypeChange = onSortTypeChange,
                onSortDescendingChange = onSortDescendingChange,
                onLockedChange = { locked = it },
                onGridViewChange = { isGridView = it },
                onShowHiddenChange = { showHidden = it },
                onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                filterContent = filterContent,
            )

            // Main Content
            if (isGridView) {
                val revealSeenState = rememberRevealSeenState()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom).asPaddingValues(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
                ) {
                    if (showSpotifyLikedSongs) {
                        item(
                            span = { GridItemSpan(maxLineSpan) },
                            key = "spotify_liked_songs",
                            contentType = "spotify_liked_songs",
                        ) {
                            SpotifyLikedSongsListCard(
                                likedSongsTotal = likedSongsTotal,
                                position = YuPipeSegmentPosition.Single,
                                onClick = { navController.navigate("spotify_liked_songs") },
                                onPlay = playSpotifyLikedSongs,
                            )
                        }
                    }

                    if (visiblePlaylists.isEmpty() && displayedSpotifyPlaylists.isEmpty()) {
                        if (selectedTagIds.isEmpty() || filteredPlaylistIds != null) {
                            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }, key = KEY_EMPTY_PLAYLISTS_GRID) {
                                LibraryEmptyState(
                                    iconRes = R.drawable.queue_music,
                                    titleRes = R.string.no_playlists_yet,
                                    subtitleRes = R.string.library_playlists_subtitle,
                                    modifier = Modifier.padding(vertical = 24.dp),
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = visiblePlaylists,
                            key = { _, playlist -> playlist.id },
                            contentType = { _, _ -> CONTENT_TYPE_PLAYLIST_GRID },
                        ) { index, playlist ->
                            PlaylistGridCard(
                                playlist = playlist,
                                onClick = {
                                    openPlaylist(navController, playlist)
                                },
                                onPlay = {
                                    playerConnection?.let { conn ->
                                        coroutineScope.launch {
                                            database.playlistSongs(playlist.id).firstOrNull()?.let { songs ->
                                                if (songs.isNotEmpty()) {
                                                    conn.playQueue(ListQueue(items = songs.map { it.song.toMediaItem() }))
                                                }
                                            }
                                        }
                                    }
                                },
                                onLongClick = {
                                    haptics.longPress()
                                    menuState.show {
                                        triggerPlaylistMenu(playlist, coroutineScope, menuState)
                                    }
                                },
                                modifier =
                                    Modifier.revealOnAppear(
                                        key = "library_playlist_${playlist.id}_$index",
                                        seenState = revealSeenState,
                                        delayMillis = minOf(index, 4) * 60,
                                    ),
                            )
                        }
                        itemsIndexed(
                            items = displayedSpotifyPlaylists,
                            key = { _, playlist -> "spotify_${playlist.id}" },
                            contentType = { _, _ -> "spotify_playlist_grid" },
                        ) { index, playlist ->
                            SpotifyLibraryPlaylistGridCard(
                                playlist = playlist,
                                onClick = { navController.navigate("spotify_playlist/${playlist.id}") },
                                onLongClick = {
                                    haptics.longPress()
                                    showSpotifyPlaylistMenu(playlist)
                                },
                                onPlay = { playSpotifyPlaylist(playlist) },
                                modifier =
                                    Modifier.revealOnAppear(
                                        key = "library_spotify_playlist_${playlist.id}_$index",
                                        seenState = revealSeenState,
                                        delayMillis = minOf(index, 4) * 60,
                                    ),
                            )
                        }
                    }
                }
            } else {
                val listPlaylists = if (sortType == PlaylistSortType.CUSTOM) mutablePlaylists else visiblePlaylists
                val showDragHandles = sortType == PlaylistSortType.CUSTOM && !locked
                LazyColumn(
                    state = lazyListState,
                    contentPadding = LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom).asPaddingValues(),
                    verticalArrangement = Arrangement.spacedBy(SettingsDimensions.LibraryItemGap),
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = SettingsDimensions.ScreenHorizontalPadding),
                ) {
                    if (showSpotifyLikedSongs) {
                        item(
                            key = "spotify_liked_songs",
                            contentType = "spotify_liked_songs",
                        ) {
                            SpotifyLikedSongsListCard(
                                likedSongsTotal = likedSongsTotal,
                                position = YuPipeSegmentPosition.Single,
                                onClick = { navController.navigate("spotify_liked_songs") },
                                onPlay = playSpotifyLikedSongs,
                            )
                        }
                    }

                    if (listPlaylists.isEmpty() && displayedSpotifyPlaylists.isEmpty()) {
                        if (selectedTagIds.isEmpty() || filteredPlaylistIds != null) {
                            item(key = KEY_EMPTY_PLAYLISTS) {
                                LibraryEmptyState(
                                    iconRes = R.drawable.queue_music,
                                    titleRes = R.string.no_playlists_yet,
                                    subtitleRes = R.string.library_playlists_subtitle,
                                    modifier = Modifier.padding(vertical = 24.dp),
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = listPlaylists,
                            key = { _, playlist -> playlist.id },
                            contentType = { _, _ -> CONTENT_TYPE_PLAYLIST_LIST },
                        ) { index, playlist ->
                            ReorderableItem(
                                state = reorderableState,
                                key = playlist.id,
                                modifier =
                                    Modifier.graphicsLayer {
                                        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                                    },
                            ) {
                                PlaylistListCard(
                                    playlist = playlist,
                                    position = YuPipeSegmentPosition.Single,
                                    onClick = {
                                        openPlaylist(navController, playlist)
                                    },
                                    onPlay = {
                                        playerConnection?.let { conn ->
                                            coroutineScope.launch {
                                                database.playlistSongs(playlist.id).firstOrNull()?.let { songs ->
                                                    if (songs.isNotEmpty()) {
                                                        conn.playQueue(ListQueue(items = songs.map { it.song.toMediaItem() }))
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onMenuClick = {
                                        menuState.show {
                                            triggerPlaylistMenu(playlist, coroutineScope, menuState)
                                        }
                                    },
                                    showDragHandle = showDragHandles,
                                    dragHandleModifier =
                                        Modifier
                                            .draggableHandle()
                                            .graphicsLayer { alpha = 0.99f },
                                )
                            }
                        }
                        itemsIndexed(
                            items = displayedSpotifyPlaylists,
                            key = { _, playlist -> "spotify_${playlist.id}" },
                            contentType = { _, _ -> "spotify_playlist" },
                        ) { _, playlist ->
                            SpotifyLibraryPlaylistListItem(
                                playlist = playlist,
                                position = YuPipeSegmentPosition.Single,
                                navController = navController,
                                onPlay = { playSpotifyPlaylist(playlist) },
                                onLongClick = {
                                    haptics.longPress()
                                    showSpotifyPlaylistMenu(playlist)
                                },
                                onMoreClick = { showSpotifyPlaylistMenu(playlist) },
                            )
                        }
                    }
                }
            }
        }
    }
}
