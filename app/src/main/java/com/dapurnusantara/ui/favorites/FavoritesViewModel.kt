package com.dapurnusantara.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dapurnusantara.data.RecipeRepository
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.ui.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: RecipeRepository
) : ViewModel() {

    val state: StateFlow<UiState<List<RecipeCard>>> = repository.observeFavorites()
        .map<List<RecipeCard>, UiState<List<RecipeCard>>> {
            if (it.isEmpty()) UiState.Empty else UiState.Success(it)
        }
        .catch { emit(UiState.Error("Gagal memuat favorit")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun remove(recipeId: String) {
        viewModelScope.launch {
            repository.setFavorite(recipeId, false)
        }
    }

    companion object {
        fun factory(repository: RecipeRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { FavoritesViewModel(repository) }
            }
    }
}
