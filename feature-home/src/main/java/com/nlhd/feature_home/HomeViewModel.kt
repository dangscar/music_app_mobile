package com.nlhd.feature_home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.nlhd.domain.models.auth.UserResponse
import com.nlhd.domain.models.discover.DiscoverSection
import com.nlhd.domain.models.suggestion.SuggestResponse
import com.nlhd.domain.usecase.GetHomeDiscoverUseCase
import com.nlhd.domain.usecase.GetHomeSuggestionsUseCase
import com.nlhd.domain.usecase.ObserveProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeSuggestionsUseCase: GetHomeSuggestionsUseCase,
    private val getHomeDiscoverUseCase: GetHomeDiscoverUseCase,
    private val observeProfileUseCase: ObserveProfileUseCase
) : ViewModel() {

    val profile: StateFlow<UserResponse?> = observeProfileUseCase()

    private val _suggestions = MutableStateFlow<Result<SuggestResponse>?>(null)
    val suggestions: StateFlow<Result<SuggestResponse>?> = _suggestions.asStateFlow()

    private val _isLoadingSuggestions = MutableStateFlow(false)
    val isLoadingSuggestions: StateFlow<Boolean> = _isLoadingSuggestions.asStateFlow()

    val discoverPagingData: Flow<PagingData<DiscoverSection>> =
        getHomeDiscoverUseCase().cachedIn(viewModelScope)

    init {
        fetchSuggestions()
    }

    fun fetchSuggestions() {
        viewModelScope.launch {
            _isLoadingSuggestions.value = true
            _suggestions.value = getHomeSuggestionsUseCase()
            _isLoadingSuggestions.value = false
        }
    }
}
