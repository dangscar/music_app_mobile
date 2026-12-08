package com.nlhd.feature_search.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.domain.models.search.AlbumSearchItem
import com.nlhd.domain.models.search.ArtistSearchItem
import com.nlhd.domain.models.search.SearchItem
import com.nlhd.domain.models.search.SongSearchItem
import com.nlhd.domain.models.songs.AlbumId
import com.nlhd.domain.models.songs.Song
import com.nlhd.feature_search.databinding.ItemSearchAlbumBinding
import com.nlhd.feature_search.databinding.ItemSearchArtistBinding
import com.nlhd.feature_search.databinding.ItemSearchSongBinding

class SearchResultAdapter(
    private var onSongClick: (Song) -> Unit,
    private var onArtistClick: (String) -> Unit,
    private var onAlbumClick: (String) -> Unit = {}
): PagingDataAdapter<SearchItem, RecyclerView.ViewHolder>(
    SearchItemDiffCallback()
) {
    companion object {
        private const val VIEW_TYPE_SONG = 1
        private const val VIEW_TYPE_ALBUM = 2
        private const val VIEW_TYPE_ARTIST = 3
    }

    override fun getItemViewType(position: Int): Int {
        return when (val item = getItem(position)) {
            is SongSearchItem -> VIEW_TYPE_SONG
            is AlbumSearchItem -> VIEW_TYPE_ALBUM
            is ArtistSearchItem -> VIEW_TYPE_ARTIST
            null -> VIEW_TYPE_SONG // Default or handle placeholder
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_SONG -> {
                val binding = ItemSearchSongBinding.inflate(inflater, parent, false)
                SongViewHolder(binding)
            }
            VIEW_TYPE_ALBUM -> {
                val binding = ItemSearchAlbumBinding.inflate(inflater, parent, false)
                AlbumViewHolder(binding)
            }
            VIEW_TYPE_ARTIST -> {
                val binding = ItemSearchArtistBinding.inflate(inflater, parent, false)
                ArtistViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val item = getItem(position)
        when (holder) {
            is SongViewHolder -> item?.let { holder.bind(it as SongSearchItem, onSongClick) }
            is AlbumViewHolder -> item?.let { holder.bind(it as AlbumSearchItem, onAlbumClick) }
            is ArtistViewHolder -> item?.let { holder.bind(it as ArtistSearchItem, onArtistClick) }
        }
    }

    class SongViewHolder(private val binding: ItemSearchSongBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(songSearchItem: SongSearchItem, onSongClick: (Song) -> Unit) {
            binding.tvSongTitle.text = songSearchItem.title
            binding.tvSongArtist.text = songSearchItem.artistIds.joinToString(", ") { it.name }
            binding.ivSongCover.load(songSearchItem.coverImage)
            val song = Song(
                __v = 0,
                _id = songSearchItem._id,
                title = songSearchItem.title,
                artistIds = songSearchItem.artistIds,
                coverImage = songSearchItem.coverImage,
                duration = songSearchItem.duration,
                albumId = songSearchItem.albumId ?: AlbumId("", "", ""),
                audioUrl = songSearchItem.audioUrl,
                genre = "Đây là tìm kiếm",
                lyrics = "Chưa có lời bài hát",
                plays = 5,
                createdAt = songSearchItem.createdAt,
                updatedAt = songSearchItem.updatedAt,
                videoUrl = songSearchItem.videoUrl,
                isFavorite = songSearchItem.isFavorite,
                backgroundColor = songSearchItem.backgroundColor,
                subtitleUrl = songSearchItem.subtitleUrl
            )
            binding.root.setOnClickListener {
                Log.d("AAA", "bind: $song")
                onSongClick(song)
            }
        }
    }

    class AlbumViewHolder(private val binding: ItemSearchAlbumBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(albumSearchItem: AlbumSearchItem, onAlbumClick: (String) -> Unit) {
            binding.tvPlaylistTitle.text = albumSearchItem.title
            binding.tvPlaylistSubtitle.text = albumSearchItem.subtitle
            binding.ivPlaylistCover.load(albumSearchItem.coverImage)
            binding.root.setOnClickListener {
                onAlbumClick(albumSearchItem._id)
            }
        }
    }

    class ArtistViewHolder(private val binding: ItemSearchArtistBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(artistSearchItem: ArtistSearchItem, onArtistClick: (String) -> Unit) {
            binding.tvArtistName.text = artistSearchItem.name
            binding.ivArtistAvatar.load(artistSearchItem.avatar)
            binding.root.setOnClickListener {
                onArtistClick(artistSearchItem._id)
            }
        }
    }

    class SearchItemDiffCallback: DiffUtil.ItemCallback<SearchItem>() {
        override fun areItemsTheSame(
            oldItem: SearchItem,
            newItem: SearchItem
        ): Boolean {
            return oldItem._id == newItem._id && oldItem.type == newItem.type
        }

        override fun areContentsTheSame(
            oldItem: SearchItem,
            newItem: SearchItem
        ): Boolean {
            return oldItem == newItem
        }

    }
}