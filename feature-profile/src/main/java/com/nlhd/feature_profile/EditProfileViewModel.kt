package com.nlhd.feature_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.usecase.ObserveProfileUseCase
import com.nlhd.domain.usecase.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val observeProfileUseCase: ObserveProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    val profile: StateFlow<UserResponse?> = observeProfileUseCase()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _updateResult = MutableStateFlow<Result<UserResponse>?>(null)
    val updateResult: StateFlow<Result<UserResponse>?> = _updateResult.asStateFlow()

    fun updateProfile(username: String, avatar: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = updateProfileUseCase(username = username, avatar = avatar)
            _updateResult.value = result
            _isLoading.value = false
        }
    }
    
    fun resetUpdateResult() {
        _updateResult.value = null
    }
}
