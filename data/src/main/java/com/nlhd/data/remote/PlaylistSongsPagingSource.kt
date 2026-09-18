package com.nlhd.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nlhd.domain.models.songs.Song

class PlaylistSongsPagingSource(
    private val apiService: SongApiService,
    private val playlistId: String,
    private val token: String? = null
) : PagingSource<Int, Song>() {

    override fun getRefreshKey(state: PagingState<Int, Song>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Song> {
        val page = params.key ?: 1
        return try {
            val response = apiService.getSongsByPlaylist(playlistId = playlistId, page = page, limit = 20, token = token)
            LoadResult.Page(
                data = response.songs,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.songs.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
