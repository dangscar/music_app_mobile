package com.nlhd.domain.models.suggestion

import kotlinx.serialization.Serializable

@Serializable
data class AlbumId(
    val _id: String,
    val coverImage: String,
    val releaseDate: String,
    val title: String
)