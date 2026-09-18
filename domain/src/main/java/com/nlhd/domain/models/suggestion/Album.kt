package com.nlhd.domain.models.suggestion

import kotlinx.serialization.Serializable

@Serializable
data class Album(
    val __v: Int,
    val _id: String,
    val artistId: ArtistId,
    val coverImage: String,
    val createdAt: String,
    val releaseDate: String,
    val title: String,
    val updatedAt: String
)