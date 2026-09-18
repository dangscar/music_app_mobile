package com.nlhd.domain.models.search

import com.nlhd.domain.models.songs.ArtistId
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("album")
data class AlbumSearchItem(
    override val _id: String,
    override val type: String,
    override val name: String,
    val title: String,
    val artistId: ArtistId,
    val coverImage: String,
    val releaseDate: String,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int? = null,
    override val image: String,
    override val subtitle: String
) : SearchItem()