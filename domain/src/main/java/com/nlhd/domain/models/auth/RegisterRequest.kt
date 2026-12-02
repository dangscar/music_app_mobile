package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val otp: String,
    val avatar: String
)
