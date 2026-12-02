package com.nlhd.domain.usecase

import com.nlhd.domain.models.auth.VerifyOtpRequest
import com.nlhd.domain.models.auth.VerifyOtpResponse
import com.nlhd.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(request: VerifyOtpRequest): Result<VerifyOtpResponse> {
        return repository.verifyOtp(request)
    }
}
