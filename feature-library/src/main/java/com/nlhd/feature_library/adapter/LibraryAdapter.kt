package com.nlhd.feature_library.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.feature_library.R
import com.nlhd.feature_library.databinding.ItemLibraryPlaylistBinding

class LibraryAdapter(
    private val onItemClick: (LibraryItem.Playlist) -> Unit
) : PagingDataAdapter<LibraryItem.Playlist, LibraryAdapter.PlaylistViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaylistViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return PlaylistViewHolder(ItemLibraryPlaylistBinding.inflate(inflater, parent, false), onItemClick)
    }

    override fun onBindViewHolder(holder: PlaylistViewHolder, position: Int) {
        val item = getItem(position)
        if (item != null) {
            holder.bind(item)
        }
    }

    class PlaylistViewHolder(
        private val binding: ItemLibraryPlaylistBinding,
        private val onItemClick: (LibraryItem.Playlist) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LibraryItem.Playlist) {
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = "Playlist • ${item.owner}"
            if (item.isLikedSongs) {
                binding.ivCover.setImageResource(R.drawable.ic_heart_filled)
                binding.ivCover.setBackgroundResource(R.drawable.bg_gradient_liked)
                binding.ivCover.setPadding(30, 30, 30, 30)
            } else {
                Log.d("AAA", item.cover.toString())
                binding.ivCover.load(item.cover)
                binding.ivCover.setPadding(0, 0, 0, 0)
            }
            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<LibraryItem.Playlist>() {
            override fun areItemsTheSame(oldItem: LibraryItem.Playlist, newItem: LibraryItem.Playlist): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: LibraryItem.Playlist, newItem: LibraryItem.Playlist): Boolean {
                return oldItem == newItem
            }
        }
    }
}
