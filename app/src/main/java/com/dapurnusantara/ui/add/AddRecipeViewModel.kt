package com.dapurnusantara.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dapurnusantara.data.ManualRecipeDraft
import com.dapurnusantara.data.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddRecipeViewModel(private val repository: RecipeRepository) : ViewModel() {

    sealed interface SaveState {
        data object Idle : SaveState
        data object Saving : SaveState
        data class Saved(val recipeId: String) : SaveState
        data class Failed(val message: String?) : SaveState
    }

    private val _state = MutableStateFlow<SaveState>(SaveState.Idle)
    val state: StateFlow<SaveState> = _state.asStateFlow()

    fun save(draft: ManualRecipeDraft) {
        if (_state.value is SaveState.Saving) return
        _state.value = SaveState.Saving
        viewModelScope.launch {
            repository.addManualRecipe(draft)
                .onSuccess { _state.value = SaveState.Saved(it) }
                .onFailure { _state.value = SaveState.Failed(it.message) }
        }
    }

    fun consume() {
        _state.value = SaveState.Idle
    }

    companion object {
        fun factory(repository: RecipeRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { AddRecipeViewModel(repository) }
            }
    }
}
