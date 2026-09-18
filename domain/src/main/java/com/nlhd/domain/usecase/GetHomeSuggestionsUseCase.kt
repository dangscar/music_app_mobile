package com.nlhd.domain.usecase

import com.nlhd.domain.models.suggestion.SuggestResponse
import com.nlhd.domain.repository.HomeRepository
import javax.inject.Inject

class GetHomeSuggestionsUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(): Result<SuggestResponse> {
        return repository.getHomeSuggestions()
    }
}
