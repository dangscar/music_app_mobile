package com.nlhd.domain.models.suggestion

import kotlinx.serialization.Serializable

@Serializable
data class Artist(
    val _id: String,
    val avatar: String,
    val bio: String,
    val createdAt: String,
    val name: String,
    val updatedAt: String
)