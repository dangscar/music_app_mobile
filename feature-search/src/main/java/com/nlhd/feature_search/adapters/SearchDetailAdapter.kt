package com.nlhd.feature_search.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.feature_search.R
import com.nlhd.feature_search.databinding.ItemSearchResultBinding
import com.nlhd.feature_search.databinding.ItemSearchSuggestionBinding
import com.nlhd.feature_search.models.SearchResultItem

class SearchDetailAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items: List<SearchResultItem> = emptyList()

    companion object {
        private const val TYPE_SUGGESTION = 0
        private const val TYPE_MEDIA = 1
    }

    fun updateItems(newItems: List<SearchResultItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is SearchResultItem.Suggestion -> TYPE_SUGGESTION
            is SearchResultItem.Media -> TYPE_MEDIA
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_SUGGESTION -> SuggestionViewHolder(ItemSearchSuggestionBinding.inflate(inflater, parent, false))
            TYPE_MEDIA -> MediaViewHolder(ItemSearchResultBinding.inflate(inflater, parent, false))
            else -> throw IllegalArgumentException("Unknown view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        when (holder) {
            is SuggestionViewHolder -> holder.bind(item as SearchResultItem.Suggestion)
            is MediaViewHolder -> holder.bind(item as SearchResultItem.Media)
        }
    }

    override fun getItemCount(): Int = items.size

    class SuggestionViewHolder(private val binding: ItemSearchSuggestionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SearchResultItem.Suggestion) {
            binding.tvSuggestion.text = item.text
            binding.ivTypeIcon.setImageResource(if (item.isHistory) R.drawable.ic_history else R.drawable.ic_search)
        }
    }

    class MediaViewHolder(private val binding: ItemSearchResultBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SearchResultItem.Media) {
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = "${item.type} • ${item.subtitle}"
            binding.ivThumbnail.load(item.imageUrl) {
                placeholder(R.drawable.ic_logo_placeholder)
            }
        }
    }
}
