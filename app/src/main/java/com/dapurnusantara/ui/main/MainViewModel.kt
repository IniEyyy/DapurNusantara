package com.dapurnusantara.ui.main

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dapurnusantara.R
import com.dapurnusantara.data.RecipeRepository
import com.dapurnusantara.data.local.model.RecipeCard
import com.dapurnusantara.ui.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: RecipeRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val query: StateFlow<String> = savedStateHandle.getStateFlow(KEY_QUERY, "")
    val kategori: StateFlow<String> = savedStateHandle.getStateFlow(KEY_KATEGORI, "Semua")

    private val _messages = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val messages: SharedFlow<Int> = _messages.asSharedFlow()

    private val _openRecipe = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val openRecipe: SharedFlow<String> = _openRecipe.asSharedFlow()

    val results: StateFlow<UiState<List<RecipeCard>>> = combine(
        query.debounce(300),
        kategori
    ) { q, k -> q to k }
        .flatMapLatest { (q, k) -> repository.observeSearch(q, k) }
        .map<List<RecipeCard>, UiState<List<RecipeCard>>> {
            if (it.isEmpty()) UiState.Empty else UiState.Success(it)
        }
        .catch { emit(UiState.Error("Gagal membaca data lokal")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val allRecipes: StateFlow<UiState<List<RecipeCard>>> = repository.observeSearch("", "Semua")
        .map<List<RecipeCard>, UiState<List<RecipeCard>>> {
            if (it.isEmpty()) UiState.Empty else UiState.Success(it)
        }
        .catch { emit(UiState.Error("Gagal membaca data lokal")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.refreshRecipes().onFailure {
                _messages.emit(R.string.network_error)
            }
        }
    }

    fun toggleFavorite(card: RecipeCard) {
        viewModelScope.launch {
            repository.setFavorite(card.id, !card.isFavorite)
        }
    }

    fun onQueryChange(value: String) {
        savedStateHandle[KEY_QUERY] = value
    }

    fun onSubmit() {
        val current = query.value.trim()
        if (current.isBlank()) return
        viewModelScope.launch {
            repository.refreshRecipes().onFailure {
                _messages.emit(R.string.network_error)
            }
        }
    }

    fun onKategoriChange(value: String) {
        savedStateHandle[KEY_KATEGORI] = value
    }

    fun onRandom() {
        viewModelScope.launch {
            repository.getRandomRecipe()
                .onSuccess { _openRecipe.emit(it) }
                .onFailure { _messages.emit(R.string.random_error) }
        }
    }

    companion object {
        private const val KEY_QUERY = "query"
        private const val KEY_KATEGORI = "kategori"

        fun factory(repository: RecipeRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    MainViewModel(repository, createSavedStateHandle())
                }
            }
    }
}
