package com.nlhd.feature_auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.auth.LoginRequest
import com.nlhd.domain.repository.TokenRepository
import com.nlhd.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val tokenRepository: TokenRepository
): ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableSharedFlow<String>()
    val error = _error.asSharedFlow()

    private val _success = MutableSharedFlow<Unit>()
    val success = _success.asSharedFlow()

    fun login(request: LoginRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            loginUseCase(request).onSuccess { response ->
                response.token.let { token->
                    tokenRepository.saveToken(token)
                    _success.emit(Unit)
                }
            }.onFailure { exception ->
                _error.emit(exception.message ?: "Login Failed")
                _isLoading.value = false
            }
        }
    }
}