package com.nlhd.feature_auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.auth.ResetPasswordRequest
import com.nlhd.domain.models.auth.SendOtpRequest
import com.nlhd.domain.models.auth.VerifyOtpRequest
import com.nlhd.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ForgotPasswordStep {
    EMAIL,
    OTP,
    RESET_PASSWORD
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _step = MutableStateFlow(ForgotPasswordStep.EMAIL)
    val step: StateFlow<ForgotPasswordStep> = _step.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableSharedFlow<String>()
    val error: SharedFlow<String> = _error.asSharedFlow()

    private val _message = MutableSharedFlow<String>()
    val message: SharedFlow<String> = _message.asSharedFlow()

    private val _resetSuccess = MutableSharedFlow<Boolean>()
    val resetSuccess: SharedFlow<Boolean> = _resetSuccess.asSharedFlow()

    var userEmail: String = ""
        private set

    var verifiedOtp: String = ""
        private set

    fun sendOtp(email: String) {
        if (email.isBlank()) {
            viewModelScope.launch { _error.emit("Please enter your email") }
            return
        }
        userEmail = email
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.sendForgotPasswordOtp(SendOtpRequest(email))
                .onSuccess { response ->
                    _isLoading.value = false
                    _message.emit(response.message)
                    _step.value = ForgotPasswordStep.OTP
                }
                .onFailure { exception ->
                    _isLoading.value = false
                    _error.emit(exception.message ?: "Failed to send OTP")
                }
        }
    }

    fun verifyOtp(otp: String) {
        if (otp.isBlank()) {
            viewModelScope.launch { _error.emit("Please enter OTP code") }
            return
        }
        verifiedOtp = otp
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.verifyForgotPasswordOtp(VerifyOtpRequest(userEmail, otp))
                .onSuccess { response ->
                    _isLoading.value = false
                    _message.emit(response.message)
                    _step.value = ForgotPasswordStep.RESET_PASSWORD
                }
                .onFailure { exception ->
                    _isLoading.value = false
                    _error.emit(exception.message ?: "Invalid OTP code")
                }
        }
    }

    fun resetPassword(newPassword: String, confirmPassword: String) {
        if (newPassword.isBlank() || confirmPassword.isBlank()) {
            viewModelScope.launch { _error.emit("Please fill in all password fields") }
            return
        }
        if (newPassword != confirmPassword) {
            viewModelScope.launch { _error.emit("Passwords do not match") }
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.resetPassword(ResetPasswordRequest(userEmail, verifiedOtp, newPassword))
                .onSuccess { response ->
                    _isLoading.value = false
                    _message.emit(response.message)
                    _resetSuccess.emit(true)
                }
                .onFailure { exception ->
                    _isLoading.value = false
                    _error.emit(exception.message ?: "Failed to reset password")
                }
        }
    }

    fun backToStep(targetStep: ForgotPasswordStep) {
        _step.value = targetStep
    }
}
