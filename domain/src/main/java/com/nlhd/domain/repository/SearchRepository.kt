package com.nlhd.domain.repository

import androidx.paging.PagingData
import com.nlhd.domain.models.search.SearchItem
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    fun search(query: String): Flow<PagingData<SearchItem>>
}