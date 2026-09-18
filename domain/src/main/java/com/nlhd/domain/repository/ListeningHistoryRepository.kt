package com.nlhd.domain.repository

import androidx.paging.PagingData
import com.nlhd.domain.models.songs.ListeningHistoryItem
import kotlinx.coroutines.flow.Flow

interface ListeningHistoryRepository {
    fun getListeningHistory(): Flow<PagingData<ListeningHistoryItem>>
}
