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
    val hasError: Boolean = false,
)

class BrowseViewModel(
    private val type: MediaType,
    private val repository: MediaRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrowseUiState())
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onCategorySelected(category: Category) {
        _uiState.update { it.copy(category = category, items = emptyList()) }
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel() // když uživatel přepne záložku, starý požadavek zrušíme
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasError = false) }
            try {
                val items = repository.loadPage(type, _uiState.value.category)
                _uiState.update { it.copy(items = items, isLoading = false) }
            } catch (e: CancellationException) {
                throw e // zrušení není chyba, jen ho pustíme dál
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, hasError = true) }
            }
        }
    }
}