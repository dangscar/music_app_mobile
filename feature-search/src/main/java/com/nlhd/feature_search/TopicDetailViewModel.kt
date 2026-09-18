package com.nlhd.feature_search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.usecase.songs.GetSongsByTopicUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class TopicDetailViewModel @Inject constructor(
    private val getSongsByTopicUseCase: GetSongsByTopicUseCase
) : ViewModel() {

    fun getSongsByTopic(topicId: String): Flow<PagingData<Song>> {
        return getSongsByTopicUseCase(topicId).cachedIn(viewModelScope)
    }
}
