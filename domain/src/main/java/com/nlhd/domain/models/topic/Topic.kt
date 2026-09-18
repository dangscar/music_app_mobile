package com.nlhd.domain.models.topic

import kotlinx.serialization.Serializable

@Serializable
data class Topic(
    val _id: String,
    val name: String,
    val slug: String,
//    val description: String,
    val coverImage: String,
    val type: String,
//    val isActive: Boolean,
//    val createdAt: String,
//    val updatedAt: String,
    val color: String
)

@Serializable
data class TopicResponse(
    val success: Boolean,
    val topics: List<Topic>,
    val pagination: Pagination
)

@Serializable
data class Pagination(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int
)
