package com.nlhd.domain.repository

import com.nlhd.domain.models.auth.LoginRequest
import com.nlhd.domain.models.auth.LoginResponse
import com.nlhd.domain.models.auth.LogoutResponse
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
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val userProfile: StateFlow<UserResponse?>
    suspend fun sendOtp(request: SendOtpRequest): Result<SendOtpResponse>
    suspend fun verifyOtp(request: VerifyOtpRequest): Result<VerifyOtpResponse>
    suspend fun sendForgotPasswordOtp(request: SendOtpRequest): Result<SendOtpResponse>
    suspend fun verifyForgotPasswordOtp(request: VerifyOtpRequest): Result<VerifyOtpResponse>
    suspend fun resetPassword(request: ResetPasswordRequest): Result<ResetPasswordResponse>
    suspend fun register(request: RegisterRequest): Result<RegisterResponse>
    suspend fun login(request: LoginRequest): Result<LoginResponse>
    suspend fun getProfile(): Result<UserResponse>
    suspend fun updateProfile(request: UpdateProfileRequest): Result<UserResponse>
    suspend fun logout(): Result<LogoutResponse>
}
