package com.nlhd.domain.usecase.playlists

import androidx.paging.PagingData
import com.nlhd.domain.models.playlists.Playlist
import com.nlhd.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPlaylistsUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    operator fun invoke(): Flow<PagingData<Playlist>> {
        return repository.getPlaylists()
    }
}
