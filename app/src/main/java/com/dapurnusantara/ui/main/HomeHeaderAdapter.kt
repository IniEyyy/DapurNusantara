package com.dapurnusantara.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.TextViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.databinding.ItemHomeHeaderBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.loadRecipeImage
import java.util.Calendar

class HomeHeaderAdapter(
    private val onSearch: () -> Unit,
    private val onSeeAll: () -> Unit,
    private val onRandom: () -> Unit,
    private val onAddRecipe: () -> Unit,
    private val onCategory: (String) -> Unit,
    private val onOpenRecipe: (String) -> Unit
) : RecyclerView.Adapter<HomeHeaderAdapter.HeaderViewHolder>() {

    private var state: UiState<List<RecipeCard>> = UiState.Loading

    fun submit(state: UiState<List<RecipeCard>>) {
        this.state = state
        notifyItemChanged(0)
    }

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeaderViewHolder {
        val binding = ItemHomeHeaderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HeaderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HeaderViewHolder, position: Int) {
        holder.bind(state)
    }

    inner class HeaderViewHolder(
        private val binding: ItemHomeHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.homeSearchButton.setOnClickListener { onSearch() }
            binding.homeSeeAll.setOnClickListener { onSeeAll() }
            binding.randomButton.setOnClickListener { onRandom() }
            binding.addRecipeButton.setOnClickListener { onAddRecipe() }
        }

        fun bind(state: UiState<List<RecipeCard>>) {
            val context = binding.root.context
            binding.stampOverlay.text = context.getString(R.string.home_featured_label)
            binding.homeProgress.isVisible = state is UiState.Loading
            val items = (state as? UiState.Success)?.data.orEmpty()
            binding.homeEmpty.isVisible = state is UiState.Empty || state is UiState.Error
            binding.homeEmpty.text = when (state) {
                is UiState.Error -> state.message
                else -> context.getString(R.string.empty_recipes)
            }
            binding.featuredCard.isVisible = items.isNotEmpty()
            binding.featuredCard.setOnClickListener(null)
            if (items.isEmpty()) {
                binding.homeCount.text = ""
                binding.categoryRow.removeAllViews()
                return
            }

            binding.homeCount.text = context.getString(R.string.home_recipe_count, items.size)
            val featured = items[
                Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % items.size
            ]
            bindFeatured(featured)
            buildCategories(items)
        }

        private fun bindFeatured(card: RecipeCard) {
            val context = binding.root.context
            binding.featuredName.text = card.nama
            binding.featuredMeta.text = listOfNotNull(
                card.kategori,
                context.getString(
                    when (card.source) {
                        "seed" -> R.string.detail_source_seed
                        "manual" -> R.string.detail_source_manual
                        else -> R.string.detail_source_api
                    }
                )
            ).joinToString(" · ")
            binding.featuredImage.loadRecipeImage(card.imageUrl, card.imageLocal)
            val open = { onOpenRecipe(card.id) }
            binding.featuredCard.setOnClickListener { open() }
            binding.featuredButton.setOnClickListener { open() }
        }

        private fun buildCategories(items: List<RecipeCard>) {
            val context = binding.root.context
            binding.categoryRow.removeAllViews()
            val density = context.resources.displayMetrics.density
            val categories = listOf(
                "Semua",
                "Ayam",
                "Sapi",
                "Seafood",
                "Sayur",
                "Dessert",
                "Lainnya"
            )
            val ink = ContextCompat.getColor(context, R.color.ink)
            categories.forEach { kategori ->
                val count = if (kategori == "Semua") {
                    items.size
                } else {
                    items.count { it.kategori == kategori }
                }
                if (kategori != "Semua" && count == 0) return@forEach
                val tag = TextView(context).apply {
                    text = "$kategori · $count"
                    TextViewCompat.setTextAppearance(this, R.style.TextAppearance_Dapur_Label)
                    setTextColor(ink)
                    textSize = 12f
                    setBackgroundResource(R.drawable.bg_category_tag)
                    val padH = (12 * density).toInt()
                    val padV = (9 * density).toInt()
                    setPadding(padH, padV, padH, padV)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        marginEnd = (8 * density).toInt()
                    }
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { onCategory(kategori) }
                }
                binding.categoryRow.addView(tag)
            }
        }
    }
}
