package com.nlhd.domain.usecase.playlists

import com.nlhd.domain.models.playlists.CreatePlaylistRequest
import com.nlhd.domain.models.playlists.CreatePlaylistResponse
import com.nlhd.domain.repository.PlaylistRepository
import javax.inject.Inject

class CreatePlaylistUseCase @Inject constructor(
    private val repository: PlaylistRepository
) {
    suspend operator fun invoke(request: CreatePlaylistRequest): Result<CreatePlaylistResponse> {
        return repository.createPlaylist(request)
    }
}
