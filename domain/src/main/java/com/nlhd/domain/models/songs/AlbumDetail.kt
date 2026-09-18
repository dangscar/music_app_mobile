package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class AlbumDetail(
    val _id: String,
    val title: String,
    val artistId: ArtistId,
    val coverImage: String,
    val releaseDate: String,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int,
    val songs: List<Song>
)
