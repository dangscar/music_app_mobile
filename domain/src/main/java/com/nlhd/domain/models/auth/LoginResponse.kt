package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val `data`: Data,
    val message: String,
    val success: Boolean,
    val token: String
)