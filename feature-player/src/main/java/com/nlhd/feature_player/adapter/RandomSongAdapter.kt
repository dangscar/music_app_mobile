package com.nlhd.feature_player.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.domain.models.songs.Song
import com.nlhd.feature_player.databinding.ItemExploreArtistBinding

class RandomSongAdapter(
    private var songs: List<Song>
): RecyclerView.Adapter<RandomSongAdapter.RandomSongViewHolder>() {

    fun updateSongs(newSongs: List<Song>) {
        songs = newSongs
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RandomSongViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemExploreArtistBinding.inflate(inflater, parent, false)
        return RandomSongViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: RandomSongViewHolder,
        position: Int
    ) {
        holder.binding.apply {
            tvExploreItemTitle.text = songs[position].title
            ivExploreCover.load(songs[position].coverImage)
        }
    }

    override fun getItemCount(): Int {
        return songs.size
    }

    inner class RandomSongViewHolder(val binding: ItemExploreArtistBinding) : RecyclerView.ViewHolder(binding.root)
}