package com.nlhd.feature_auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.auth.RegisterRequest
import com.nlhd.domain.models.auth.SendOtpRequest
import com.nlhd.domain.models.auth.VerifyOtpRequest
import com.nlhd.domain.repository.TokenRepository
import com.nlhd.domain.usecase.RegisterUseCase
import com.nlhd.domain.usecase.SendOtpUseCase
import com.nlhd.domain.usecase.VerifyOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class RegisterStep {
    SEND_OTP,
    VERIFY_OTP,
    REGISTER_INFO
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val sendOtpUseCase: SendOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val registerUseCase: RegisterUseCase,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _currentStep = MutableStateFlow(RegisterStep.SEND_OTP)
    val currentStep = _currentStep.asStateFlow()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _otp = MutableStateFlow("")
    val otp = _otp.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableSharedFlow<String>()
    val error = _error.asSharedFlow()

    private val _message = MutableSharedFlow<String>()
    val message = _message.asSharedFlow()

    private val _registerSuccess = MutableSharedFlow<Unit>()
    val registerSuccess = _registerSuccess.asSharedFlow()

    fun sendOtp(emailInput: String) {
        if (emailInput.isBlank()) {
            viewModelScope.launch { _error.emit("Please enter your email") }
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            sendOtpUseCase(SendOtpRequest(emailInput))
                .onSuccess { response ->
                    _email.value = emailInput
                    _message.emit(response.message)
                    _currentStep.value = RegisterStep.VERIFY_OTP
                }
                .onFailure { exception ->
                    _error.emit(exception.message ?: "Failed to send OTP")
                }
            _isLoading.value = false
        }
    }

    fun verifyOtp(otpInput: String) {
        if (otpInput.isBlank()) {
            viewModelScope.launch { _error.emit("Please enter the OTP code") }
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            verifyOtpUseCase(VerifyOtpRequest(_email.value, otpInput))
                .onSuccess { response ->
                    _otp.value = otpInput
                    _message.emit(response.message)
                    _currentStep.value = RegisterStep.REGISTER_INFO
                }
                .onFailure { exception ->
                    _error.emit(exception.message ?: "Invalid OTP")
                }
            _isLoading.value = false
        }
    }

    fun register(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            viewModelScope.launch { _error.emit("Please fill in username and password") }
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val request = RegisterRequest(
                username = username,
                email = _email.value,
                password = password,
                otp = _otp.value,
                avatar = "https://i.pinimg.com/736x/46/12/5f/46125f78d9efe0fe7f96fc71c6f70670.jpg"
            )
            registerUseCase(request)
                .onSuccess { response ->
                    response.user?.token?.let { token ->
                        tokenRepository.saveToken(token)
                        _registerSuccess.emit(Unit)
                    } ?: _error.emit("Registration successful but no token received")
                }
                .onFailure { exception ->
                    _error.emit(exception.message ?: "Registration failed")
                }
            _isLoading.value = false
        }
    }

    fun resendOtp() {
        if (_email.value.isNotBlank()) {
            sendOtp(_email.value)
        }
    }

    fun handleBackPressed(): Boolean {
        return when (_currentStep.value) {
            RegisterStep.REGISTER_INFO -> {
                _currentStep.value = RegisterStep.VERIFY_OTP
                true
            }
            RegisterStep.VERIFY_OTP -> {
                _currentStep.value = RegisterStep.SEND_OTP
                true
            }
            RegisterStep.SEND_OTP -> false
        }
    }
}
