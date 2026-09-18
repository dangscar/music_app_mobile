package com.nlhd.domain.usecase.songs

import com.nlhd.domain.models.songs.SongRandomResponse
import com.nlhd.domain.repository.SongRepository
import javax.inject.Inject

class GetRandomSongUseCase @Inject constructor(
    private val repository: SongRepository
) {
    suspend operator fun invoke(): Result<SongRandomResponse> {
        return repository.getRandomSong()
    }

}