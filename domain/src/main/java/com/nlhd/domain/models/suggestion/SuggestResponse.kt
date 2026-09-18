package com.nlhd.domain.models.suggestion

import kotlinx.serialization.Serializable

@Serializable
data class SuggestResponse(
    val `data`: Data,
    val message: String,
    val success: Boolean
)