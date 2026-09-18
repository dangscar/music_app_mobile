package com.nlhd.domain.models.auth

data class RegisterReponse(
    val message: String,
    val success: Boolean,
    val user: User
)