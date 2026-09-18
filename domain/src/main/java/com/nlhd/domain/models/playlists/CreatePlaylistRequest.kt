package com.nlhd.domain.models.playlists

import kotlinx.serialization.Serializable

@Serializable
data class CreatePlaylistRequest(
    val name: String,
    val description: String,
    val coverImage: String,
    val isPublic: Boolean
)
