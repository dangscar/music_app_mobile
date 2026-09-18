package com.nlhd.feature_home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.domain.models.songs.Song
import com.nlhd.feature_home.databinding.ItemAlbumSongBinding

class AlbumSongsAdapter(
    private var songs: List<Song>,
    private val onSongClick: (Song) -> Unit
) : RecyclerView.Adapter<AlbumSongsAdapter.ViewHolder>() {

    fun updateSongs(newSongs: List<Song>) {
        songs = newSongs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAlbumSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(songs[position])
    }

    override fun getItemCount(): Int = songs.size

    inner class ViewHolder(private val binding: ItemAlbumSongBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(song: Song) {
            binding.tvSongTitle.text = song.title
            binding.tvSongArtist.text = song.artistIds.joinToString(", ") { it.name }
            binding.ivSongCover.load(song.coverImage)

            binding.root.setOnClickListener {
                onSongClick(song)
            }
        }
    }
}
