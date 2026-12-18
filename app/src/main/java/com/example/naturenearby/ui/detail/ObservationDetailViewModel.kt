package com.example.naturenearby.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.naturenearby.domain.model.Observation
import com.example.naturenearby.domain.repository.NatureRepository
import com.example.naturenearby.ui.navigation.ObservationRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ObservationDetailUiState(
    val observation: Observation? = null,
    val isLoading: Boolean = true
)

sealed interface ObservationDetailEvent {
    data object FavoriteToggled : ObservationDetailEvent
}

class ObservationDetailViewModel(
    private val repository: NatureRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Типизированный аргумент навигации
    private val observationId: Long = savedStateHandle.toRoute<ObservationRoute>().id

    val uiState: StateFlow<ObservationDetailUiState> = repository.observeObservation(observationId)
        .map { ObservationDetailUiState(observation = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ObservationDetailUiState())

    fun onEvent(event: ObservationDetailEvent) {
        when (event) {
            ObservationDetailEvent.FavoriteToggled -> viewModelScope.launch {
                uiState.value.observation?.let { repository.setFavorite(it.id, !it.isFavorite) }
            }
        }
    }
}
