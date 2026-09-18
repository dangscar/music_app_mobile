package com.nlhd.domain.models.playlists

import kotlinx.serialization.Serializable

@Serializable
data class CreatePlaylistResponse(
    val success: Boolean,
    val data: Playlist
)
