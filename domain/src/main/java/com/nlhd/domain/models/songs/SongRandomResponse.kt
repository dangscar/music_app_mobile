package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class SongRandomResponse(
    val `data`: List<Song>,
    val success: Boolean
)