package com.nlhd.feature_player.adapter

import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nlhd.feature_player.databinding.ItemLyricLineBinding
import com.nlhd.feature_player.utils.LyricLine

class LyricsAdapter(
    private var items: List<LyricLine> = emptyList(),
    private val onLineClick: (LyricLine) -> Unit
) : RecyclerView.Adapter<LyricsAdapter.LyricViewHolder>() {

    var activeIndex: Int = -1
        private set

    fun submitList(newItems: List<LyricLine>) {
        items = newItems
        activeIndex = -1
        notifyDataSetChanged()
    }

    fun setActiveIndex(newIndex: Int): Boolean {
        if (newIndex == activeIndex || newIndex !in items.indices) {
            return false
        }
        val oldIndex = activeIndex
        activeIndex = newIndex
        if (oldIndex in items.indices) {
            notifyItemChanged(oldIndex)
        }
        notifyItemChanged(activeIndex)
        return true
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LyricViewHolder {
        val binding = ItemLyricLineBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LyricViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LyricViewHolder, position: Int) {
        holder.bind(items[position], position == activeIndex)
    }

    override fun getItemCount(): Int = items.size

    inner class LyricViewHolder(
        private val binding: ItemLyricLineBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos in items.indices) {
                    onLineClick(items[pos])
                }
            }
        }

        fun bind(line: LyricLine, isActive: Boolean) {
            binding.tvLyricText.text = line.text
            if (isActive) {
                binding.tvLyricText.setTextColor(Color.WHITE)
                binding.tvLyricText.alpha = 1.0f
                binding.tvLyricText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            } else {
                binding.tvLyricText.setTextColor(Color.parseColor("#80FFFFFF"))
                binding.tvLyricText.alpha = 0.6f
                binding.tvLyricText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            }
        }
    }
}
