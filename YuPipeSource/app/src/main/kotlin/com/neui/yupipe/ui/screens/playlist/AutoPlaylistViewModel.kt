/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.playlist

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.offline.Download
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.neui.yupipe.db.entities.Song
import com.neui.yupipe.constants.AutoPlaylistSongSortDescendingKey
import com.neui.yupipe.constants.AutoPlaylistSongSortType
import com.neui.yupipe.constants.AutoPlaylistSongSortTypeKey
import com.neui.yupipe.constants.HideExplicitKey
import com.neui.yupipe.constants.HideVideoKey
import com.neui.yupipe.constants.HideYtmLikedSongsKey
import com.neui.yupipe.constants.LikeSource
import com.neui.yupipe.constants.SongSortType
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.extensions.filterExplicit
import com.neui.yupipe.extensions.reversed
import com.neui.yupipe.extensions.toEnum
import com.neui.yupipe.download.DownloadUtil
import com.neui.yupipe.utils.LikeSourceResolver
import com.neui.yupipe.utils.SyncUtils
import com.neui.yupipe.utils.dataStore
import com.neui.yupipe.utils.get
import com.neui.yupipe.utils.reportException
import java.text.Collator
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AutoPlaylistViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val database: MusicDatabase,
        downloadUtil: DownloadUtil,
        savedStateHandle: SavedStateHandle,
        private val syncUtils: SyncUtils,
    ) : ViewModel() {
        val playlist = savedStateHandle.get<String>("playlist")!!

        private val _isRefreshing = MutableStateFlow(false)
        val isRefreshing = _isRefreshing.asStateFlow()

        private fun AutoPlaylistSongSortType.toSongSortType(): SongSortType =
            when (this) {
                AutoPlaylistSongSortType.CREATE_DATE -> SongSortType.CREATE_DATE
                AutoPlaylistSongSortType.NAME -> SongSortType.NAME
                AutoPlaylistSongSortType.ARTIST -> SongSortType.ARTIST
                AutoPlaylistSongSortType.PLAY_TIME -> SongSortType.PLAY_TIME
            }

        @OptIn(ExperimentalCoroutinesApi::class)
        val likedSongs: StateFlow<List<Song>?> =
            context.dataStore.data
                .map {
                    Pair(
                        listOf(
                            it[AutoPlaylistSongSortTypeKey].toEnum(AutoPlaylistSongSortType.CREATE_DATE),
                            it[AutoPlaylistSongSortDescendingKey] ?: true,
                            it[HideYtmLikedSongsKey] ?: false,
                        ),
                        Pair(
                            it[HideExplicitKey] ?: false,
                            it[HideVideoKey] ?: false,
                        ),
                    )
                }.distinctUntilChanged()
                .flatMapLatest { (configs, hideFlags) ->
                    val sortType = configs[0] as AutoPlaylistSongSortType
                    val descending = configs[1] as Boolean
                    val hideYtmLikedSongs = configs[2] as Boolean
                    val (hideExplicit, hideVideo) = hideFlags
                    val songSortType = sortType.toSongSortType()
                    when (playlist) {
                        "liked" -> {
                            val source = if (hideYtmLikedSongs) LikeSource.SPOTIFY else LikeSource.YTM
                            database
                                .likedSongs(songSortType, descending, hideVideo, source)
                                .map { it.filterExplicit(hideExplicit) }
                                .flowOn(Dispatchers.Default)
                        }

                        "downloaded" -> {
                            downloadUtil.completedDownloadIds.flatMapLatest { completedIds ->
                                database
                                    .allSongs()
                                    .flowOn(Dispatchers.IO)
                                    .map { songs ->
                                        songs.filter { completedIds.contains(it.id) }
                                    }.map { songs ->
                                        when (songSortType) {
                                            SongSortType.CREATE_DATE -> {
                                                songs.sortedBy {
                                                    downloadUtil.downloads.value[it.id]?.updateTimeMs ?: 0L
                                                }
                                            }

                                            SongSortType.NAME -> {
                                                val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }
                                                songs.sortedWith(compareBy(collator) { it.song.title })
                                            }

                                            SongSortType.ARTIST -> {
                                                val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }
                                                songs.sortedWith(compareBy(collator) { song ->
                                                    song.artists.joinToString(", ") { artist -> artist.name }
                                                })
                                            }

                                            SongSortType.PLAY_TIME -> {
                                                songs.sortedBy { it.song.totalPlayTime }
                                            }
                                        }.reversed(descending).filterExplicit(hideExplicit)
                                    }
                            }
                        }

                        else -> {
                            MutableStateFlow(emptyList())
                        }
                    }
                }.onEach { lastShown = playlist to it }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5_000),
                    lastShown?.takeIf { it.first == playlist }?.second,
                )

        fun refresh() {
            if (_isRefreshing.value) return
            viewModelScope.launch(Dispatchers.IO) {
                _isRefreshing.value = true
                try {
                    when (playlist) {
                        "liked" -> {
                            syncUtils.syncLikedSongs(
                                onFirstPageCommitted = { _isRefreshing.value = false },
                            )
                        }
                        else -> Unit
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    reportException(e)
                } finally {
                    _isRefreshing.value = false
                }
            }
        }

        fun syncLikedSongs() {
            refresh()
        }

        fun toggleLike(song: Song) {
            val source =
                LikeSourceResolver.resolve(
                    mediaId = song.song.id,
                    isLocal = song.song.isLocal,
                )
            val updated = song.song.localToggleLike(source)
            database.query { update(updated) }
            val spotifyId = if (LikeSourceResolver.isSpotifyId(updated.id, updated.isLocal)) updated.id else null
            syncUtils.likeSong(updated, source, spotifyId)
        }

        private companion object {
            @Volatile
            var lastShown: Pair<String, List<Song>>? = null
        }
    }
