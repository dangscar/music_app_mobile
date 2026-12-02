package com.nlhd.domain.usecase

import com.nlhd.domain.models.auth.SendOtpRequest
import com.nlhd.domain.models.auth.SendOtpResponse
import com.nlhd.domain.repository.AuthRepository
import javax.inject.Inject

class SendOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(request: SendOtpRequest): Result<SendOtpResponse> {
        return repository.sendOtp(request)
    }
}
