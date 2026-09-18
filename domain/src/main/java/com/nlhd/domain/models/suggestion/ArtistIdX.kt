package com.nlhd.domain.models.suggestion

import kotlinx.serialization.Serializable

@Serializable
data class ArtistIdX(
    val _id: String,
    val avatar: String,
    val bio: String,
    val name: String
)