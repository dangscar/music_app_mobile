package com.nlhd.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nlhd.domain.models.playlists.Playlist
import com.nlhd.domain.models.playlists.PlaylistResponse
import com.nlhd.domain.repository.TokenRepository
import io.ktor.client.call.body
import io.ktor.http.HttpStatusCode

class PlaylistPagingSource(
    private val apiService: PlaylistApiService,
    private val tokenRepository: TokenRepository
) : PagingSource<Int, Playlist>() {

    override fun getRefreshKey(state: PagingState<Int, Playlist>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Playlist> {
        val page = params.key ?: 1
        val limit = params.loadSize

        return try {
            val token = tokenRepository.getToken() 
                ?: return LoadResult.Error(Exception("No token found"))
            
            val response = apiService.getPlaylists(page, limit, token)
            
            if (response.status == HttpStatusCode.OK) {
                val data = response.body<PlaylistResponse>()
                LoadResult.Page(
                    data = data.playlists,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (data.playlists.isEmpty()) null else page + 1
                )
            } else {
                LoadResult.Error(Exception("HTTP ${response.status.value}"))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
