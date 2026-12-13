package com.dapurnusantara.ui.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.RecipeDetail
import com.dapurnusantara.databinding.ActivityDetailBinding
import com.dapurnusantara.databinding.ItemIngredientBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.loadRecipeImage
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val recipeId: String by lazy { intent.getStringExtra(EXTRA_ID).orEmpty() }

    private val viewModel: DetailViewModel by viewModels {
        DetailViewModel.factory(
            (application as DapurApplication).container.repository,
            recipeId
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (recipeId.isBlank()) {
            finish()
            return
        }

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.favoriteButton.setOnClickListener { viewModel.toggleFavorite() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: UiState<RecipeDetail>) {
        binding.progress.isVisible = state is UiState.Loading
        binding.content.isVisible = state is UiState.Success

        when (state) {
            is UiState.Success -> bind(state.data)
            is UiState.Empty -> Snackbar.make(
                binding.root, "Resep tidak ditemukan", Snackbar.LENGTH_LONG
            ).show()
            is UiState.Error -> Snackbar.make(
                binding.root, state.message, Snackbar.LENGTH_LONG
            ).show()
            UiState.Loading -> Unit
        }
    }

    private fun bind(detail: RecipeDetail) {
        binding.recipeImage.loadRecipeImage(
            detail.recipe.imageUrl,
            detail.recipe.imageLocal
        )
        binding.title.text = detail.recipe.nama
        binding.meta.text = listOfNotNull(detail.recipe.kategori, detail.recipe.area)
            .joinToString(" - ")
        binding.instructionsText.text = detail.recipe.instruksi
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .trim()
        binding.favoriteButton.setText(
            if (detail.isFavorite) R.string.remove_favorite else R.string.add_favorite
        )

        binding.ingredientContainer.removeAllViews()
        detail.ingredients.forEach { line ->
            val row = ItemIngredientBinding.inflate(
                layoutInflater,
                binding.ingredientContainer,
                false
            )
            row.ingredientName.text = line.nama
            row.ingredientMeasure.text = line.measure.orEmpty()
            binding.ingredientContainer.addView(row.root)
        }
    }

    companion object {
        private const val EXTRA_ID = "recipe_id"

        fun intent(context: Context, recipeId: String): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_ID, recipeId)
    }
}
