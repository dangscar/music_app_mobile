package com.nlhd.feature_home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.usecase.songs.GetSongsByPlaylistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    private val getSongsByPlaylistUseCase: GetSongsByPlaylistUseCase
) : ViewModel() {

    fun getSongsByPlaylist(playlistId: String): Flow<PagingData<Song>> {
        return getSongsByPlaylistUseCase(playlistId).cachedIn(viewModelScope)
    }
}
