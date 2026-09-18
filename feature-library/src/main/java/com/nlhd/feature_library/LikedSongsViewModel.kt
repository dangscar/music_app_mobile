package com.nlhd.feature_library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.usecase.songs.GetLikedSongsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class LikedSongsViewModel @Inject constructor(
    private val getLikedSongsUseCase: GetLikedSongsUseCase
) : ViewModel() {

    val likedSongs: Flow<PagingData<Song>> = getLikedSongsUseCase()
        .cachedIn(viewModelScope)
}
