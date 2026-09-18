package com.nlhd.data.repository

import android.util.Log
import com.nlhd.data.local.TokenManager
import com.nlhd.data.remote.HomeApiService
import com.nlhd.domain.models.auth.MessageResponse
import com.nlhd.domain.models.suggestion.SuggestResponse
import com.nlhd.domain.repository.HomeRepository
import io.ktor.client.call.body
import io.ktor.http.HttpStatusCode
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
                    // Try to parse MessageResponse if available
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
}
