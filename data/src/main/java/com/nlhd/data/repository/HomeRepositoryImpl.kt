package com.nlhd.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.nlhd.data.local.TokenManager
import com.nlhd.data.remote.HomeApiService
import com.nlhd.data.remote.HomeDiscoverPagingSource
import com.nlhd.domain.models.auth.MessageResponse
import com.nlhd.domain.models.discover.DiscoverSection
import com.nlhd.domain.models.suggestion.SuggestResponse
import com.nlhd.domain.repository.HomeRepository
import io.ktor.client.call.body
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val apiService: HomeApiService,
    private val tokenManager: TokenManager
) : HomeRepository {
    override suspend fun getHomeSuggestions(): Result<SuggestResponse> {
        return try {
            val token = tokenManager.getToken()
            val response = apiService.getHomeSuggestions(token)
            when (response.status) {
                HttpStatusCode.OK -> {
                    Result.success(response.body<SuggestResponse>())
                }
                else -> {
                    val error = try {
                        response.body<MessageResponse>().message
                    } catch (e: Exception) {
                        "HTTP ${response.status.value}"
                    }
                    Result.failure(Exception(error))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getHomeDiscover(): Flow<PagingData<DiscoverSection>> {
        val token = tokenManager.getToken()
        return Pager(
            config = PagingConfig(pageSize = 5, enablePlaceholders = false),
            pagingSourceFactory = { HomeDiscoverPagingSource(apiService, token) }
        ).flow
    }
}
