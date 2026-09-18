package com.nlhd.domain.usecase

import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.repository.AuthRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Result<UserResponse> {
        return repository.getProfile()
    }
}
