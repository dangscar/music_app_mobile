package com.nlhd.feature_library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.playlists.CreatePlaylistRequest
import com.nlhd.domain.models.playlists.CreatePlaylistResponse
import com.nlhd.domain.usecase.playlists.CreatePlaylistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePlaylistViewModel @Inject constructor(
    private val createPlaylistUseCase: CreatePlaylistUseCase
) : ViewModel() {

    private val _createResult = MutableStateFlow<Result<CreatePlaylistResponse>?>(null)
    val createResult: StateFlow<Result<CreatePlaylistResponse>?> = _createResult.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun createPlaylist(name: String) {
        if (name.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            val request = CreatePlaylistRequest(
                name = name,
                description = "My new playlist",
                coverImage = "https://fastly.picsum.photos/id/237/200/300.jpg?hmac=TmmQSbShHz9CdQm0NkEjx1Dyh_Y984R9LpNrpvH2D_U",
                isPublic = true
            )
            val result = createPlaylistUseCase(request)
            _createResult.value = result
            _isLoading.value = false
        }
    }
}
