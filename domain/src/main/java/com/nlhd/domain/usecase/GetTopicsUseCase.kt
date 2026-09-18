package com.nlhd.domain.usecase

import com.nlhd.domain.models.topic.TopicResponse
import com.nlhd.domain.repository.TopicRepository
import javax.inject.Inject

class GetTopicsUseCase @Inject constructor(
    private val repository: TopicRepository
) {
    suspend operator fun invoke(): Result<TopicResponse> {
        return repository.getTopics()
    }
}
