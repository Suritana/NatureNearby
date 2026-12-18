package com.example.naturenearby.ui.species

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.naturenearby.domain.model.AppError
import com.example.naturenearby.domain.model.AppResult
import com.example.naturenearby.domain.model.SpeciesDetails
import com.example.naturenearby.domain.repository.NatureRepository
import com.example.naturenearby.ui.navigation.SpeciesRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SpeciesUiState(
    val isLoading: Boolean = true,
    val species: SpeciesDetails? = null,
    val error: AppError? = null
)

sealed interface SpeciesEvent {
    data object Retry : SpeciesEvent
}

class SpeciesViewModel(
    private val repository: NatureRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val speciesId: Long = savedStateHandle.toRoute<SpeciesRoute>().id

    private val _uiState = MutableStateFlow(SpeciesUiState())
    val uiState: StateFlow<SpeciesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onEvent(event: SpeciesEvent) {
        when (event) {
            SpeciesEvent.Retry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getSpecies(speciesId)) {
                is AppResult.Success -> _uiState.update { SpeciesUiState(isLoading = false, species = result.data) }
                is AppResult.Failure -> _uiState.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}
