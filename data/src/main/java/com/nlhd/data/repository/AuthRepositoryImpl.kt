package com.nlhd.data.repository

import android.util.Log
import com.nlhd.data.remote.AuthApiService
import com.nlhd.domain.models.auth.LoginRequest
import com.nlhd.domain.models.auth.LoginResponse
import com.nlhd.domain.models.auth.LogoutResponse
import com.nlhd.domain.models.auth.MessageResponse
import com.nlhd.domain.models.auth.RegisterRequest
import com.nlhd.domain.models.auth.RegisterResponse
import com.nlhd.domain.models.auth.ResetPasswordRequest
import com.nlhd.domain.models.auth.ResetPasswordResponse
import com.nlhd.domain.models.auth.SendOtpRequest
import com.nlhd.domain.models.auth.SendOtpResponse
import com.nlhd.domain.models.auth.UpdateProfileRequest
import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.models.auth.VerifyOtpRequest
import com.nlhd.domain.models.auth.VerifyOtpResponse
import com.nlhd.domain.repository.AuthRepository
import com.nlhd.domain.repository.TokenRepository
import io.ktor.client.call.body
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val apiService: AuthApiService,
    private val tokenRepository: TokenRepository
) : AuthRepository {

    private val _userProfile = MutableStateFlow<UserResponse?>(null)
    override val userProfile: StateFlow<UserResponse?> = _userProfile.asStateFlow()

    override suspend fun sendOtp(request: SendOtpRequest): Result<SendOtpResponse> {
        return try {
            val response = apiService.sendOtp(request)
            val result = response.body<SendOtpResponse>()
            if (result.success) {
                Result.success(result)
            } else {
                Result.failure(Exception(result.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyOtp(request: VerifyOtpRequest): Result<VerifyOtpResponse> {
        return try {
            val response = apiService.verifyOtp(request)
            val result = response.body<VerifyOtpResponse>()
            if (result.success) {
                Result.success(result)
            } else {
                Result.failure(Exception(result.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendForgotPasswordOtp(request: SendOtpRequest): Result<SendOtpResponse> {
        return try {
            val response = apiService.sendForgotPasswordOtp(request)
            val result = response.body<SendOtpResponse>()
            if (result.success) {
                Result.success(result)
            } else {
                Result.failure(Exception(result.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyForgotPasswordOtp(request: VerifyOtpRequest): Result<VerifyOtpResponse> {
        return try {
            val response = apiService.verifyForgotPasswordOtp(request)
            val result = response.body<VerifyOtpResponse>()
            if (result.success) {
                Result.success(result)
            } else {
                Result.failure(Exception(result.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetPassword(request: ResetPasswordRequest): Result<ResetPasswordResponse> {
        return try {
            val response = apiService.resetPassword(request)
            val result = response.body<ResetPasswordResponse>()
            if (result.success) {
                Result.success(result)
            } else {
                Result.failure(Exception(result.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(request: RegisterRequest): Result<RegisterResponse> {
        return try {
            val response = apiService.register(request)
            when (response.status) {
                HttpStatusCode.OK, HttpStatusCode.Created -> {
                    val registerResponse = response.body<RegisterResponse>()
                    if (registerResponse.success) {
                        Result.success(registerResponse)
                    } else {
                        Result.failure(Exception(registerResponse.message))
                    }
                }
                HttpStatusCode.BadRequest, HttpStatusCode.Unauthorized -> {
                    val error = try {
                        response.body<MessageResponse>()
                    } catch (e: Exception) {
                        MessageResponse(message = "Registration failed", success = false)
                    }
                    Result.failure(Exception(error.message))
                }
                else -> {
                    val error = try {
                        response.body<MessageResponse>()
                    } catch (e: Exception) {
                        MessageResponse(message = "HTTP ${response.status.value}", success = false)
                    }
                    Result.failure(Exception(error.message))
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

    override suspend fun logout(): Result<LogoutResponse> {
        return try {
            val token = tokenRepository.getToken() ?: run {
                tokenRepository.clearToken()
                _userProfile.value = null
                return Result.success(LogoutResponse(success = true, message = "Logged out successfully"))
            }
            val response = apiService.logout(token)
            val logoutResponse = try {
                response.body<LogoutResponse>()
            } catch (e: Exception) {
                LogoutResponse(
                    success = response.status == HttpStatusCode.OK,
                    message = if (response.status == HttpStatusCode.OK) "Logged out successfully" else "Invalid or expired token"
                )
            }
            tokenRepository.clearToken()
            _userProfile.value = null
            if (logoutResponse.success) {
                Result.success(logoutResponse)
            } else {
                Result.failure(Exception(logoutResponse.message))
            }
        } catch (e: Exception) {
            tokenRepository.clearToken()
            _userProfile.value = null
            Result.failure(e)
        }
    }
}
