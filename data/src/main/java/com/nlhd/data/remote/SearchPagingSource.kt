package com.nlhd.data.remote

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nlhd.domain.models.search.SearchItem

class SearchPagingSource(
    private val apiService: SearchApiService,
    private val query: String,
    private val token: String? = null
): PagingSource<Int, SearchItem>() {
    override fun getRefreshKey(state: PagingState<Int, SearchItem>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SearchItem> {
        val page = params.key ?: 1
        return try {
            val response = apiService.search(query, page, 10, token)
            LoadResult.Page(
                data = response.data,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.data.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}