package com.nlhd.data.repository

import com.nlhd.data.remote.TopicApiService
import com.nlhd.domain.models.auth.MessageResponse
import com.nlhd.domain.models.topic.TopicResponse
import com.nlhd.domain.repository.TopicRepository
import io.ktor.client.call.body
import io.ktor.http.HttpStatusCode
import javax.inject.Inject

class TopicRepositoryImpl @Inject constructor(
    private val apiService: TopicApiService
) : TopicRepository {
    override suspend fun getTopics(): Result<TopicResponse> {
        return try {
            val response = apiService.getTopics()
            when (response.status) {
                HttpStatusCode.OK -> {
                    Result.success(response.body<TopicResponse>())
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
}
