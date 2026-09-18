package com.nlhd.domain.repository

import com.nlhd.domain.models.auth.LoginRequest
import com.nlhd.domain.models.auth.LoginResponse
import com.nlhd.domain.models.auth.RegisterRequest
import com.nlhd.domain.models.auth.RegisterResponse
import com.nlhd.domain.models.auth.UpdateProfileRequest
import com.nlhd.domain.models.auth.UserResponse
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val userProfile: StateFlow<UserResponse?>
    suspend fun register(request: RegisterRequest): Result<RegisterResponse>
    suspend fun login(request: LoginRequest): Result<LoginResponse>
    suspend fun getProfile(): Result<UserResponse>
    suspend fun updateProfile(request: UpdateProfileRequest): Result<UserResponse>
}
