package com.dapurnusantara.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.databinding.FragmentHomeBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.add.AddRecipeActivity
import com.dapurnusantara.ui.detail.DetailActivity
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        MainViewModel.factory(
            (requireActivity().application as DapurApplication).container.repository
        )
    }

    private val headerAdapter = HomeHeaderAdapter(
        onSearch = { (activity as? MainActivity)?.openSearch() },
        onSeeAll = { (activity as? MainActivity)?.openSearch("Semua") },
        onRandom = { viewModel.onRandom() },
        onAddRecipe = { startActivity(Intent(requireContext(), AddRecipeActivity::class.java)) },
        onCategory = { kategori -> (activity as? MainActivity)?.openSearch(kategori) },
        onOpenRecipe = { id -> startActivity(DetailActivity.intent(requireContext(), id)) }
    )

    private val recipeAdapter = RecipeAdapter(
        onClick = { card -> startActivity(DetailActivity.intent(requireContext(), card.id)) },
        onToggleFavorite = { card -> viewModel.toggleFavorite(card) }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        val gridLayoutManager = GridLayoutManager(requireContext(), 2)
        gridLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int = if (position == 0) 2 else 1
        }
        val sidePadding = (13 * resources.displayMetrics.density).toInt()
        binding.homeList.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: android.graphics.Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                val position = parent.getChildAdapterPosition(view)
                if (position > 0) {
                    val spanIndex =
                        (view.layoutParams as GridLayoutManager.LayoutParams).spanIndex
                    if (spanIndex == 0) outRect.left = sidePadding else outRect.right = sidePadding
                }
            }
        })
        binding.homeList.layoutManager = gridLayoutManager
        binding.homeList.adapter = ConcatAdapter(headerAdapter, recipeAdapter)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allRecipes.collect { render(it) }
            }
        }
    }

    private fun render(state: UiState<List<RecipeCard>>) {
        val items = (state as? UiState.Success)?.data.orEmpty()
        headerAdapter.submit(state)
        recipeAdapter.submitList(items)
    }

    override fun onDestroyView() {
        binding.homeList.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
