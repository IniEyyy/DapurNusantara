package com.dapurnusantara.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dapurnusantara.data.RecipeDetail
import com.dapurnusantara.data.RecipeRepository
import com.dapurnusantara.ui.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: RecipeRepository,
    private val recipeId: String
) : ViewModel() {

    val state: StateFlow<UiState<RecipeDetail>> = repository.observeDetail(recipeId)
        .map<RecipeDetail?, UiState<RecipeDetail>> {
            if (it == null) UiState.Empty else UiState.Success(it)
        }
        .catch { emit(UiState.Error("Gagal memuat resep")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val planDays: StateFlow<List<Int>> = repository.observePlanDays(recipeId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleFavorite() {
        val current = (state.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.setFavorite(recipeId, !current.isFavorite)
        }
    }

    fun addToPlan(day: Int) {
        viewModelScope.launch {
            repository.addToPlan(recipeId, day)
        }
    }

    companion object {
        fun factory(repository: RecipeRepository, recipeId: String): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { DetailViewModel(repository, recipeId) }
            }
    }
}
