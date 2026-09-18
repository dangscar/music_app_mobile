package com.nlhd.domain.models

import com.nlhd.domain.models.songs.Song as RemoteSong

sealed class HomeItem {
    enum class ListType {
        PLAYLIST, ARTIST
    }

    data class Header(val title: String, val subtitle: String? = null) : HomeItem()
    data class HorizontalList(
        val items: List<Playlist>,
        val type: ListType = ListType.PLAYLIST
    ) : HomeItem()
    data class SongRow(val song: RemoteSong) : HomeItem()
}
