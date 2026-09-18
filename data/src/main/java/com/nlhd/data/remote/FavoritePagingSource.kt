package com.nlhd.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nlhd.domain.models.songs.Song
import javax.inject.Inject

class FavoritePagingSource @Inject constructor(
    private val apiService: SongApiService,
    private val token: String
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
            val response = apiService.getFavorites(page = page, limit = params.loadSize, token = token)
            LoadResult.Page(
                data = response.favorites.map { it.songId },
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.favorites.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
