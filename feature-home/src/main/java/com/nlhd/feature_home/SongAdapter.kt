package com.nlhd.feature_home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.domain.models.songs.Song
import com.nlhd.feature_home.databinding.ItemFeaturedPlaylistBinding
import com.nlhd.feature_home.databinding.ItemSectionHeaderBinding
import com.nlhd.feature_home.databinding.ItemSongPartBinding
import kotlin.random.Random

sealed class SongItem {
    data class Header(val title: String, val subtitle: String?): SongItem()
    data class SongBody(val song: Song): SongItem()
    data class SongPlayback(val song: Song): SongItem()
}

class SongAdapter(
    private val songItems: List<SongItem>,
    private val onSongClick: (Song) -> Unit
): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_SONG = 1
        const val TYPE_SONG_PLAYBACK = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (songItems[position]) {
            is SongItem.Header -> TYPE_HEADER
            is SongItem.SongBody -> TYPE_SONG
            else -> { TYPE_SONG_PLAYBACK }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        when (viewType) {
            TYPE_HEADER -> {
                val binding = ItemSectionHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return HeaderViewHolder(binding)
            }
            TYPE_SONG -> {
                val binding = ItemSongPartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return SongViewHolder(binding)
            }
            TYPE_SONG_PLAYBACK -> {
                val binding = ItemFeaturedPlaylistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return SongPlaybackViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        when (val item = songItems[position]) {
            is SongItem.Header -> (holder as HeaderViewHolder).bind(item.title)
            is SongItem.SongBody -> (holder as SongViewHolder).bind(item.song, onSongClick)
            is SongItem.SongPlayback -> (holder as SongPlaybackViewHolder).bind(item.song, onSongClick)
        }
    }


    override fun getItemCount(): Int {
        return songItems.size
    }

    class SongPlaybackViewHolder(private val binding: ItemFeaturedPlaylistBinding): RecyclerView.ViewHolder(binding.root) {
        private val spotifyColors = listOf(
            "#1E3264", // Dark Blue
            "#E8115B", // Pink/Red
            "#BC5939", // Orange/Brown
            "#8C1932", // Dark Red/Purple
            "#477D95", // Steel Blue
            "#503750", // Dark Purple
            "#006450", // Dark Green
            "#7D4B32", // Brown
            "#AF2896"  // Magenta
        )

        fun bind(song: Song, onSongClick: (Song) -> Unit) {
            binding.tvTitle.text = song.title
            binding.tvOwner.text = song.artistIds.joinToString(", ") { it.name }
            binding.ivCover.load(song.coverImage)
            binding.root.setOnClickListener { onSongClick(song) }

            // Set random but consistent background color based on song ID
            val colorIndex = Math.abs(song._id.hashCode()) % spotifyColors.size
            binding.root.setCardBackgroundColor(Color.parseColor(spotifyColors[colorIndex]))
        }
    }

    class SongViewHolder(private val binding: ItemSongPartBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(song: Song, onSongClick: (Song) -> Unit) {
            binding.tvSongTitle.text = song.title
            binding.ivSongCover.load(song.coverImage)
            binding.root.setOnClickListener { onSongClick(song) }
        }
    }

    class HeaderViewHolder(private val binding: ItemSectionHeaderBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(title: String) {
            binding.tvSubtitle.visibility = View.GONE
            binding.tvTitle.text = title
        }
    }
}