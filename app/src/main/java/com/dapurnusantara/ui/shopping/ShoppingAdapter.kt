package com.dapurnusantara.ui.shopping

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.ShoppingItem
import com.dapurnusantara.databinding.ItemShoppingBinding
import java.util.Locale

class ShoppingAdapter(
    private val onToggle: (ShoppingItem) -> Unit
) : RecyclerView.Adapter<ShoppingAdapter.ShoppingViewHolder>() {

    var items: List<ShoppingItem> = emptyList()
    var checked: Set<String> = emptySet()

    inner class ShoppingViewHolder(
        val binding: ItemShoppingBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShoppingViewHolder {
        val binding = ItemShoppingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ShoppingViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ShoppingViewHolder, position: Int) {
        val item = items[position]
        val binding = holder.binding
        val context = binding.root.context
        val ink = ContextCompat.getColor(context, R.color.ink)
        val muted = ContextCompat.getColor(context, R.color.muted)
        val pandan = ContextCompat.getColor(context, R.color.pandan)

        binding.ingredientName.text = item.ingredientName.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
        }
        binding.ingredientRecipe.text = context.getString(
            R.string.shopping_recipe_label,
            item.recipeName
        )
        val measure = item.measure.orEmpty()
        binding.ingredientMeasure.isVisible = measure.isNotBlank()
        binding.ingredientMeasure.text = measure

        val isChecked = checked.contains(item.key)
        binding.check.setOnCheckedChangeListener(null)
        binding.check.isChecked = isChecked

        binding.ingredientName.paintFlags = if (isChecked) {
            binding.ingredientName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            binding.ingredientName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        binding.ingredientMeasure.paintFlags = if (isChecked) {
            binding.ingredientMeasure.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            binding.ingredientMeasure.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        binding.ingredientName.setTextColor(if (isChecked) muted else ink)
        binding.ingredientMeasure.setTextColor(if (isChecked) muted else pandan)
        binding.ingredientRecipe.alpha = if (isChecked) 0.55f else 1f

        binding.check.setOnCheckedChangeListener { _, _ -> onToggle(item) }
        binding.root.setOnClickListener { binding.check.toggle() }
    }
}
