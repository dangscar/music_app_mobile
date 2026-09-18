package com.nlhd.feature_search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.nlhd.domain.usecase.searchs.SearchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SearchResultViewModel @Inject constructor(
    private val searchUseCase: SearchUseCase
): ViewModel() {

    fun search(query: String) = searchUseCase(query).cachedIn(viewModelScope)
}