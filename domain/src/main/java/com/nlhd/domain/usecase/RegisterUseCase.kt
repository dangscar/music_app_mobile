package com.nlhd.domain.usecase

import com.nlhd.domain.models.auth.RegisterRequest
import com.nlhd.domain.models.auth.RegisterResponse
import com.nlhd.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(request: RegisterRequest): Result<RegisterResponse> {
        return repository.register(request)
    }
}
