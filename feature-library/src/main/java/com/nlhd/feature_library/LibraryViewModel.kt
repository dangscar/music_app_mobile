package com.nlhd.feature_library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertHeaderItem
import androidx.paging.map
import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.usecase.ObserveProfileUseCase
import com.nlhd.domain.usecase.playlists.GetPlaylistsUseCase
import com.nlhd.feature_library.adapter.LibraryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val getPlaylistsUseCase: GetPlaylistsUseCase,
    private val observeProfileUseCase: ObserveProfileUseCase
) : ViewModel() {

    val profile: StateFlow<UserResponse?> = observeProfileUseCase()

    val pagingDataFlow: Flow<PagingData<LibraryItem.Playlist>> = getPlaylistsUseCase()
        .map { pagingData ->
            pagingData.map { playlist ->
                LibraryItem.Playlist(
                    id = playlist._id,
                    title = playlist.name,
                    owner = playlist.userId.username,
                    cover = playlist.coverImage
                )
            }.insertHeaderItem(
                item = LibraryItem.Playlist("liked_songs", "Liked Songs", "Nguyen Dang", null, true)
            )
        }
        .cachedIn(viewModelScope)
}
