package com.nlhd.data.remote

import com.nlhd.domain.models.auth.LoginRequest
import com.nlhd.domain.models.auth.RegisterRequest
import com.nlhd.domain.models.auth.ResetPasswordRequest
import com.nlhd.domain.models.auth.SendOtpRequest
import com.nlhd.domain.models.auth.UpdateProfileRequest
import com.nlhd.domain.models.auth.VerifyOtpRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthApiService @Inject constructor(
    private val client: HttpClient
) {
    suspend fun sendOtp(request: SendOtpRequest): HttpResponse {
        return client.post("users/send-otp") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun verifyOtp(request: VerifyOtpRequest): HttpResponse {
        return client.post("users/verify-otp") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun sendForgotPasswordOtp(request: SendOtpRequest): HttpResponse {
        return client.post("users/forgot-password/send-otp") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun verifyForgotPasswordOtp(request: VerifyOtpRequest): HttpResponse {
        return client.post("users/forgot-password/verify-otp") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun resetPassword(request: ResetPasswordRequest): HttpResponse {
        return client.post("users/reset-password") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun register(request: RegisterRequest): HttpResponse {
        return client.post("users") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun login(request: LoginRequest): HttpResponse {
        return client.post("users/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getProfile(token: String): HttpResponse {
        return client.get("users/me") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }

    suspend fun updateProfile(token: String, request: UpdateProfileRequest): HttpResponse {
        return client.patch("users/me") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun logout(token: String): HttpResponse {
        return client.post("users/logout") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }
}
