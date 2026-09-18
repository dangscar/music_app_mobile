package com.nlhd.feature_home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.domain.models.songs.Song
import com.nlhd.feature_home.databinding.ItemPopularSongBinding
import java.text.NumberFormat
import java.util.*

class PopularSongsAdapter(
    private var songs: List<Song>,
    private val onSongClick: (Song) -> Unit
) : RecyclerView.Adapter<PopularSongsAdapter.ViewHolder>() {

    fun updateSongs(newSongs: List<Song>) {
        songs = newSongs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPopularSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(songs[position], position + 1)
    }

    override fun getItemCount(): Int = songs.size

    inner class ViewHolder(private val binding: ItemPopularSongBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(song: Song, rank: Int) {
            binding.tvRank.text = rank.toString()
            binding.tvSongTitle.text = song.title
            binding.ivSongCover.load(song.coverImage)
            
            // Format plays count: 331,675,884
            val plays = song.plays.toLong()
            binding.tvPlays.text = NumberFormat.getNumberInstance(Locale.US).format(plays)

            binding.root.setOnClickListener {
                onSongClick(song)
            }
        }
    }
}
