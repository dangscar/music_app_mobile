package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class SendOtpRequest(
    val email: String
)
