package com.nlhd.domain.models

data class Playlist(
    val id: String = "",
    val title: String,
    val description: String,
    val coverRes: Int? = null,
    val imageUrl: String? = null
)
