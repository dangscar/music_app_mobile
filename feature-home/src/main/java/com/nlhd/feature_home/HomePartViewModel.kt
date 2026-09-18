package com.nlhd.feature_home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.songs.SongRandomResponse
import com.nlhd.domain.usecase.songs.GetRandomSongLimitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomePartViewModel @Inject constructor(
    private val getRandomSongLimitUseCase: GetRandomSongLimitUseCase
): ViewModel() {

    private var _randomSongs = MutableStateFlow<Result<SongRandomResponse>?>(null)
    val randomSongs = _randomSongs.asStateFlow()

    private var _isLoadingRandomSongs = MutableStateFlow(false)
    val isLoadingRandomSongs = _isLoadingRandomSongs.asStateFlow()

    init {
        getRandomSongs()
    }

    fun getRandomSongs() = viewModelScope.launch {
        _isLoadingRandomSongs.value = true
        _randomSongs.value = getRandomSongLimitUseCase.invoke(10)
        _isLoadingRandomSongs.value = false
    }
}