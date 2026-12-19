package com.dapurnusantara.ui.favorites

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.databinding.FragmentFavoritesBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.detail.DetailActivity
import com.dapurnusantara.ui.main.MainActivity
import com.dapurnusantara.ui.main.RecipeAdapter
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoritesViewModel by viewModels {
        FavoritesViewModel.factory(
            (requireActivity().application as DapurApplication).container.repository
        )
    }

    private val adapter = RecipeAdapter(
        onClick = { card -> startActivity(DetailActivity.intent(requireContext(), card.id)) },
        onToggleFavorite = { card -> viewModel.remove(card.id) }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavoritesBinding.bind(view)

        binding.favoriteList.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.favoriteList.adapter = adapter

        binding.browseButton.setOnClickListener {
            (activity as? MainActivity)?.openSearch("Semua")
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: UiState<List<RecipeCard>>) {
        binding.progress.isVisible = state is UiState.Loading
        val items = (state as? UiState.Success)?.data.orEmpty()
        binding.favoriteList.isVisible = items.isNotEmpty()
        adapter.submitList(items)

        binding.favoriteCount.text = if (state is UiState.Success) {
            getString(R.string.favorites_subtitle, items.size)
        } else {
            ""
        }
        binding.emptyBox.isVisible = state is UiState.Empty || state is UiState.Error
        when (state) {
            is UiState.Empty -> {
                binding.emptyTitle.text = getString(R.string.no_favorites_title)
                binding.emptyHint.text = getString(R.string.no_favorites_hint)
            }
            is UiState.Error -> {
                binding.emptyTitle.text = state.message
                binding.emptyHint.text = getString(R.string.no_favorites_hint)
            }
            else -> Unit
        }
    }

    override fun onDestroyView() {
        binding.favoriteList.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
