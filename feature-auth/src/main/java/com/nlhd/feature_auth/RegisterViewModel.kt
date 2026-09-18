package com.nlhd.feature_auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.auth.RegisterRequest
import com.nlhd.domain.repository.TokenRepository
import com.nlhd.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableSharedFlow<String>()
    val error = _error.asSharedFlow()

    private val _success = MutableSharedFlow<Unit>()
    val success = _success.asSharedFlow()

    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            registerUseCase(request)
                .onSuccess { response ->
                    response.user?.token?.let { token ->
                        tokenRepository.saveToken(token)
                        _success.emit(Unit)
                    } ?: _error.emit("Registration successful but no token received")
                }
                .onFailure { exception ->
                    _error.emit(exception.message ?: "Registration failed")
                }
            _isLoading.value = false
        }
    }
}
