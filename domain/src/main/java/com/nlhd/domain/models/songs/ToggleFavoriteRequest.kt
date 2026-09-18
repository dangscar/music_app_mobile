package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class ToggleFavoriteRequest(
    val songId: String
)
