package com.nlhd.data.remote

import com.nlhd.domain.models.songs.AlbumDetailResponse
import com.nlhd.domain.models.songs.ArtistDetailResponse
import com.nlhd.domain.models.songs.FavoriteResponse
import com.nlhd.domain.models.songs.SongRandomResponse
import com.nlhd.domain.models.songs.SongResponse
import com.nlhd.domain.models.songs.ToggleFavoriteRequest
import com.nlhd.domain.models.songs.ToggleFavoriteResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongApiService @Inject constructor(
    private val client: HttpClient
) {
    suspend fun getSongs(page: Int, limit: Int, token: String? = null): SongResponse {
        return client.get("songs") {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
            parameter("page", page)
            parameter("limit", limit)
        }.body<SongResponse>()
    }

    suspend fun getRandomSongs(token: String? = null): HttpResponse {
        return client.get("songs/random") {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
        }.body()
    }

    suspend fun getRandomSongs(limit: Int, token: String? = null): HttpResponse {
        return client.get("songs/random") {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
            parameter("limit", limit)
        }.body()
    }

    suspend fun getFavorites(page: Int, limit: Int, token: String): FavoriteResponse {
        return client.get("favorites") {
            header(HttpHeaders.Authorization, "Bearer $token")
            parameter("page", page)
            parameter("limit", limit)
        }.body<FavoriteResponse>()
    }

    suspend fun toggleFavorite(request: ToggleFavoriteRequest, token: String): ToggleFavoriteResponse {
        return client.post("favorites/toggle") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ToggleFavoriteResponse>()
    }

    suspend fun getArtistDetail(artistId: String, token: String?): ArtistDetailResponse {
        return client.get("artists/$artistId") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
        }.body<ArtistDetailResponse>()
    }

    suspend fun getAlbumDetail(albumId: String, token: String?): AlbumDetailResponse {
        return client.get("albums/$albumId") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
        }.body<AlbumDetailResponse>()
    }

    suspend fun getSongsByTopic(topicId: String, page: Int, limit: Int, token: String? = null): SongResponse {
        return client.get("songs/topic/$topicId") {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
            parameter("page", page)
            parameter("limit", limit)
        }.body<SongResponse>()
    }

    suspend fun getSongsByPlaylist(playlistId: String, page: Int, limit: Int, token: String? = null): SongResponse {
        return client.get("playlists/$playlistId/songs") {
            token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
            parameter("page", page)
            parameter("limit", limit)
        }.body<SongResponse>()
    }
}
