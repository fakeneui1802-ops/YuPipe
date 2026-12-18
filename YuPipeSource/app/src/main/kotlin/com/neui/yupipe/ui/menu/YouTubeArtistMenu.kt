/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.menu

import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.neui.yupipe.ui.main.LocalDatabase
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.constants.SpeedDialSongIdsKey
import com.neui.yupipe.innertube.models.ArtistItem
import com.neui.yupipe.ui.component.YouTubeListItem
import com.neui.yupipe.ui.menu.youtube.artist.YouTubeArtistMenuActionGrid
import com.neui.yupipe.ui.menu.youtube.artist.YouTubeArtistMenuOptions
import com.neui.yupipe.utils.SpeedDialPin
import com.neui.yupipe.utils.SpeedDialPinType
import com.neui.yupipe.utils.parseSpeedDialPins
import com.neui.yupipe.utils.rememberPreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeArtistMenu(
    artist: ArtistItem,
    onDismiss: () -> Unit,
) {
    LocalPlayerConnection.current ?: return
    val database = LocalDatabase.current
    val libraryArtist by database.artist(artist.id).collectAsState(initial = null)
    val (speedDialSongIds, onSpeedDialSongIdsChange) = rememberPreference(SpeedDialSongIdsKey, "")
    val speedDialPins = remember(speedDialSongIds) { parseSpeedDialPins(speedDialSongIds) }
    val artistPin = remember(artist.id) { SpeedDialPin(type = SpeedDialPinType.ARTIST, id = artist.id) }
    val isInSpeedDial =
        remember(speedDialPins, artistPin) {
            speedDialPins.any { it.type == artistPin.type && it.id == artistPin.id }
        }

    YouTubeListItem(
        item = artist,
        trailingContent = {},
    )

    Spacer(modifier = Modifier.height(16.dp))

    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    LazyColumn(
        userScrollEnabled = true,
        contentPadding =
            PaddingValues(
                start = 0.dp,
                top = 0.dp,
                end = 0.dp,
                bottom = 8.dp + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding(),
            ),
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            YouTubeArtistMenuActionGrid(
                artist = artist,
                onDismiss = onDismiss,
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            YouTubeArtistMenuOptions(
                artist = artist,
                libraryArtist = libraryArtist,
                isInSpeedDial = isInSpeedDial,
                speedDialPins = speedDialPins,
                artistPin = artistPin,
                onSpeedDialSongIdsChange = onSpeedDialSongIdsChange,
                onDismiss = onDismiss,
            )
        }
    }
}
