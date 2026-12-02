package com.nlhd.domain.repository

import androidx.paging.PagingData
import com.nlhd.domain.models.discover.DiscoverSection
import com.nlhd.domain.models.suggestion.SuggestResponse
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    suspend fun getHomeSuggestions(): Result<SuggestResponse>
    fun getHomeDiscover(): Flow<PagingData<DiscoverSection>>
}
