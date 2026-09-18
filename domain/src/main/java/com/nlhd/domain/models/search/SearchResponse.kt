package com.nlhd.domain.models.search

import kotlinx.serialization.Serializable

@Serializable
data class SearchResponse(
    val success: Boolean,
    val message: String,
    val data: List<SearchItem>,
    val total: Int
)