package com.dapurnusantara.ui.favorites

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.databinding.ActivityFavoritesBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.detail.DetailActivity
import com.dapurnusantara.ui.main.RecipeAdapter
import kotlinx.coroutines.launch

class FavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritesBinding

    private val viewModel: FavoritesViewModel by viewModels {
        FavoritesViewModel.factory(
            (application as DapurApplication).container.repository
        )
    }

    private val adapter = RecipeAdapter(
        onClick = { card -> startActivity(DetailActivity.intent(this, card.id)) },
        onRemove = { card -> viewModel.remove(card.id) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.favoriteList.layoutManager = GridLayoutManager(this, 2)
        binding.favoriteList.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: UiState<List<RecipeCard>>) {
        binding.progress.isVisible = state is UiState.Loading
        val items = (state as? UiState.Success)?.data.orEmpty()
        binding.favoriteList.isVisible = items.isNotEmpty()
        adapter.submitList(items)

        binding.emptyText.isVisible = state is UiState.Empty || state is UiState.Error
        binding.emptyText.text = when (state) {
            is UiState.Empty -> getString(R.string.no_favorites)
            is UiState.Error -> state.message
            else -> ""
        }
    }

    override fun onDestroy() {
        binding.favoriteList.adapter = null
        super.onDestroy()
    }
}
