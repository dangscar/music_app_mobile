package com.nlhd.domain.usecase

import androidx.paging.PagingData
import com.nlhd.domain.models.songs.ListeningHistoryItem
import com.nlhd.domain.repository.ListeningHistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetListeningHistoryUseCase @Inject constructor(
    private val repository: ListeningHistoryRepository
) {
    operator fun invoke(): Flow<PagingData<ListeningHistoryItem>> {
        return repository.getListeningHistory()
    }
}
