package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class ArtistDetail(
    val _id: String,
    val name: String,
    val avatar: String,
    val bio: String?,
    val songs: List<Song>
)
