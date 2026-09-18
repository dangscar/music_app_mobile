package com.nlhd.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.statement.HttpResponse
import io.ktor.client.request.get
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TopicApiService @Inject constructor(
    private val client: HttpClient
) {
    suspend fun getTopics(): HttpResponse {
        return client.get("topics")
    }
}
