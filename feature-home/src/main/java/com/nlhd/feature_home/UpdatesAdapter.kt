package com.nlhd.feature_home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nlhd.feature_home.databinding.ItemUpdateBinding

data class UpdateItem(
    val id: String,
    val title: String,
    val date: String,
    val iconResId: Int? = null
)

class UpdatesAdapter(
    private val items: List<UpdateItem>,
    private val onMoreClick: (UpdateItem) -> Unit
) : RecyclerView.Adapter<UpdatesAdapter.UpdateViewHolder>() {

    inner class UpdateViewHolder(val binding: ItemUpdateBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UpdateViewHolder {
        val binding = ItemUpdateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UpdateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UpdateViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            tvUpdateTitle.text = item.title
            tvUpdateDate.text = item.date
            ivMore.setOnClickListener { onMoreClick(item) }
            
            item.iconResId?.let {
                ivUpdateIcon.setImageResource(it)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
