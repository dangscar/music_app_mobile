package com.nlhd.feature_library.adapter

sealed class LibraryItem {
    data class Playlist(
        val id: String,
        val title: String,
        val owner: String,
        val cover: String?,
        val isLikedSongs: Boolean = false
    ) : LibraryItem()

    data class Action(
        val label: String,
        val iconRes: Int,
        val isCircle: Boolean = true
    ) : LibraryItem()
}
