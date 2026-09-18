package com.nlhd.data.remote

import com.nlhd.domain.models.playlists.CreatePlaylistRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistApiService @Inject constructor(
    private val client: HttpClient
) {
    suspend fun getPlaylists(page: Int, limit: Int, token: String): HttpResponse {
        return client.get("playlists") {
            header(HttpHeaders.Authorization, "Bearer $token")
            parameter("page", page)
            parameter("limit", limit)
        }
    }

    suspend fun createPlaylist(request: CreatePlaylistRequest, token: String): HttpResponse {
        return client.post("playlists") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }
}
