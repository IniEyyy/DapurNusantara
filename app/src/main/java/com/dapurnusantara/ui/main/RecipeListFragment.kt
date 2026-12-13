package com.dapurnusantara.ui.main

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.databinding.FragmentRecipeListBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.detail.DetailActivity
import kotlinx.coroutines.launch

class RecipeListFragment : Fragment(R.layout.fragment_recipe_list) {

    private var _binding: FragmentRecipeListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        MainViewModel.factory(
            (requireActivity().application as DapurApplication).container.repository
        )
    }

    private val adapter = RecipeAdapter(
        onClick = { card -> startActivity(DetailActivity.intent(requireContext(), card.id)) }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRecipeListBinding.bind(view)

        binding.recipeList.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recipeList.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.results.collect { render(it) }
            }
        }
    }

    private fun render(state: UiState<List<RecipeCard>>) {
        binding.progress.isVisible = state is UiState.Loading
        val items = (state as? UiState.Success)?.data.orEmpty()
        binding.recipeList.isVisible = items.isNotEmpty()
        adapter.submitList(items)

        binding.emptyText.isVisible = state is UiState.Empty || state is UiState.Error
        binding.emptyText.text = when (state) {
            is UiState.Empty -> getString(R.string.empty_recipes)
            is UiState.Error -> state.message
            else -> ""
        }
    }

    override fun onDestroyView() {
        binding.recipeList.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
