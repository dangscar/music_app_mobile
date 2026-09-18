package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class UpdateProfileRequest(
    val username: String? = null,
    val avatar: String? = null
)
