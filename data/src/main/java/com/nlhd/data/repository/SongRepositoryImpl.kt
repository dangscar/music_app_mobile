package com.nlhd.data.repository

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.nlhd.data.local.TokenManager
import com.nlhd.data.remote.FavoritePagingSource
import com.nlhd.data.remote.PlaylistSongsPagingSource
import com.nlhd.data.remote.SongApiService
import com.nlhd.data.remote.SongPagingSource
import com.nlhd.data.remote.TopicSongsPagingSource
import com.nlhd.domain.repository.SongRepository
import com.nlhd.domain.models.songs.AlbumDetailResponse
import com.nlhd.domain.models.songs.AlbumId
import com.nlhd.domain.models.songs.ArtistDetailResponse
import com.nlhd.domain.models.songs.ArtistId
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.models.songs.SongRandomResponse
import com.nlhd.domain.models.songs.ToggleFavoriteRequest
import com.nlhd.domain.models.songs.ToggleFavoriteResponse
import io.ktor.client.call.body
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongRepositoryImpl @Inject constructor(
    private val apiService: SongApiService,
    private val tokenManager: TokenManager
) : SongRepository {
    override fun getSongs(): Flow<PagingData<Song>> {
        val token = tokenManager.getToken()
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = { SongPagingSource(apiService, token) }
        ).flow
    }

    override suspend fun getRandomSong(): Result<SongRandomResponse> {
        return try {
            val token = tokenManager.getToken()
            val response = apiService.getRandomSongs(token)
            when (response.status) {
                HttpStatusCode.OK -> {
                    Result.success(response.body<SongRandomResponse>())
                }
                else -> {
                    Result.failure(Exception("HTTP ${response.status.value}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getRandomSong(limit: Int): Result<SongRandomResponse> {
        return try {
            val token = tokenManager.getToken()
            val response = apiService.getRandomSongs(limit, token)
            when (response.status) {
                HttpStatusCode.OK -> {
                    Result.success(response.body<SongRandomResponse>())
                }
                else -> {
                    Result.failure(Exception("HTTP ${response.status.value}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getLikedSongs(): Flow<PagingData<Song>> {
        val token = tokenManager.getToken() ?: ""
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = { FavoritePagingSource(apiService, token) }
        ).flow
    }

    override suspend fun toggleFavorite(songId: String): Result<ToggleFavoriteResponse> {
        return try {
            val token = tokenManager.getToken() ?: ""
            val request = ToggleFavoriteRequest(songId)
            val response = apiService.toggleFavorite(request, token)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getArtistDetail(artistId: String): Result<ArtistDetailResponse> {
        return try {
            val token = tokenManager.getToken()
            val response = apiService.getArtistDetail(artistId, token)
            Result.success(response)
        } catch (e: Exception) {
            Log.d("AAA", "Error mapping artist detail: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getAlbumDetail(albumId: String): Result<AlbumDetailResponse> {
        return try {
            val token = tokenManager.getToken()
            val response = apiService.getAlbumDetail(albumId, token)
            Result.success(response)
        } catch (e: Exception) {
            Log.d("AAA", "Error mapping album detail: ${e.message}")
            Result.failure(e)
        }
    }

    override fun getSongsByTopic(topicId: String): Flow<PagingData<Song>> {
        val token = tokenManager.getToken()
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = { TopicSongsPagingSource(apiService, topicId, token) }
        ).flow
    }

    override fun getSongsByPlaylist(playlistId: String): Flow<PagingData<Song>> {
        val token = tokenManager.getToken()
        return Pager(
            config = PagingConfig(pageSize = 20),
            pagingSourceFactory = { PlaylistSongsPagingSource(apiService, playlistId, token) }
        ).flow
    }
}
