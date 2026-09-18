package com.nlhd.feature_home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.songs.AlbumDetailResponse
import com.nlhd.domain.usecase.songs.GetAlbumDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
    private val getAlbumDetailUseCase: GetAlbumDetailUseCase
) : ViewModel() {

    private val _albumDetail = MutableStateFlow<Result<AlbumDetailResponse>?>(null)
    val albumDetail: StateFlow<Result<AlbumDetailResponse>?> = _albumDetail.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun getAlbumDetail(albumId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = getAlbumDetailUseCase(albumId)
            _albumDetail.value = result
            _isLoading.value = false
        }
    }
}
