package com.nlhd.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.nlhd.data.remote.PlaylistApiService
import com.nlhd.data.remote.PlaylistPagingSource
import com.nlhd.domain.models.playlists.CreatePlaylistRequest
import com.nlhd.domain.models.playlists.CreatePlaylistResponse
import com.nlhd.domain.models.playlists.Playlist
import com.nlhd.domain.repository.PlaylistRepository
import com.nlhd.domain.repository.TokenRepository
import io.ktor.client.call.body
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepositoryImpl @Inject constructor(
    private val apiService: PlaylistApiService,
    private val tokenRepository: TokenRepository
) : PlaylistRepository {
    override fun getPlaylists(): Flow<PagingData<Playlist>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { PlaylistPagingSource(apiService, tokenRepository) }
        ).flow
    }

    override suspend fun createPlaylist(request: CreatePlaylistRequest): Result<CreatePlaylistResponse> {
        return try {
            val token = tokenRepository.getToken() ?: return Result.failure(Exception("No token found"))
            val response = apiService.createPlaylist(request, token)
            if (response.status == HttpStatusCode.Created || response.status == HttpStatusCode.OK) {
                Result.success(response.body<CreatePlaylistResponse>())
            } else {
                Result.failure(Exception("HTTP ${response.status.value}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
