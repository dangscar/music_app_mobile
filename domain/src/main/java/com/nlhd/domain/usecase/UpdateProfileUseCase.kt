package com.nlhd.domain.usecase

import com.nlhd.domain.models.auth.UpdateProfileRequest
import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.repository.AuthRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(username: String? = null, avatar: String? = null): Result<UserResponse> {
        val request = UpdateProfileRequest(username = username, avatar = avatar)
        return repository.updateProfile(request)
    }
}
