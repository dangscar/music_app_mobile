package com.nlhd.feature_library.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nlhd.feature_library.databinding.ItemLibraryActionBinding

class StaticLibraryAdapter(private val actions: List<LibraryItem.Action>) : RecyclerView.Adapter<StaticLibraryAdapter.ActionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActionViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ActionViewHolder(ItemLibraryActionBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ActionViewHolder, position: Int) {
        holder.bind(actions[position])
    }

    override fun getItemCount(): Int = actions.size

    class ActionViewHolder(private val binding: ItemLibraryActionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LibraryItem.Action) {
            binding.tvLabel.text = item.label
            binding.ivIcon.setImageResource(item.iconRes)
            if (item.isCircle) {
                binding.ivIconBackground.shapeAppearanceModel = binding.ivIconBackground.shapeAppearanceModel.toBuilder()
                    .setAllCornerSizes(50f)
                    .build()
            } else {
                binding.ivIconBackground.shapeAppearanceModel = binding.ivIconBackground.shapeAppearanceModel.toBuilder()
                    .setAllCornerSizes(8f) 
                    .build()
            }
        }
    }
}
