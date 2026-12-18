/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.innertube.pages

import com.neui.yupipe.innertube.models.MusicResponsiveListItemRenderer
import com.neui.yupipe.innertube.models.MusicShelfRenderer
import com.neui.yupipe.innertube.models.SectionListRenderer
import com.neui.yupipe.innertube.models.SongItem
import com.neui.yupipe.innertube.models.getItems

data class HistoryPage(
    val sections: List<HistorySection>?,
) {
    data class HistorySection(
        val title: String,
        val songs: List<SongItem>,
    )

    companion object {
        fun fromSectionListContent(content: SectionListRenderer.Content): List<HistorySection> {
            val directSongs = mutableListOf<SongItem>()
            val sections =
                buildList {
                    content.musicShelfRenderer?.toHistorySection()?.let(::add)
                    content.itemSectionRenderer?.contents.orEmpty().forEach { itemSectionContent ->
                        itemSectionContent.musicShelfRenderer?.toHistorySection()?.let(::add)
                        itemSectionContent.musicResponsiveListItemRenderer
                            ?.let { fromMusicResponsiveListItemRenderer(it) }
                            ?.let(directSongs::add)
                    }
                }

            return if (directSongs.isEmpty()) {
                sections
            } else {
                sections +
                    HistorySection(
                        title =
                            content.musicShelfRenderer
                                ?.title
                                ?.runs
                                ?.firstOrNull()
                                ?.text
                                .orEmpty(),
                        songs = directSongs,
                    )
            }
        }

        fun fromMusicShelfRenderer(renderer: MusicShelfRenderer): HistorySection =
            renderer.toHistorySection()
                ?: HistorySection(
                    title =
                        renderer.title
                            ?.runs
                            ?.firstOrNull()
                            ?.text
                            .orEmpty(),
                    songs = emptyList(),
                )

        private fun fromMusicResponsiveListItemRenderer(renderer: MusicResponsiveListItemRenderer): SongItem? =
            renderer.toSongItem(albumColumnIndex = 3)
    }
}

private fun MusicShelfRenderer.toHistorySection(): HistoryPage.HistorySection? {
    val songs =
        contents.orEmpty().getItems().mapNotNull {
            it.toSongItem(albumColumnIndex = 3)
        }
    if (songs.isEmpty()) return null
    return HistoryPage.HistorySection(
        title =
            title
                ?.runs
                ?.firstOrNull()
                ?.text
                .orEmpty(),
        songs = songs,
    )
}
