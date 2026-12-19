package com.dapurnusantara.ui.shopping

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.ShoppingItem
import com.dapurnusantara.databinding.ActivityShoppingListBinding
import com.dapurnusantara.ui.UiState
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.util.Locale

class ShoppingListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShoppingListBinding
    private val checked = mutableSetOf<String>()

    private val viewModel: ShoppingViewModel by viewModels {
        ShoppingViewModel.factory(
            (application as DapurApplication).container.repository
        )
    }

    private val prefs by lazy {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val adapter = ShoppingAdapter { item -> toggle(item) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShoppingListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checked.addAll(prefs.getStringSet(KEY_CHECKED, emptySet()).orEmpty())

        applyInsets()
        binding.shoppingList.layoutManager = LinearLayoutManager(this)
        binding.shoppingList.adapter = adapter

        binding.backButton.setOnClickListener { finish() }
        binding.planButton.setOnClickListener { finish() }
        binding.resetButton.setOnClickListener { resetChecks() }
        binding.copyButton.setOnClickListener { copyList() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun applyInsets() {
        WindowInsetsControllerCompat(window, binding.root).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }
        val density = resources.displayMetrics.density
        val baseBottom = (20 * density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.statusSpacer.layoutParams = binding.statusSpacer.layoutParams.apply {
                height = bars.top
            }
            binding.shoppingList.updatePadding(bottom = baseBottom + bars.bottom)
            insets
        }
    }

    private fun render(state: UiState<List<ShoppingItem>>) {
        binding.progress.isVisible = state is UiState.Loading
        val items = (state as? UiState.Success)?.data.orEmpty()
        adapter.items = items
        adapter.checked = checked.toSet()
        adapter.notifyDataSetChanged()

        val hasItems = items.isNotEmpty()
        binding.shoppingList.isVisible = hasItems
        binding.emptyBox.isVisible = !hasItems && state !is UiState.Loading
        binding.copyButton.isEnabled = hasItems
        binding.resetButton.isEnabled = hasItems
        binding.copyButton.alpha = if (hasItems) 1f else 0.45f
        binding.resetButton.alpha = if (hasItems) 1f else 0.45f

        binding.shoppingSubtitle.text = if (state is UiState.Success) {
            val recipes = items.map { it.recipeId }.distinct().size
            getString(R.string.shopping_subtitle, items.size, recipes)
        } else {
            ""
        }
        if (state is UiState.Error) {
            binding.emptyTitle.text = state.message
        } else {
            binding.emptyTitle.text = getString(R.string.shopping_empty_title)
        }
    }

    private fun toggle(item: ShoppingItem) {
        if (!checked.add(item.key)) checked.remove(item.key)
        persist()
        adapter.checked = checked.toSet()
        val index = adapter.items.indexOfFirst { it.key == item.key }
        if (index >= 0) adapter.notifyItemChanged(index)
    }

    private fun resetChecks() {
        checked.clear()
        prefs.edit().remove(KEY_CHECKED).apply()
        adapter.checked = emptySet()
        adapter.notifyDataSetChanged()
    }

    private fun persist() {
        prefs.edit().putStringSet(KEY_CHECKED, HashSet(checked)).apply()
    }

    private fun copyList() {
        val items = adapter.items
        if (items.isEmpty()) return
        val text = buildString {
            appendLine("DAFTAR BELANJA")
            items.groupBy { it.recipeName }.forEach { (recipe, lines) ->
                appendLine()
                appendLine("$recipe:")
                lines.forEach { item ->
                    append("- ")
                    append(item.ingredientName.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
                    })
                    item.measure?.takeIf { it.isNotBlank() }?.let { measure ->
                        append(" - ")
                        append(measure)
                    }
                    appendLine()
                }
            }
        }.trim()
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.shopping_title), text))
        Snackbar.make(binding.root, R.string.shopping_copied, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        binding.shoppingList.adapter = null
        super.onDestroy()
    }

    private companion object {
        const val PREFS_NAME = "shopping_checks"
        const val KEY_CHECKED = "checked_items"
    }
}
