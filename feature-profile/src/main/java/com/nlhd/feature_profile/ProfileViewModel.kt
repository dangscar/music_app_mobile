package com.nlhd.feature_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.auth.LogoutResponse
import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.usecase.GetProfileUseCase
import com.nlhd.domain.usecase.LogoutUseCase
import com.nlhd.domain.usecase.ObserveProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val observeProfileUseCase: ObserveProfileUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    val profile: StateFlow<UserResponse?> = observeProfileUseCase()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _logoutEvent = MutableSharedFlow<Result<LogoutResponse>>()
    val logoutEvent: SharedFlow<Result<LogoutResponse>> = _logoutEvent.asSharedFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            getProfileUseCase()
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = logoutUseCase()
            _isLoading.value = false
            _logoutEvent.emit(result)
        }
    }
}
