package com.dapurnusantara.ui.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dapurnusantara.data.RecipeRepository
import com.dapurnusantara.data.local.model.PlannedRecipe
import com.dapurnusantara.ui.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanViewModel(
    private val repository: RecipeRepository
) : ViewModel() {

    val plan: StateFlow<UiState<List<PlannedRecipe>>> = repository.observePlan()
        .map<List<PlannedRecipe>, UiState<List<PlannedRecipe>>> { UiState.Success(it) }
        .catch { emit(UiState.Error("Gagal memuat rencana")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val shoppingCount: StateFlow<Int> = repository.observeShoppingList()
        .map { it.size }
        .catch { emit(0) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun remove(recipeId: String, day: Int) {
        viewModelScope.launch {
            repository.removeFromPlan(recipeId, day)
        }
    }

    companion object {
        fun factory(repository: RecipeRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { PlanViewModel(repository) }
            }
    }
}
