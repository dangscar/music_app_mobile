package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class ToggleFavoriteResponse(
    val success: Boolean,
    val isFavorite: Boolean,
    val message: String
)
