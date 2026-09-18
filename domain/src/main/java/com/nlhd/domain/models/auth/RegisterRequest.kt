package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val avatar: String,
    val email: String,
    val password: String,
    val username: String
)
