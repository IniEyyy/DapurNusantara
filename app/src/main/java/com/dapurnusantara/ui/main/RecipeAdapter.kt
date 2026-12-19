package com.dapurnusantara.ui.main

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.databinding.ItemRecipeBinding
import com.dapurnusantara.ui.loadRecipeImage

class RecipeAdapter(
    private val onClick: (RecipeCard) -> Unit,
    private val onToggleFavorite: (RecipeCard) -> Unit
) : ListAdapter<RecipeCard, RecipeAdapter.RecipeViewHolder>(DIFF) {

    inner class RecipeViewHolder(
        private val binding: ItemRecipeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RecipeCard) {
            val context = binding.root.context
            binding.name.text = item.nama
            binding.category.text = item.kategori.orEmpty()
            binding.image.loadRecipeImage(item.imageUrl, item.imageLocal)

            val heartColor = ContextCompat.getColor(
                context,
                if (item.isFavorite) R.color.cabai else R.color.ink
            )
            binding.favoriteButton.setImageResource(
                if (item.isFavorite) R.drawable.ic_heart else R.drawable.ic_heart_outline
            )
            binding.favoriteButton.imageTintList = ColorStateList.valueOf(heartColor)
            binding.favoriteButton.contentDescription = context.getString(
                if (item.isFavorite) R.string.remove_favorite else R.string.add_favorite
            )
            binding.favoriteButton.setOnClickListener { onToggleFavorite(item) }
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
