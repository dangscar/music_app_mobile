package com.nlhd.feature_settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.auth.LogoutResponse
import com.nlhd.domain.usecase.LogoutUseCase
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
class SettingsViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _logoutEvent = MutableSharedFlow<Result<LogoutResponse>>()
    val logoutEvent: SharedFlow<Result<LogoutResponse>> = _logoutEvent.asSharedFlow()

    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = logoutUseCase()
            _isLoading.value = false
            _logoutEvent.emit(result)
        }
    }
}
