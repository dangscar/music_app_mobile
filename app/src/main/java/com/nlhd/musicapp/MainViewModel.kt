package com.nlhd.musicapp

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.usecase.GetProfileUseCase
import com.nlhd.domain.usecase.ObserveProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val observeProfileUseCase: ObserveProfileUseCase
) : ViewModel() {

    val profile: StateFlow<UserResponse?> = observeProfileUseCase()

    private val _sessionStatus = MutableStateFlow<Result<UserResponse>?>(null)
    val sessionStatus = _sessionStatus.asStateFlow()

    fun checkSession() {
        viewModelScope.launch {
            val result = getProfileUseCase()
            Log.d("AAA", "checkSession: $result")
            _sessionStatus.value = result
        }
    }
}
