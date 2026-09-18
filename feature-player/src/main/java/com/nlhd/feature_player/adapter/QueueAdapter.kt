package com.nlhd.feature_player.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.domain.models.songs.Song
import com.nlhd.feature_player.databinding.ItemQueueSongBinding

class QueueAdapter(
    private val onSongClick: (Int) -> Unit
) : ListAdapter<Song, QueueAdapter.QueueViewHolder>(SongDiffCallback()) {

    private var currentSongId: String? = null

    fun setCurrentSongId(id: String?) {
        currentSongId = id
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QueueViewHolder {
        val binding = ItemQueueSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QueueViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QueueViewHolder, position: Int) {
        val song = getItem(position)
        holder.bind(song, position)
    }

    inner class QueueViewHolder(private val binding: ItemQueueSongBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(song: Song, position: Int) {
            binding.apply {
                tvTitle.text = song.title
                tvArtist.text = song.artistIds.joinToString(", ") { it.name }
                ivCover.load(song.coverImage)
                
                val isCurrent = song._id == currentSongId
                ivPlaying.visibility = if (isCurrent) View.VISIBLE else View.GONE
                tvTitle.setTextColor(if (isCurrent) Color.parseColor("#1DB954") else Color.WHITE)

                root.setOnClickListener { onSongClick(position) }
            }
        }
    }

    class SongDiffCallback : DiffUtil.ItemCallback<Song>() {
        override fun areItemsTheSame(oldItem: Song, newItem: Song): Boolean {
            return oldItem._id == newItem._id
        }

        override fun areContentsTheSame(oldItem: Song, newItem: Song): Boolean {
            return oldItem == newItem
        }
    }
}