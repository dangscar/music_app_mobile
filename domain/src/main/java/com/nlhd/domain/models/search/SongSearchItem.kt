package com.nlhd.domain.models.search

import com.nlhd.domain.models.songs.AlbumId
import com.nlhd.domain.models.songs.ArtistId
import com.nlhd.domain.models.topic.Topic
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("song")
data class SongSearchItem(
    override val _id: String,
    override val type: String,
    override val name: String,
    val title: String,
    val artistIds: List<ArtistId>,
    val albumId: AlbumId? = null,
    val topicIds: List<Topic> = emptyList(),
    val genre: String? = null,
    val duration: Int,
    val audioUrl: String,
    val videoUrl: String? = null,
    val coverImage: String,
    val lyrics: String? = null,
    val plays: Long? = null,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int? = null,
    val isFavorite: Boolean = false,
    override val image: String,
    override val subtitle: String,
    val backgroundColor: String? = "#121212",
    val subtitleUrl: String? = null
) : SearchItem()