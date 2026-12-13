package com.dapurnusantara.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.databinding.ItemRecipeBinding
import com.dapurnusantara.ui.loadRecipeImage

class RecipeAdapter(
    private val onClick: (RecipeCard) -> Unit,
    private val onRemove: ((RecipeCard) -> Unit)? = null
) : ListAdapter<RecipeCard, RecipeAdapter.RecipeViewHolder>(DIFF) {

    inner class RecipeViewHolder(
        private val binding: ItemRecipeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RecipeCard) {
            binding.name.text = item.nama
            binding.category.text = item.kategori.orEmpty()
            binding.image.loadRecipeImage(item.imageUrl, item.imageLocal)
            binding.favoriteIcon.isVisible = item.isFavorite
            binding.removeButton.isVisible = onRemove != null
            binding.removeButton.setOnClickListener { onRemove?.invoke(item) }
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<RecipeCard>() {
            override fun areItemsTheSame(oldItem: RecipeCard, newItem: RecipeCard): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: RecipeCard, newItem: RecipeCard): Boolean =
                oldItem == newItem
        }
    }
}
