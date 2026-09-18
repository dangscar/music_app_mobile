package com.nlhd.domain.repository

import com.nlhd.domain.models.suggestion.SuggestResponse

interface HomeRepository {
    suspend fun getHomeSuggestions(): Result<SuggestResponse>
}
