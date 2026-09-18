package com.nlhd.domain.usecase.songs

import com.nlhd.domain.models.songs.ArtistDetail
import com.nlhd.domain.models.songs.ArtistDetailResponse
import com.nlhd.domain.repository.SongRepository
import javax.inject.Inject

class GetArtistDetailUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    suspend operator fun invoke(artistId: String): Result<ArtistDetailResponse> {
        return songRepository.getArtistDetail(artistId)
    }
}
