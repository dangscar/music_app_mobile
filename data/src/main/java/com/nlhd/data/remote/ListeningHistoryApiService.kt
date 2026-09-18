package com.nlhd.data.remote

import com.nlhd.domain.models.songs.ListeningHistoryResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ListeningHistoryApiService @Inject constructor(
    private val client: HttpClient
) {
    suspend fun getListeningHistory(page: Int, limit: Int, token: String): ListeningHistoryResponse {
        return client.get("listening-history/me") {
            header(HttpHeaders.Authorization, "Bearer $token")
            parameter("page", page)
            parameter("limit", limit)
        }.body<ListeningHistoryResponse>()
    }
}
