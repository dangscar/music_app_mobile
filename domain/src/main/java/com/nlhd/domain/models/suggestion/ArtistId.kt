package com.nlhd.domain.models.suggestion

import kotlinx.serialization.Serializable

@Serializable
data class ArtistId(
    val _id: String,
    val avatar: String,
    val name: String
)