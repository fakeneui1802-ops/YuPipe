/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.main

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.download.DownloadUtil
import com.neui.yupipe.playback.PlayerConnection
import com.neui.yupipe.utils.SyncUtils

const val ACTION_SEARCH = "com.neui.yupipe.action.SEARCH"
const val ACTION_LIBRARY = "com.neui.yupipe.action.LIBRARY"

val LocalDatabase = staticCompositionLocalOf<MusicDatabase> { error("No database provided") }
val LocalPlayerConnection =
    staticCompositionLocalOf<PlayerConnection?> { error("No PlayerConnection provided") }
val LocalDownloadUtil = staticCompositionLocalOf<DownloadUtil> { error("No DownloadUtil provided") }
val LocalSyncUtils = staticCompositionLocalOf<SyncUtils> { error("No SyncUtils provided") }
val LocalSnackbarHostState = staticCompositionLocalOf<SnackbarHostState?> { null }
val LocalPureBlack = compositionLocalOf { false }
val LocalSwipeToSong = compositionLocalOf { false }
val LocalCropThumbnailToSquare = compositionLocalOf { false }
