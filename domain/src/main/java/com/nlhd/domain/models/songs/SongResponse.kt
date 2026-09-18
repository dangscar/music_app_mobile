package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class SongResponse(
    val pagination: Pagination,
    val songs: List<Song>,
    val success: Boolean
)
