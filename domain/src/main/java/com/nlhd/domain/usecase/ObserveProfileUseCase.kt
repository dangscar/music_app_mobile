package com.nlhd.domain.usecase

import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ObserveProfileUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): StateFlow<UserResponse?> {
        return repository.userProfile
    }
}
