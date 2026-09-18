package com.nlhd.feature_player.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.usecase.songs.GetRandomSongUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerBottomSheetViewModel @Inject constructor(
    private val getRandomSongUseCase: GetRandomSongUseCase
): ViewModel() {

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs = _songs.asStateFlow()

    fun getRandomSong() {
        viewModelScope.launch {
            getRandomSongUseCase().onSuccess {
                _songs.value = it.data
            }.onFailure {
                Log.d("AAA", it.toString())
            }
        }
    }
}