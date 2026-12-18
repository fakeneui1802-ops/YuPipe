/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.neui.yupipe.constants.LibraryFilter

@Immutable
data class LibraryFilterChip(
    val id: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int? = null,
)

@Composable
fun LibraryFilterChipBar(
    selectedId: String?,
    onSelected: (String) -> Unit,
    chips: List<LibraryFilterChip>,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedId, chips) {
        val index = chips.indexOfFirst { it.id == selectedId }
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(
            items = chips,
            key = { it.id },
            contentType = { "library_filter_chip" },
        ) { chip ->
            YuPipeChip(
                label = stringResource(chip.labelRes),
                selected = chip.id == selectedId,
                onClick = { onSelected(chip.id) },
                leadingIcon = chip.iconRes?.let { iconRes ->
                    {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                },
            )
        }
    }
}

@Composable
fun LibraryFilterChipBar(
    selected: LibraryFilter?,
    onSelected: (LibraryFilter) -> Unit,
    modifier: Modifier = Modifier,
    chips: List<LibraryFilter> = listOf(
        LibraryFilter.SONGS,
        LibraryFilter.ARTISTS,
        LibraryFilter.ALBUMS,
        LibraryFilter.PLAYLISTS,
    ),
) {
    val chipItems = remember(chips) {
        chips.map { filter ->
            LibraryFilterChip(
                id = filter.name,
                labelRes = filter.toLabelRes(),
                iconRes = filter.toIconRes(),
            )
        }
    }
    LibraryFilterChipBar(
        selectedId = selected?.name,
        onSelected = { id -> onSelected(LibraryFilter.valueOf(id)) },
        chips = chipItems,
        modifier = modifier,
    )
}

private fun LibraryFilter.toLabelRes(): Int = when (this) {
    LibraryFilter.SONGS -> com.neui.yupipe.designsystem.R.string.songs
    LibraryFilter.ARTISTS -> com.neui.yupipe.designsystem.R.string.artists
    LibraryFilter.ALBUMS -> com.neui.yupipe.designsystem.R.string.albums
    LibraryFilter.PLAYLISTS -> com.neui.yupipe.designsystem.R.string.playlists
    LibraryFilter.SPOTIFY -> com.neui.yupipe.designsystem.R.string.spotify_playlists
    LibraryFilter.LIBRARY -> com.neui.yupipe.designsystem.R.string.filter_library
}

private fun LibraryFilter.toIconRes(): Int? = when (this) {
    LibraryFilter.SONGS -> com.neui.yupipe.designsystem.R.drawable.music_note
    LibraryFilter.ARTISTS -> com.neui.yupipe.designsystem.R.drawable.person
    LibraryFilter.ALBUMS -> com.neui.yupipe.designsystem.R.drawable.album
    LibraryFilter.PLAYLISTS -> com.neui.yupipe.designsystem.R.drawable.queue_music
    LibraryFilter.SPOTIFY -> com.neui.yupipe.designsystem.R.drawable.spotify_icon
    LibraryFilter.LIBRARY -> com.neui.yupipe.designsystem.R.drawable.graphic_eq
}
