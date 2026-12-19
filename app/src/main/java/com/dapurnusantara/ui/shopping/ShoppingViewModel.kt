package com.dapurnusantara.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dapurnusantara.data.RecipeRepository
import com.dapurnusantara.data.local.model.ShoppingItem
import com.dapurnusantara.ui.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ShoppingViewModel(
    repository: RecipeRepository
) : ViewModel() {

    val state: StateFlow<UiState<List<ShoppingItem>>> = repository.observeShoppingList()
        .map<List<ShoppingItem>, UiState<List<ShoppingItem>>> {
            if (it.isEmpty()) UiState.Empty else UiState.Success(it)
        }
        .catch { emit(UiState.Error("Gagal memuat daftar belanja")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    companion object {
        fun factory(repository: RecipeRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { ShoppingViewModel(repository) }
            }
    }
}
