package com.nlhd.feature_listeninghistory

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import com.nlhd.domain.models.songs.ListeningHistoryItem
import com.nlhd.domain.usecase.GetListeningHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ListeningHistoryViewModel @Inject constructor(
    private val getListeningHistoryUseCase: GetListeningHistoryUseCase
) : ViewModel() {

    val historyFlow: Flow<PagingData<HistoryUiItem>> = getListeningHistoryUseCase()
        .map { pagingData ->
            pagingData.insertSeparators { before: ListeningHistoryItem?, after: ListeningHistoryItem? ->
                val beforeDate = before?.createdAt?.let { formatDate(it) }
                val afterDate = after?.createdAt?.let { formatDate(it) }

                when {
                    afterDate != null && beforeDate != afterDate -> {
                        HistoryUiItem.Header(afterDate)
                    }
                    else -> null
                }
            }.map { item ->
                when (item) {
                    is ListeningHistoryItem -> HistoryUiItem.SongItem(item.songId, item._id)
                    is HistoryUiItem.Header -> item
                    else -> throw IllegalStateException("Unknown type")
                }
            }
        }
        .cachedIn(viewModelScope)

    private fun formatDate(dateString: String): String {
        return try {
            // API date: 1970-01-01T00:20:00.000Z
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val date = sdf.parse(dateString) ?: return "Unknown Date"

            val today = Calendar.getInstance()
            val itemDate = Calendar.getInstance().apply { time = date }

            if (today.get(Calendar.YEAR) == itemDate.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == itemDate.get(Calendar.DAY_OF_YEAR)) {
                "Today"
            } else {
                val outputFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)
                outputFormat.format(date)
            }
        } catch (e: Exception) {
            "Unknown Date"
        }
    }
}
