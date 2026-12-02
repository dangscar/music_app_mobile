package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class VerifyOtpData(
    val email: String,
    val verified: Boolean? = null
)

@Serializable
data class VerifyOtpResponse(
    val success: Boolean,
    val message: String,
    val data: VerifyOtpData? = null
)
