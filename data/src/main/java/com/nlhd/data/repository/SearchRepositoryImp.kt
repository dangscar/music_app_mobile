package com.nlhd.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.nlhd.data.local.TokenManager
import com.nlhd.data.remote.SearchApiService
import com.nlhd.data.remote.SearchPagingSource
import com.nlhd.domain.models.search.SearchItem
import com.nlhd.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchRepositoryImp @Inject constructor(
    private val apiService: SearchApiService,
    private val tokenManager: TokenManager
): SearchRepository {
    override fun search(query: String): Flow<PagingData<SearchItem>> {
        val token = tokenManager.getToken()
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { SearchPagingSource(apiService, query, token) }
        ).flow
    }
}