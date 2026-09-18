package com.nlhd.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nlhd.domain.models.songs.ListeningHistoryItem

class ListeningHistoryPagingSource(
    private val apiService: ListeningHistoryApiService,
    private val token: String
) : PagingSource<Int, ListeningHistoryItem>() {

    override fun getRefreshKey(state: PagingState<Int, ListeningHistoryItem>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ListeningHistoryItem> {
        val page = params.key ?: 1
        return try {
            val response = apiService.getListeningHistory(page = page, limit = params.loadSize, token = token)
            LoadResult.Page(
                data = response.history,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.history.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
