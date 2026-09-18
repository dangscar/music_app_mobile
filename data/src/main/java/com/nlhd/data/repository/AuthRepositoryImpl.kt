package com.nlhd.data.repository

import android.util.Log
import com.nlhd.data.remote.AuthApiService
import com.nlhd.domain.models.auth.LoginRequest
import com.nlhd.domain.models.auth.LoginResponse
import com.nlhd.domain.models.auth.MessageResponse
import com.nlhd.domain.models.auth.RegisterRequest
import com.nlhd.domain.models.auth.RegisterResponse
import com.nlhd.domain.models.auth.UpdateProfileRequest
import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.repository.AuthRepository
import com.nlhd.domain.repository.TokenRepository
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val apiService: AuthApiService,
    private val tokenRepository: TokenRepository
) : AuthRepository {

    private val _userProfile = MutableStateFlow<UserResponse?>(null)
    override val userProfile: StateFlow<UserResponse?> = _userProfile.asStateFlow()

    override suspend fun register(request: RegisterRequest): Result<RegisterResponse> {
        return try {
            val response = apiService.register(request)
            when (response.status) {
                HttpStatusCode.OK -> {
                    Result.success(response.body<RegisterResponse>())
                }
                HttpStatusCode.Unauthorized -> {
                    val error = response.body<MessageResponse>()
                    Result.failure(Exception(error.message))
                }
                else -> {
                    Result.failure(Exception("HTTP ${response.status.value}"))
                }

            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return try {
            val response = apiService.login(request)

            when (response.status) {
                HttpStatusCode.OK -> {
                    val loginResponse = response.body<LoginResponse>()
                    // We don't have full UserResponse here, but usually login returns some user data.
                    // If login returns user data, we could update _userProfile here.
                    Result.success(loginResponse)
                }

                HttpStatusCode.Unauthorized -> {
                    val error = response.body<MessageResponse>()
                    Result.failure(Exception(error.message))
                }

                else -> {
                    Result.failure(Exception("HTTP ${response.status.value}"))
                }
            }
        }
        catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProfile(): Result<UserResponse> {
        return try {
            val token = tokenRepository.getToken() ?: return Result.failure(Exception("No token found"))
            val response = apiService.getProfile(token)
            when (response.status) {
                HttpStatusCode.OK -> {
                    val userResponse = response.body<UserResponse>()
                    _userProfile.value = userResponse
                    Result.success(userResponse)
                }
                HttpStatusCode.Unauthorized -> {
                    val error = response.body<MessageResponse>()
                    Result.failure(Exception(error.message))
                }
                else -> {
                    Result.failure(Exception("HTTP ${response.status.value}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(request: UpdateProfileRequest): Result<UserResponse> {
        return try {
            val token = tokenRepository.getToken() ?: return Result.failure(Exception("No token found"))
            val response = apiService.updateProfile(token, request)
            when (response.status) {
                HttpStatusCode.OK -> {
                    val userResponse = response.body<UserResponse>()
                    _userProfile.value = userResponse
                    Result.success(userResponse)
                }
                HttpStatusCode.Unauthorized -> {
                    val error = response.body<MessageResponse>()
                    Result.failure(Exception(error.message))
                }
                else -> {
                    Result.failure(Exception("HTTP ${response.status.value}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
