package com.nlhd.feature_search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.nlhd.domain.models.search.SearchItem
import com.nlhd.domain.models.topic.TopicResponse
import com.nlhd.domain.usecase.GetTopicsUseCase
import com.nlhd.domain.usecase.searchs.SearchUseCase
import com.nlhd.feature_search.models.SearchResultItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val getTopicsUseCase: GetTopicsUseCase
) : ViewModel() {

    private val _topics = MutableStateFlow<Result<TopicResponse>?>(null)
    val topics: StateFlow<Result<TopicResponse>?> = _topics.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    val searchResults: StateFlow<List<SearchResultItem>> = _searchResults.asStateFlow()

    init {
        fetchTopics()
    }


    fun fetchTopics() {
        viewModelScope.launch {
            _isLoading.value = true
            _topics.value = getTopicsUseCase()
            _isLoading.value = false
        }
    }

    fun onSearchQueryChanged(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        // Mock search logic
        val mockResults = mutableListOf<SearchResultItem>()
        mockResults.add(SearchResultItem.Suggestion(query, true))
        mockResults.add(SearchResultItem.Suggestion("$query 2026"))
        mockResults.add(SearchResultItem.Suggestion("$query aura"))
        
        mockResults.add(SearchResultItem.Media("1", query, "Playlist • Spotify", "https://picsum.photos/seed/p1/200/200", "Playlist"))
        mockResults.add(SearchResultItem.Media("2", "MONTAGEM REBOLA", "Song • ATLX, DJ FKU", "https://picsum.photos/seed/p2/200/200", "Song"))
        
        _searchResults.value = mockResults
    }
}
