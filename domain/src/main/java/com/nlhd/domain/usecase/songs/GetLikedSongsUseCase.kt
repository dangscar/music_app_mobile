package com.nlhd.domain.usecase.songs

import androidx.paging.PagingData
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.repository.SongRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLikedSongsUseCase @Inject constructor(
    private val songRepository: SongRepository
) {
    operator fun invoke(): Flow<PagingData<Song>> {
        return songRepository.getLikedSongs()
    }
}
