package com.nlhd.feature_search.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nlhd.feature_search.databinding.ItemCategoryBinding
import com.nlhd.feature_search.models.CategoryItem

class CategoryAdapter(
    private var items: List<CategoryItem>,
    private val onCategoryClick: (CategoryItem) -> Unit
) :
    RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvTitle.text = item.title
        holder.binding.clRoot.setBackgroundColor(item.color)
        holder.binding.ivImage.load(item.imageUrl)
        holder.binding.root.setOnClickListener {
            onCategoryClick(item)
        }
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<CategoryItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
