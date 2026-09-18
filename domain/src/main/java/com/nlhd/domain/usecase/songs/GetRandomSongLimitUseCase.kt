package com.nlhd.domain.usecase.songs

import com.nlhd.domain.models.songs.SongRandomResponse
import com.nlhd.domain.repository.SongRepository
import javax.inject.Inject

class GetRandomSongLimitUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    suspend operator fun invoke(limit: Int): Result<SongRandomResponse> = songRepository.getRandomSong(limit)
}