package com.example.naturenearby.ui.feed

import com.example.naturenearby.domain.model.AppError
import com.example.naturenearby.domain.model.IconicTaxon
import com.example.naturenearby.domain.model.Observation
import com.example.naturenearby.domain.model.ObservationFilter
import com.example.naturenearby.domain.model.Region

/** Всё, что нужно экрану ленты для отрисовки. */
data class FeedUiState(
    val filter: ObservationFilter = ObservationFilter(),
    val observations: List<Observation> = emptyList(),
    val isRefreshing: Boolean = true,
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = true,
    val error: AppError? = null
)

/** События пользовательского интерфейса, которые обрабатывает ViewModel. */
sealed interface FeedEvent {
    data class RegionSelected(val region: Region) : FeedEvent
    data class TaxonSelected(val taxon: IconicTaxon?) : FeedEvent
    data object Refresh : FeedEvent
    data object LoadMore : FeedEvent
    data class FavoriteToggled(val observation: Observation) : FeedEvent
    data object ErrorShown : FeedEvent
}
