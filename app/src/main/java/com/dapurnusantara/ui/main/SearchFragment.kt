package com.dapurnusantara.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.databinding.FragmentSearchBinding
import com.dapurnusantara.ui.favorites.FavoritesActivity

class SearchFragment : Fragment(R.layout.fragment_search) {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels {
        MainViewModel.factory(
            (requireActivity().application as DapurApplication).container.repository
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSearchBinding.bind(view)

        binding.searchEdit.setText(viewModel.query.value)
        binding.searchEdit.doAfterTextChanged { text ->
            viewModel.onQueryChange(text?.toString().orEmpty())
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

        binding.categoryChips.check(chipIdFor(viewModel.kategori.value))
        binding.categoryChips.setOnCheckedStateChangeListener { _, _ ->
            viewModel.onKategoriChange(selectedKategori())
        }

        binding.randomButton.setOnClickListener { viewModel.onRandom() }
        binding.favoritesButton.setOnClickListener {
            startActivity(Intent(requireContext(), FavoritesActivity::class.java))
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun selectedKategori(): String = when (binding.categoryChips.checkedChipId) {
        R.id.chipAyam -> "Ayam"
        R.id.chipSapi -> "Sapi"
        R.id.chipSeafood -> "Seafood"
        R.id.chipSayur -> "Sayur"
        R.id.chipDessert -> "Dessert"
        else -> "Semua"
    }

    private fun chipIdFor(kategori: String): Int = when (kategori) {
        "Ayam" -> R.id.chipAyam
        "Sapi" -> R.id.chipSapi
        "Seafood" -> R.id.chipSeafood
        "Sayur" -> R.id.chipSayur
        "Dessert" -> R.id.chipDessert
        else -> R.id.chipAll
    }

    private fun hideKeyboard() {
        val manager = requireContext().getSystemService(InputMethodManager::class.java)
        manager.hideSoftInputFromWindow(binding.searchEdit.windowToken, 0)
    }
}
