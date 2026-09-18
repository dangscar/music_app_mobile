package com.nlhd.feature_home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import coil.load
import com.nlhd.feature_home.databinding.ItemArtistCardBinding
import com.nlhd.feature_home.databinding.ItemPlaylistCardBinding
import com.nlhd.domain.models.HomeItem
import com.nlhd.domain.models.Playlist

class PlaylistAdapter(
    private val playlists: List<Playlist>,
    private val type: HomeItem.ListType = HomeItem.ListType.PLAYLIST,
    private val onItemClick: (String, HomeItem.ListType) -> Unit = { _, _ -> }
) : RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder>() {

    class PlaylistViewHolder(val binding: ViewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return type.ordinal
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaylistViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = if (viewType == HomeItem.ListType.ARTIST.ordinal) {
            ItemArtistCardBinding.inflate(inflater, parent, false)
        } else {
            ItemPlaylistCardBinding.inflate(inflater, parent, false)
        }
        return PlaylistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlaylistViewHolder, position: Int) {
        val playlist = playlists[position]
        val binding = holder.binding

        if (binding is ItemPlaylistCardBinding) {
            binding.tvPlaylistTitle.text = playlist.title
            binding.tvPlaylistSubtitle.text = playlist.description
            if (playlist.imageUrl != null) {
                binding.ivPlaylistCover.load(playlist.imageUrl)
            } else {
                playlist.coverRes?.let {
                    binding.ivPlaylistCover.setImageResource(it)
                }
            }
            binding.root.setOnClickListener {
                onItemClick(playlist.id, HomeItem.ListType.PLAYLIST)
            }
        } else if (binding is ItemArtistCardBinding) {
            binding.tvArtistName.text = playlist.title
            if (playlist.imageUrl != null) {
                binding.ivArtistAvatar.load(playlist.imageUrl)
            } else {
                playlist.coverRes?.let {
                    binding.ivArtistAvatar.setImageResource(it)
                }
            }
            binding.root.setOnClickListener {
                onItemClick(playlist.id, HomeItem.ListType.ARTIST)
            }
        }
    }

    override fun getItemCount(): Int = playlists.size
}
