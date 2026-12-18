/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.spotify

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import com.neui.yupipe.spotify.parser.SpotifyHomeParser
import com.neui.yupipe.spotify.parser.SpotifyPlaylistParser
import com.neui.yupipe.spotify.parser.SpotifyTrackParser
import com.neui.yupipe.spotify.models.SpotifyAlbum
import com.neui.yupipe.spotify.models.SpotifyArtist
import com.neui.yupipe.spotify.models.SpotifyHomeFeedItem
import com.neui.yupipe.spotify.models.SpotifyHomeFeedSection
import com.neui.yupipe.spotify.models.SpotifyImage
import com.neui.yupipe.spotify.models.SpotifyLibraryFolder
import com.neui.yupipe.spotify.models.SpotifyPlaylist
import com.neui.yupipe.spotify.models.SpotifySimpleAlbum
import com.neui.yupipe.spotify.models.SpotifySimpleArtist
import com.neui.yupipe.spotify.models.SpotifyTrack

internal object SpotifyParsers {
    fun parseGqlImage(source: JsonObject): SpotifyImage? = SpotifyTrackParser.parseGqlImage(source)

    fun parseGqlImages(sources: JsonArray?): List<SpotifyImage> = SpotifyTrackParser.parseGqlImages(sources)

    fun parseGqlSimpleArtist(artistObj: JsonObject): SpotifySimpleArtist? =
        SpotifyTrackParser.parseGqlSimpleArtist(artistObj)

    fun parseGqlTrack(
        trackData: JsonObject,
        albumOverride: SpotifySimpleAlbum? = null,
        uriOverride: String? = null,
    ): SpotifyTrack = SpotifyTrackParser.parseGqlTrack(trackData, albumOverride, uriOverride)

    fun parseGqlTrackDurationMs(trackData: JsonObject): Int =
        SpotifyTrackParser.parseGqlTrackDurationMs(trackData)

    fun parseGqlPlaylistImages(imagesObj: JsonObject?): List<SpotifyImage> =
        SpotifyPlaylistParser.parseGqlPlaylistImages(imagesObj)

    fun parsePlaylistWrapper(wrapper: JsonObject): SpotifyPlaylist? =
        SpotifyPlaylistParser.parsePlaylistWrapper(wrapper)

    fun parsePlaylistTrackCount(data: JsonObject): Int? =
        SpotifyPlaylistParser.parsePlaylistTrackCount(data)

    fun parseFolderWrapper(wrapper: JsonObject): SpotifyLibraryFolder? =
        SpotifyPlaylistParser.parseFolderWrapper(wrapper)

    fun parseGqlSearchAlbum(data: JsonObject): SpotifyAlbum =
        SpotifyHomeParser.parseGqlSearchAlbum(data)

    fun parseGqlSearchArtist(data: JsonObject): SpotifyArtist =
        SpotifyHomeParser.parseGqlSearchArtist(data)

    fun parseGqlSearchPlaylist(data: JsonObject): SpotifyPlaylist =
        SpotifyPlaylistParser.parseGqlSearchPlaylist(data)

    fun parseHomeSection(sectionObj: JsonObject): SpotifyHomeFeedSection? =
        SpotifyHomeParser.parseHomeSection(sectionObj)

    fun parseHomeItem(itemObj: JsonObject): SpotifyHomeFeedItem? =
        SpotifyHomeParser.parseHomeItem(itemObj)

    fun parseHomePlaylist(data: JsonObject): SpotifyHomeFeedItem.Playlist? =
        SpotifyHomeParser.parseHomePlaylist(data)

    fun parseHomeAlbum(data: JsonObject): SpotifyHomeFeedItem.Album? =
        SpotifyHomeParser.parseHomeAlbum(data)

    fun parseHomeArtist(data: JsonObject): SpotifyHomeFeedItem.Artist? =
        SpotifyHomeParser.parseHomeArtist(data)
}
