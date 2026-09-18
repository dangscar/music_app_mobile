package com.nlhd.data.remote

import com.nlhd.domain.models.search.SearchResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import javax.inject.Inject

class SearchApiService @Inject constructor(
    private val client: HttpClient
) {
    suspend fun search(query: String, page: Int, limit: Int, token: String? = null): SearchResponse {
        return client.get("search") {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
            parameter("q", query)
            parameter("page", page)
            parameter("limit", limit)
        }.body()
    }
}
