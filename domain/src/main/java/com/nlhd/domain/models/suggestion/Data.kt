package com.nlhd.domain.models.suggestion

import com.nlhd.domain.models.songs.Song
import kotlinx.serialization.Serializable

@Serializable
data class Data(
    val albums: List<Album>,
    val artists: List<Artist>,
    val songs: List<Song>
)