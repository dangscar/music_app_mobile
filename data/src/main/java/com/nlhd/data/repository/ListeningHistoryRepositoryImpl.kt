package com.nlhd.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.nlhd.data.remote.ListeningHistoryApiService
import com.nlhd.data.remote.ListeningHistoryPagingSource
import com.nlhd.domain.models.songs.ListeningHistoryItem
import com.nlhd.domain.repository.ListeningHistoryRepository
import com.nlhd.domain.repository.TokenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ListeningHistoryRepositoryImpl @Inject constructor(
    private val apiService: ListeningHistoryApiService,
    private val tokenRepository: TokenRepository
) : ListeningHistoryRepository {
    override fun getListeningHistory(): Flow<PagingData<ListeningHistoryItem>> {
        val token = tokenRepository.getToken() ?: return emptyFlow()
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                ListeningHistoryPagingSource(apiService, token)
            }
        ).flow
    }
}
