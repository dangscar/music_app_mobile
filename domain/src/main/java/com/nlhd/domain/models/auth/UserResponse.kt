package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
    val `data`: DataX,
    val success: Boolean
)