package io.github.mikydosh.filmoteka.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.mikydosh.filmoteka.data.MediaRepository
import io.github.mikydosh.filmoteka.model.Category
import io.github.mikydosh.filmoteka.model.MediaItem
import io.github.mikydosh.filmoteka.model.MediaType
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class BrowseUiState(
    val category: Category = Category.POPULAR,
    val items: List<MediaItem> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasError: Boolean = false,
)

class BrowseViewModel(
    private val type: MediaType,
    private val repository: MediaRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrowseUiState())
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    private var page = 1
    private var totalPages = 1

    init {
        load()
    }

    fun onCategorySelected(category: Category) {
        _uiState.update { it.copy(category = category, items = emptyList()) }
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()
        page = 1
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isLoadingMore = false, hasError = false) }
            try {
                val result = repository.loadPage(type, _uiState.value.category, 1)
                totalPages = result.totalPages
                _uiState.update { it.copy(items = result.items, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, hasError = true) }
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || page >= totalPages) return
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            try {
                val result = repository.loadPage(type, state.category, page + 1)
                page += 1
                // distinctBy: TMDB občas vrátí stejný titul na dvou stránkách
                _uiState.update {
                    it.copy(items = (it.items + result.items).distinctBy { item -> item.id }, isLoadingMore = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingMore = false) }
            }
        }
    }
}