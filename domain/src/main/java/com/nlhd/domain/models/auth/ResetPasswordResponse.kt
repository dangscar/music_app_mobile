package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class ResetPasswordData(
    val email: String
)

@Serializable
data class ResetPasswordResponse(
    val success: Boolean,
    val message: String,
    val data: ResetPasswordData? = null
)
