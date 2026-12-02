package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class DataX(
    val _id: String? = null,
    val avatar: String? = null,
    val createdAt: String? = null,
    val email: String,
    val role: String? = null,
    val updatedAt: String? = null,
    val username: String
)
