package com.nlhd.domain.models.discover

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class DiscoverResponse(
    val success: Boolean,
    val message: String,
    val data: DiscoverData
)

@Serializable
data class DiscoverData(
    val seed: String? = null,
    val sections: List<DiscoverSection> = emptyList(),
    val pagination: DiscoverPagination? = null
)

@Serializable
data class DiscoverSection(
    val type: String,
    val title: String,
    val items: List<JsonElement> = emptyList()
)

@Serializable
data class DiscoverPagination(
    val page: Int = 1,
    val limit: Int = 5,
    val totalSections: Int = 0,
    val totalPages: Int = 1,
    val hasNextPage: Boolean = false,
    val hasPrevPage: Boolean = false
)
