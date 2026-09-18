package com.nlhd.domain.usecase.songs

import com.nlhd.domain.models.songs.AlbumDetailResponse
import com.nlhd.domain.repository.SongRepository
import javax.inject.Inject

class GetAlbumDetailUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    suspend operator fun invoke(albumId: String): Result<AlbumDetailResponse> {
        return songRepository.getAlbumDetail(albumId)
    }
}
