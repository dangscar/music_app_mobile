package com.nlhd.feature_home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nlhd.domain.models.HomeItem
import com.nlhd.domain.models.Playlist
import com.nlhd.domain.models.discover.DiscoverSection
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.models.suggestion.Album
import com.nlhd.domain.models.suggestion.Artist
import com.nlhd.feature_home.databinding.ItemDiscoverSectionBinding
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement

class DiscoverPagingAdapter(
    private val onSongClick: (Song) -> Unit,
    private val onItemClick: (String, HomeItem.ListType) -> Unit = { _, _ -> }
) : PagingDataAdapter<DiscoverSection, DiscoverPagingAdapter.SectionViewHolder>(DiffCallback) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SectionViewHolder {
        val binding = ItemDiscoverSectionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SectionViewHolder(binding, onSongClick, onItemClick, json)
    }

    override fun onBindViewHolder(holder: SectionViewHolder, position: Int) {
        val section = getItem(position)
        if (section != null) {
            holder.bind(section)
        }
    }

    class SectionViewHolder(
        private val binding: ItemDiscoverSectionBinding,
        private val onSongClick: (Song) -> Unit,
        private val onItemClick: (String, HomeItem.ListType) -> Unit,
        private val json: Json
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(section: DiscoverSection) {
            binding.tvSectionTitle.text = section.title

            when (section.type) {
                "artists" -> {
                    val artists = section.items.mapNotNull { element ->
                        try { json.decodeFromJsonElement<Artist>(element) } catch (e: Exception) { null }
                    }
                    val playlists = artists.map { artist ->
                        Playlist(
                            id = artist._id,
                            title = artist.name,
                            description = "Artist",
                            imageUrl = artist.avatar
                        )
                    }
                    binding.rvSectionContent.layoutManager =
                        LinearLayoutManager(itemView.context, LinearLayoutManager.HORIZONTAL, false)
                    binding.rvSectionContent.adapter =
                        PlaylistAdapter(playlists, HomeItem.ListType.ARTIST, onItemClick)
                }
                "albums" -> {
                    val albums = section.items.mapNotNull { element ->
                        try { json.decodeFromJsonElement<Album>(element) } catch (e: Exception) { null }
                    }
                    val playlists = albums.map { album ->
                        Playlist(
                            id = album._id,
                            title = album.title,
                            description = "Album • ${album.artistId.name}",
                            imageUrl = album.coverImage
                        )
                    }
                    binding.rvSectionContent.layoutManager =
                        LinearLayoutManager(itemView.context, LinearLayoutManager.HORIZONTAL, false)
                    binding.rvSectionContent.adapter =
                        PlaylistAdapter(playlists, HomeItem.ListType.PLAYLIST, onItemClick)
                }
                "songs" -> {
                    val songs = section.items.mapNotNull { element ->
                        try { json.decodeFromJsonElement<Song>(element) } catch (e: Exception) { null }
                    }
                    binding.rvSectionContent.layoutManager =
                        LinearLayoutManager(itemView.context, LinearLayoutManager.VERTICAL, false)
                    binding.rvSectionContent.adapter =
                        DiscoverSongAdapter(songs, onSongClick)
                }
            }
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<DiscoverSection>() {
        override fun areItemsTheSame(oldItem: DiscoverSection, newItem: DiscoverSection): Boolean =
            oldItem.title == newItem.title && oldItem.type == newItem.type

        override fun areContentsTheSame(oldItem: DiscoverSection, newItem: DiscoverSection): Boolean =
            oldItem == newItem
    }
}
