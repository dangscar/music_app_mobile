package com.nlhd.feature_library.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.domain.models.songs.Song
import com.nlhd.feature_library.databinding.ItemLikedSongRowBinding

class LikedSongsAdapter(
    private val onSongClick: (Song) -> Unit
) : PagingDataAdapter<Song, LikedSongsAdapter.SongViewHolder>(ItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return SongViewHolder(ItemLikedSongRowBinding.inflate(inflater, parent, false), onSongClick)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    class SongViewHolder(
        private val binding: ItemLikedSongRowBinding,
        private val onSongClick: (Song) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(song: Song) {
            binding.tvSongTitle.text = song.title
            binding.tvSongArtist.text = song.artistIds.joinToString(", ") { it.name }
            binding.ivSongCover.load(song.coverImage)
            binding.root.setOnClickListener {
                Log.d("AAA", "Click favorite: ${song.isFavorite}")
                onSongClick(song)
            }
        }
    }

    class ItemDiffCallback : DiffUtil.ItemCallback<Song>() {
        override fun areItemsTheSame(oldItem: Song, newItem: Song): Boolean {
            return oldItem._id == newItem._id
        }

        override fun areContentsTheSame(oldItem: Song, newItem: Song): Boolean {
            return oldItem == newItem
        }
    }
}
