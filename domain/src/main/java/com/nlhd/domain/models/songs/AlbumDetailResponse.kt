package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class AlbumDetailResponse(
    val success: Boolean,
    val data: AlbumDetail
)
