package com.example.naturenearby.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.naturenearby.domain.model.AppError
import com.example.naturenearby.domain.model.AppResult
import com.example.naturenearby.domain.model.Species
import com.example.naturenearby.domain.repository.NatureRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val results: List<Species> = emptyList(),
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val hasSearched: Boolean = false
)

sealed interface SearchEvent {
    data class QueryChanged(val query: String) : SearchEvent
    data object Clear : SearchEvent
    data object Retry : SearchEvent
}

class SearchViewModel(private val repository: NatureRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.QueryChanged -> {
                _uiState.update { it.copy(query = event.query) }
                scheduleSearch(event.query, debounceMillis = DEBOUNCE_MILLIS)
            }
            SearchEvent.Clear -> {
                _uiState.update { SearchUiState() }
                searchJob?.cancel()
            }
            SearchEvent.Retry -> scheduleSearch(_uiState.value.query, debounceMillis = 0)
        }
    }

    /** Debounce: не шлём запрос на каждую букву, а ждём паузу в наборе. */
    private fun scheduleSearch(query: String, debounceMillis: Long) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) {
            _uiState.update { it.copy(results = emptyList(), isLoading = false, error = null, hasSearched = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(debounceMillis)
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.searchSpecies(trimmed)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(results = result.data, isLoading = false, hasSearched = true)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, error = result.error, hasSearched = true)
                }
            }
        }
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 400L
        const val MIN_QUERY_LENGTH = 2
    }
}
