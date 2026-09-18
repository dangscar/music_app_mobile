package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class RegisterResponse(
    val message: String,
    val success: Boolean,
    val user: User? = null
)
