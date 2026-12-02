package com.nlhd.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeApiService @Inject constructor(
    private val client: HttpClient
) {
    suspend fun getHomeSuggestions(token: String? = null): HttpResponse {
        return client.get("home") {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
        }
    }

    suspend fun getHomeDiscover(page: Int = 1, token: String? = null): HttpResponse {
        return client.get("home/discover?page=$page") {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
        }
    }
}
