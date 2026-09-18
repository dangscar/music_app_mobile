package com.nlhd.domain.repository

import androidx.paging.PagingData
import com.nlhd.domain.models.songs.AlbumDetailResponse
import com.nlhd.domain.models.songs.ArtistDetail
import com.nlhd.domain.models.songs.ArtistDetailResponse
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.models.songs.SongRandomResponse
import com.nlhd.domain.models.songs.ToggleFavoriteResponse
import kotlinx.coroutines.flow.Flow

interface SongRepository {
    fun getSongs(): Flow<PagingData<Song>>
    suspend fun getRandomSong(): Result<SongRandomResponse>
    suspend fun getRandomSong(limit: Int): Result<SongRandomResponse>
    fun getLikedSongs(): Flow<PagingData<Song>>
    suspend fun toggleFavorite(songId: String): Result<ToggleFavoriteResponse>
    suspend fun getArtistDetail(artistId: String): Result<ArtistDetailResponse>
    suspend fun getAlbumDetail(albumId: String): Result<AlbumDetailResponse>
    fun getSongsByTopic(topicId: String): Flow<PagingData<Song>>
    fun getSongsByPlaylist(playlistId: String): Flow<PagingData<Song>>
}
