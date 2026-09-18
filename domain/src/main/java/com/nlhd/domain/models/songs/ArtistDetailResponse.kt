package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class ArtistDetailResponse(
    val success: Boolean,
    val data: ArtistDetail
)
