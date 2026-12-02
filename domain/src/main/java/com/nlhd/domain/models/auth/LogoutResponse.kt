package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class LogoutResponse(
    val success: Boolean,
    val message: String
)
