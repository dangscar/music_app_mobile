package com.nlhd.feature_listeninghistory

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.domain.models.songs.Song
import com.nlhd.feature_listeninghistory.databinding.ItemHistoryHeaderBinding
import com.nlhd.feature_listeninghistory.databinding.ItemHistorySongBinding

sealed class HistoryUiItem {
    data class Header(val date: String) : HistoryUiItem()
    data class SongItem(val song: Song, val id: String) : HistoryUiItem()
}

class ListeningHistoryAdapter(
    private val onSongClick: (Song) -> Unit
) : PagingDataAdapter<HistoryUiItem, RecyclerView.ViewHolder>(DiffCallback) {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_SONG = 1

        private val DiffCallback = object : DiffUtil.ItemCallback<HistoryUiItem>() {
            override fun areItemsTheSame(oldItem: HistoryUiItem, newItem: HistoryUiItem): Boolean {
                return when {
                    oldItem is HistoryUiItem.Header && newItem is HistoryUiItem.Header -> 
                        oldItem.date == newItem.date
                    oldItem is HistoryUiItem.SongItem && newItem is HistoryUiItem.SongItem -> 
                        oldItem.id == newItem.id
                    else -> false
                }
            }

            override fun areContentsTheSame(oldItem: HistoryUiItem, newItem: HistoryUiItem): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is HistoryUiItem.Header -> TYPE_HEADER
            is HistoryUiItem.SongItem -> TYPE_SONG
            null -> TYPE_SONG // Should not happen with enablePlaceholders = false
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_HEADER -> {
                HeaderViewHolder(
                    ItemHistoryHeaderBinding.inflate(
                        LayoutInflater.from(parent.context), parent, false
                    )
                )
            }
            else -> {
                SongViewHolder(
                    ItemHistorySongBinding.inflate(
                        LayoutInflater.from(parent.context), parent, false
                    )
                )
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position) ?: return
        when (holder) {
            is HeaderViewHolder -> holder.bind(item as HistoryUiItem.Header)
            is SongViewHolder -> holder.bind(item as HistoryUiItem.SongItem)
        }
    }

    class HeaderViewHolder(private val binding: ItemHistoryHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(header: HistoryUiItem.Header) {
            binding.tvHeaderTitle.text = header.date
        }
    }

    inner class SongViewHolder(private val binding: ItemHistorySongBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(songItem: HistoryUiItem.SongItem) {
            val song = songItem.song
            binding.tvSongTitle.text = song.title
            binding.tvSongSubtitle.text = song.artistIds.joinToString(", ") { it.name }
            binding.ivSongCover.load(song.coverImage) {
                placeholder(R.drawable.ic_logo_placeholder)
                error(R.drawable.ic_logo_placeholder)
            }
            binding.root.setOnClickListener { onSongClick(song) }
        }
    }
}
