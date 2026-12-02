package com.nlhd.data.remote

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nlhd.domain.models.discover.DiscoverResponse
import com.nlhd.domain.models.discover.DiscoverSection
import io.ktor.client.call.body
import io.ktor.http.HttpStatusCode

class HomeDiscoverPagingSource(
    private val apiService: HomeApiService,
    private val token: String? = null
) : PagingSource<Int, DiscoverSection>() {

    override fun getRefreshKey(state: PagingState<Int, DiscoverSection>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, DiscoverSection> {
        val page = params.key ?: 1
        return try {
            val response = apiService.getHomeDiscover(page = page, token = token)
            if (response.status == HttpStatusCode.OK) {
                val discoverResponse = response.body<DiscoverResponse>()
                val sections = discoverResponse.data.sections
                val hasNext = discoverResponse.data.pagination?.hasNextPage == true
                LoadResult.Page(
                    data = sections,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (hasNext && sections.isNotEmpty()) page + 1 else null
                )
            } else {
                LoadResult.Error(Exception("HTTP ${response.status.value}"))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
