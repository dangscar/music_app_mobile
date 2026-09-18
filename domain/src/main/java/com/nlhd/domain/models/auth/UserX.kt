package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class UserX(
    val _id: String,
    val avatar: String,
    val createdAt: String,
    val email: String,
    val role: String,
    val updatedAt: String,
    val username: String
)
