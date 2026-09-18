package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class MessageResponse(
    val message: String,
    val success: Boolean
)
