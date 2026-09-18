package com.nlhd.data.remote

import com.nlhd.domain.models.suggestion.SuggestResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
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
}
