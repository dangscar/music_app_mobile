package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class Song(
    val __v: Int,
    val _id: String,
    val albumId: AlbumId,
    val artistIds: List<ArtistId>,
    val audioUrl: String,
    val coverImage: String,
    val createdAt: String,
    val duration: Int,
    val genre: String,
    val lyrics: String,
    val plays: Int,
    val title: String,
    val updatedAt: String,
    val videoUrl: String? = null,
    val isFavorite: Boolean = false,
    val backgroundColor: String? = "#121212",
    val subtitleUrl: String? = null
)
