package com.dapurnusantara.ui.main

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.databinding.FragmentSearchBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.detail.DetailActivity
import kotlinx.coroutines.launch

class SearchFragment : Fragment(R.layout.fragment_search) {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        MainViewModel.factory(
            (requireActivity().application as DapurApplication).container.repository
        )
    }

    private val adapter = RecipeAdapter(
        onClick = { card -> startActivity(DetailActivity.intent(requireContext(), card.id)) },
        onToggleFavorite = { card -> viewModel.toggleFavorite(card) }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSearchBinding.bind(view)

        binding.recipeList.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recipeList.adapter = adapter

        binding.searchEdit.setText(viewModel.query.value)
        binding.clearButton.isVisible = viewModel.query.value.isNotEmpty()
        binding.searchEdit.doAfterTextChanged { text ->
            val value = text?.toString().orEmpty()
            binding.clearButton.isVisible = value.isNotEmpty()
            viewModel.onQueryChange(value)
        }
        binding.searchEdit.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.onSubmit()
                hideKeyboard()
                true
            } else {
                false
            }
        }
        binding.clearButton.setOnClickListener {
            binding.searchEdit.setText("")
            viewModel.onQueryChange("")
        }

        binding.categoryChips.check(chipIdFor(viewModel.kategori.value))
        binding.categoryChips.setOnCheckedStateChangeListener { _, _ ->
            viewModel.onKategoriChange(selectedKategori())
        }

        binding.randomButton.setOnClickListener {
            hideKeyboard()
            viewModel.onRandom()
        }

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

        binding.resultCount.text = if (state is UiState.Loading) {
            ""
        } else {
            getString(R.string.search_result_count, items.size)
        }
        binding.emptyBox.isVisible = state is UiState.Empty || state is UiState.Error
        when (state) {
            is UiState.Empty -> {
                val hasQuery = viewModel.query.value.isNotBlank()
                binding.emptyTitle.isVisible = hasQuery
                binding.emptyTitle.text = getString(R.string.search_empty_title)
                binding.emptyHint.text = getString(
                    if (hasQuery) R.string.search_empty_hint else R.string.empty_recipes
                )
            }
            is UiState.Error -> {
                binding.emptyTitle.isVisible = true
                binding.emptyTitle.text = state.message
                binding.emptyHint.text = getString(R.string.search_empty_hint)
            }
            else -> Unit
        }
    }

    private fun selectedKategori(): String = when (binding.categoryChips.checkedChipId) {
        R.id.chipAyam -> "Ayam"
        R.id.chipSapi -> "Sapi"
        R.id.chipSeafood -> "Seafood"
        R.id.chipSayur -> "Sayur"
        R.id.chipDessert -> "Dessert"
        R.id.chipLainnya -> "Lainnya"
        else -> "Semua"
    }

    private fun chipIdFor(kategori: String): Int = when (kategori) {
        "Ayam" -> R.id.chipAyam
        "Sapi" -> R.id.chipSapi
        "Seafood" -> R.id.chipSeafood
        "Sayur" -> R.id.chipSayur
        "Dessert" -> R.id.chipDessert
        "Lainnya" -> R.id.chipLainnya
        else -> R.id.chipAll
    }

    private fun hideKeyboard() {
        val manager = requireContext().getSystemService(InputMethodManager::class.java)
        manager.hideSoftInputFromWindow(binding.searchEdit.windowToken, 0)
    }

    override fun onDestroyView() {
        binding.recipeList.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
