/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.neui.yupipe.ui.main.LocalDatabase
import com.neui.yupipe.LocalPlayerAwareWindowInsets
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.R
import com.neui.yupipe.constants.EnableSpotifyKey
import com.neui.yupipe.constants.LibraryFilter
import com.neui.yupipe.constants.SpotifyConnectedKey
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.playback.queues.ListQueue
import com.neui.yupipe.spotify.Spotify
import com.neui.yupipe.spotify.SpotifyAccountViewModel
import com.neui.yupipe.spotify.SpotifyLikedSongsQueue
import com.neui.yupipe.spotify.SpotifyLibraryViewModel
import com.neui.yupipe.spotify.SpotifyPlaybackResolver
import com.neui.yupipe.ui.component.ExpressivePullToRefreshBox
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.utils.rememberPreference

@Composable
fun LibraryMixScreen(
    navController: NavController,
    filterContent: (@Composable () -> Unit)?,
    selectedTagIds: Set<String>,
    onTabSelected: (LibraryFilter) -> Unit,
    viewModel: LibraryMixViewModel = hiltViewModel(),
    spotifyLibraryViewModel: SpotifyLibraryViewModel = hiltViewModel(),
    spotifyAccountViewModel: SpotifyAccountViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val coroutineScope = rememberCoroutineScope()
    val database = LocalDatabase.current

    val likedSongsCount by viewModel.likedSongsCount.collectAsStateWithLifecycle()
    val downloadedSongsCount by viewModel.downloadedSongsCount.collectAsStateWithLifecycle()
    val cachedSongsCount by viewModel.cachedSongsCount.collectAsStateWithLifecycle()
    val localSongsCount by viewModel.localSongsCount.collectAsStateWithLifecycle()

    val artists by viewModel.artists.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val spotifyPlaylists by spotifyLibraryViewModel.playlists.collectAsStateWithLifecycle()
    val spotifyAccountState by spotifyAccountViewModel.uiState.collectAsStateWithLifecycle()
    val likedSongsTotal by spotifyLibraryViewModel.likedSongsTotal.collectAsStateWithLifecycle()
    val (enableSpotify) = rememberPreference(EnableSpotifyKey, true)
    val spotifyConnected by rememberPreference(SpotifyConnectedKey, defaultValue = false)
    val isSpotifyActive = enableSpotify && (spotifyAccountState.isAuthenticated || spotifyConnected)

    val filteredPlaylistIds by database
        .playlistIdsByTags(
            if (selectedTagIds.isEmpty()) emptyList() else selectedTagIds.toList(),
        ).collectAsState(initial = emptyList())

    val visiblePlaylists =
        remember(playlists, selectedTagIds, filteredPlaylistIds) {
            playlists.filter { playlist ->
                val name = playlist.playlist.name
                val matchesName = !name.contains("episode", ignoreCase = true)
                val matchesTags = selectedTagIds.isEmpty() || playlist.id in filteredPlaylistIds
                matchesName && matchesTags
            }
        }
    val visibleSpotifyPlaylists =
        remember(isSpotifyActive, spotifyPlaylists) {
            if (isSpotifyActive) {
                spotifyPlaylists
            } else {
                emptyList()
            }
        }

    ExpressivePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.syncAllLibrary() },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = rememberLazyListState(),
            verticalArrangement = Arrangement.spacedBy(SettingsDimensions.SectionSpacing),
            contentPadding = LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom).asPaddingValues(),
            modifier = Modifier.fillMaxSize(),
        ) {
            shortcutsSection(
                likedSongsCount = likedSongsCount,
                downloadedSongsCount = downloadedSongsCount,
                cachedSongsCount = cachedSongsCount,
                localSongsCount = localSongsCount,
                onOpenLiked = { navController.navigate("auto_playlist/liked") },
                onOpenDownloads = { navController.navigate("auto_playlist/downloaded") },
                onOpenCache = { navController.navigate("cache_playlist/cached") },
                onOpenLocal = { navController.navigate("local_songs") },
            )

            // Playlists Row
            playlistsRowSection(
                visiblePlaylists = visiblePlaylists,
                visibleSpotifyPlaylists = visibleSpotifyPlaylists,
                isSpotifyActive = isSpotifyActive,
                likedSongsTotal = likedSongsTotal,
                onOpenPlaylist = { playlist ->
                    if (!playlist.playlist.isEditable && playlist.playlist.browseId?.startsWith("VL") == true &&
                        (playlist.songCount == 0 || playlist.playlist.remoteSongCount == 0)
                    ) {
                        navController.navigate("online_playlist/${playlist.playlist.browseId}")
                    } else {
                        navController.navigate("local_playlist/${playlist.id}")
                    }
                },
                onPlayPlaylist = { playlist ->
                    playerConnection.let { conn ->
                        coroutineScope.launch {
                            database.playlistSongs(playlist.id).firstOrNull()?.let { songs ->
                                if (songs.isNotEmpty()) {
                                    conn.playQueue(
                                        ListQueue(items = songs.map { it.song.toMediaItem() }),
                                    )
                                }
                            }
                        }
                    }
                },
                onPlaySpotifyLiked = {
                    playerConnection.let { conn ->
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
                },
                onOpenSpotifyPlaylist = { playlist ->
                    navController.navigate("spotify_playlist/${playlist.id}")
                },
                onSeeAll = { onTabSelected(LibraryFilter.PLAYLISTS) },
                onOpenSpotifyLiked = { navController.navigate("spotify_liked_songs") },
            )

            artistsRowSection(
                artists = artists,
                onOpenArtist = { artist ->
                    navController.navigate("artist/${artist.id}")
                },
                onSeeAllArtists = {
                    onTabSelected(LibraryFilter.ARTISTS)
                },
            )
        }
    }
}
