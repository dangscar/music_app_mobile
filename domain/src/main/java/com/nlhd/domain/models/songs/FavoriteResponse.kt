package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteResponse(
    val success: Boolean,
    val favorites: List<FavoriteItem>,
    val pagination: Pagination
)

@Serializable
data class FavoriteItem(
    val _id: String,
    val userId: FavoriteUser,
    val songId: Song,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class FavoriteUser(
    val _id: String,
    val username: String,
    val email: String,
    val avatar: String
)
