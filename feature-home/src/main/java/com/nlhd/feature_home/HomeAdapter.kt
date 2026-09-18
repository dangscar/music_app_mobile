package com.nlhd.feature_home

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.feature_home.databinding.ItemHorizontalListBinding
import com.nlhd.feature_home.databinding.ItemSectionHeaderBinding
import com.nlhd.feature_home.databinding.ItemSongRowBinding
import com.nlhd.domain.models.HomeItem
import com.nlhd.domain.models.songs.Song

class HomeAdapter(
    private var items: List<HomeItem>,
    private val onSongClick: (Song) -> Unit,
    private val onItemClick: (String, HomeItem.ListType) -> Unit = { _, _ -> }
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    fun updateItems(newItems: List<HomeItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_HORIZONTAL_LIST = 1
        private const val TYPE_SONG_ROW = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is HomeItem.Header -> TYPE_HEADER
            is HomeItem.HorizontalList -> TYPE_HORIZONTAL_LIST
            is HomeItem.SongRow -> TYPE_SONG_ROW
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(ItemSectionHeaderBinding.inflate(inflater, parent, false))
            TYPE_HORIZONTAL_LIST -> HorizontalListViewHolder(ItemHorizontalListBinding.inflate(inflater, parent, false))
            TYPE_SONG_ROW -> SongViewHolder(ItemSongRowBinding.inflate(inflater, parent, false), onSongClick)
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is HomeItem.Header -> (holder as HeaderViewHolder).bind(item)
            is HomeItem.HorizontalList -> (holder as HorizontalListViewHolder).bind(item, onItemClick)
            is HomeItem.SongRow -> (holder as SongViewHolder).bind(item)
        }
    }

    override fun getItemCount(): Int = items.size

    class HeaderViewHolder(private val binding: ItemSectionHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(header: HomeItem.Header) {
            binding.tvTitle.text = header.title
            if (header.subtitle != null) {
                binding.tvSubtitle.text = header.subtitle
                binding.tvSubtitle.visibility = View.VISIBLE
            } else {
                binding.tvSubtitle.visibility = View.GONE
            }
        }
    }

    class HorizontalListViewHolder(private val binding: ItemHorizontalListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(horizontalList: HomeItem.HorizontalList, onItemClick: (String, HomeItem.ListType) -> Unit) {
            binding.rvHorizontal.apply {
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                // Adapter needs to be accessible, moving PlaylistAdapter too
                adapter = PlaylistAdapter(horizontalList.items, horizontalList.type, onItemClick)
            }
        }
    }

    class SongViewHolder(
        private val binding: ItemSongRowBinding,
        private val onSongClick: (Song) -> Unit
    ) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(songRow: HomeItem.SongRow) {
            val song = songRow.song
            binding.tvSongTitle.text = song.title
            binding.tvSongArtist.text = song.artistIds.joinToString(", ") { it.name }
            binding.ivSongCover.load(song.coverImage)
            binding.root.setOnClickListener {
                onSongClick(song)
            }
        }
    }
}
