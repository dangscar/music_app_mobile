package com.nlhd.domain.models.search

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("artist")
data class ArtistSearchItem(
    override val _id: String,
    override val type: String,
    override val name: String,
    val avatar: String,
    val bio: String? = null,
    val createdAt: String,
    val updatedAt: String,
    override val image: String,
    override val subtitle: String
) : SearchItem()