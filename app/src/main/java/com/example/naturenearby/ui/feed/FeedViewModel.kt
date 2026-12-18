package com.example.naturenearby.ui.feed

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.naturenearby.domain.model.AppError
import com.example.naturenearby.domain.model.AppResult
import com.example.naturenearby.domain.model.IconicTaxon
import com.example.naturenearby.domain.model.ObservationFilter
import com.example.naturenearby.domain.model.Region
import com.example.naturenearby.domain.repository.NatureRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel ленты. Не знает про сеть и БД: список приходит из репозитория,
 * ViewModel только собирает [FeedUiState] и обрабатывает [FeedEvent].
 * Фильтр хранится в [SavedStateHandle] и переживает даже смерть процесса.
 */
class FeedViewModel(
    private val repository: NatureRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    /** Служебное состояние загрузки (то, чего нет в БД). */
    private data class LoadState(
        val isRefreshing: Boolean = true,
        val isLoadingMore: Boolean = false,
        val canLoadMore: Boolean = true,
        val error: AppError? = null
    )

    private val filter = MutableStateFlow(
        ObservationFilter(
            region = Region.fromId(savedStateHandle[KEY_REGION]),
            taxon = IconicTaxon.fromApiName(savedStateHandle[KEY_TAXON])
        )
    )
    private val loadState = MutableStateFlow(LoadState())
    private var loadJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    private val observations = filter.flatMapLatest { repository.observeFeed(it) }

    val uiState: StateFlow<FeedUiState> = combine(filter, observations, loadState) { f, items, load ->
        FeedUiState(
            filter = f,
            observations = items,
            isRefreshing = load.isRefreshing,
            isLoadingMore = load.isLoadingMore,
            canLoadMore = load.canLoadMore,
            error = load.error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FeedUiState(filter = filter.value))

    init {
        refresh(force = false)
    }

    fun onEvent(event: FeedEvent) {
        when (event) {
            is FeedEvent.RegionSelected -> setFilter(filter.value.copy(region = event.region))
            is FeedEvent.TaxonSelected -> setFilter(filter.value.copy(taxon = event.taxon))
            FeedEvent.Refresh -> refresh(force = true)
            FeedEvent.LoadMore -> loadMore()
            is FeedEvent.FavoriteToggled -> viewModelScope.launch {
                repository.setFavorite(event.observation.id, !event.observation.isFavorite)
            }
            FeedEvent.ErrorShown -> loadState.update { it.copy(error = null) }
        }
    }

    private fun setFilter(newFilter: ObservationFilter) {
        if (newFilter == filter.value) return
        filter.value = newFilter
        savedStateHandle[KEY_REGION] = newFilter.region.id
        savedStateHandle[KEY_TAXON] = newFilter.taxon?.apiName
        loadState.update { it.copy(canLoadMore = true) }
        refresh(force = false)
    }

    private fun refresh(force: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            loadState.update { it.copy(isRefreshing = true, isLoadingMore = false, error = null) }
            when (val result = repository.refreshFeed(filter.value, force)) {
                is AppResult.Success ->
                    loadState.update { it.copy(isRefreshing = false, canLoadMore = true) }
                is AppResult.Failure ->
                    loadState.update { it.copy(isRefreshing = false, error = result.error) }
            }
        }
    }

    private fun loadMore() {
        val state = loadState.value
        if (state.isRefreshing || state.isLoadingMore || !state.canLoadMore) return
        loadJob = viewModelScope.launch {
            loadState.update { it.copy(isLoadingMore = true) }
            when (val result = repository.loadMore(filter.value)) {
                is AppResult.Success ->
                    loadState.update { it.copy(isLoadingMore = false, canLoadMore = result.data) }
                is AppResult.Failure ->
                    loadState.update { it.copy(isLoadingMore = false, error = result.error) }
            }
        }
    }

    private companion object {
        const val KEY_REGION = "region"
        const val KEY_TAXON = "taxon"
    }
}
