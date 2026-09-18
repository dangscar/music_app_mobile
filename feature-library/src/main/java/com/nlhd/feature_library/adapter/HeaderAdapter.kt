package com.nlhd.feature_library.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nlhd.feature_library.databinding.ItemLikedSongsAddBinding
import com.nlhd.feature_library.databinding.ItemLikedSongsHeaderBinding

class HeaderAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var songCount: Int = 0

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ADD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == 0) TYPE_HEADER else TYPE_ADD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(ItemLikedSongsHeaderBinding.inflate(inflater, parent, false))
            TYPE_ADD -> AddViewHolder(ItemLikedSongsAddBinding.inflate(inflater, parent, false))
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is HeaderViewHolder) {
            holder.bind(songCount)
        }
    }

    override fun getItemCount(): Int = 2

    fun updateSongCount(count: Int) {
        this.songCount = count
        notifyItemChanged(0)
    }

    class HeaderViewHolder(private val binding: ItemLikedSongsHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(count: Int) {
            binding.tvSongCount.text = "$count songs"
        }
    }

    class AddViewHolder(binding: ItemLikedSongsAddBinding) : RecyclerView.ViewHolder(binding.root)
}
