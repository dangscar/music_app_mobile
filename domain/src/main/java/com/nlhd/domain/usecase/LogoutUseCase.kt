package com.nlhd.domain.usecase

import com.nlhd.domain.models.auth.LogoutResponse
import com.nlhd.domain.repository.AuthRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Result<LogoutResponse> {
        return repository.logout()
    }
}
