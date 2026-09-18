package com.nlhd.domain.models.songs

import kotlinx.serialization.Serializable

@Serializable
data class ListeningHistoryResponse(
    val success: Boolean,
    val history: List<ListeningHistoryItem>,
    val pagination: Pagination
)

@Serializable
data class ListeningHistoryItem(
    val _id: String,
    val userId: UserInfo,
    val songId: Song,
    val playedAt: String,
    val durationPlayed: Int,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class UserInfo(
    val _id: String,
    val username: String,
    val email: String,
    val avatar: String
)
