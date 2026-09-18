package com.nlhd.feature_search.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.feature_search.databinding.ItemDiscoverBinding
import com.nlhd.feature_search.models.DiscoverItem

class DiscoverAdapter(private val items: List<DiscoverItem>) :
    RecyclerView.Adapter<DiscoverAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemDiscoverBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDiscoverBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvTag.text = item.tag
        holder.binding.ivCover.load(item.imageUrl)
    }

    override fun getItemCount() = items.size
}
