package com.nlhd.domain.repository

import androidx.paging.PagingData
import com.nlhd.domain.models.playlists.CreatePlaylistRequest
import com.nlhd.domain.models.playlists.CreatePlaylistResponse
import com.nlhd.domain.models.playlists.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getPlaylists(): Flow<PagingData<Playlist>>
    suspend fun createPlaylist(request: CreatePlaylistRequest): Result<CreatePlaylistResponse>
}
