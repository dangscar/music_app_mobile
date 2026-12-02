package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class SendOtpData(
    val email: String,
    val expiresInMinutes: Int? = null
)

@Serializable
data class SendOtpResponse(
    val success: Boolean,
    val message: String,
    val data: SendOtpData? = null
)
