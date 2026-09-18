package com.nlhd.domain.usecase

import androidx.paging.PagingData
import com.nlhd.domain.repository.SongRepository
import com.nlhd.domain.models.songs.Song
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSongsUseCase @Inject constructor(
    private val repository: SongRepository
) {
    operator fun invoke(): Flow<PagingData<Song>> {
        return repository.getSongs()
    }
}
