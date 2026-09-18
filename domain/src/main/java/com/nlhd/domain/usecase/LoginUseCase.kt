package com.nlhd.domain.usecase

import com.nlhd.domain.models.auth.LoginRequest
import com.nlhd.domain.models.auth.LoginResponse
import com.nlhd.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(request: LoginRequest): Result<LoginResponse> {
        return repository.login(request)
    }
}
