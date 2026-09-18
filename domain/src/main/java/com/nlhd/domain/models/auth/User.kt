package com.nlhd.domain.models.auth

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val token: String,
    val user: UserX
)
