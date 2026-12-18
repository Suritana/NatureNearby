package com.example.naturenearby.domain.repository

import com.example.naturenearby.domain.model.AppResult
import com.example.naturenearby.domain.model.Observation
import com.example.naturenearby.domain.model.ObservationFilter
import com.example.naturenearby.domain.model.Species
import com.example.naturenearby.domain.model.SpeciesDetails
import kotlinx.coroutines.flow.Flow

/**
 * Единственный источник данных для ViewModel.
 * Скрывает, откуда берутся данные (сеть или локальная БД).
 */
interface NatureRepository {

    /** Лента наблюдений для фильтра. Всегда читается из БД (источник правды). */
    fun observeFeed(filter: ObservationFilter): Flow<List<Observation>>

    /**
     * Обновляет ленту из сети. Если [force] = false и кэш моложе TTL, запрос не выполняется.
     */
    suspend fun refreshFeed(filter: ObservationFilter, force: Boolean): AppResult<Unit>

    /** Подгружает следующую страницу. Возвращает true, если есть ещё страницы. */
    suspend fun loadMore(filter: ObservationFilter): AppResult<Boolean>

    fun observeObservation(id: Long): Flow<Observation?>

    fun observeFavorites(): Flow<List<Observation>>

    suspend fun setFavorite(observationId: Long, favorite: Boolean)

    suspend fun searchSpecies(query: String): AppResult<List<Species>>

    suspend fun getSpecies(id: Long): AppResult<SpeciesDetails>
}
