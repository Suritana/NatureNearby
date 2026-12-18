package com.example.naturenearby.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.naturenearby.domain.model.Observation
import com.example.naturenearby.domain.repository.NatureRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val items: List<Observation> = emptyList(),
    val isLoading: Boolean = true
)

sealed interface FavoritesEvent {
    data class FavoriteToggled(val observation: Observation) : FavoritesEvent
}

class FavoritesViewModel(private val repository: NatureRepository) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = repository.observeFavorites()
        .map { FavoritesUiState(items = it, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun onEvent(event: FavoritesEvent) {
        when (event) {
            is FavoritesEvent.FavoriteToggled -> viewModelScope.launch {
                repository.setFavorite(event.observation.id, !event.observation.isFavorite)
            }
        }
    }
}
