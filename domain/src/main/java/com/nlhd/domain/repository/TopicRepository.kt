package com.nlhd.domain.repository

import com.nlhd.domain.models.topic.TopicResponse

interface TopicRepository {
    suspend fun getTopics(): Result<TopicResponse>
}
