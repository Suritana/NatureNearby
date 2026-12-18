package com.example.naturenearby.data

import androidx.room.withTransaction
import com.example.naturenearby.data.local.AppDatabase
import com.example.naturenearby.data.local.CacheMetaEntity
import com.example.naturenearby.data.local.FavoriteEntity
import com.example.naturenearby.data.local.FeedItemEntity
import com.example.naturenearby.data.remote.INaturalistApi
import com.example.naturenearby.data.remote.safeApiCall
import com.example.naturenearby.domain.model.AppError
import com.example.naturenearby.domain.model.AppResult
import com.example.naturenearby.domain.model.Observation
import com.example.naturenearby.domain.model.ObservationFilter
import com.example.naturenearby.domain.model.Species
import com.example.naturenearby.domain.model.SpeciesDetails
import com.example.naturenearby.domain.model.map
import com.example.naturenearby.domain.repository.NatureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Стратегия «сначала кэш, потом сеть»:
 *  - UI всегда подписан на Room ([observeFeed]) и мгновенно показывает сохранённые данные;
 *  - [refreshFeed] обновляет БД из сети; если данные моложе [ttlMillis], сеть не трогаем
 *    (инвалидация кэша по времени), при pull-to-refresh [force] = true.
 */
class NatureRepositoryImpl(
    private val api: INaturalistApi,
    private val database: AppDatabase,
    private val clock: () -> Long = System::currentTimeMillis,
    private val ttlMillis: Long = DEFAULT_TTL_MILLIS
) : NatureRepository {

    private val dao = database.observationDao()

    override fun observeFeed(filter: ObservationFilter): Flow<List<Observation>> =
        dao.observeFeed(filter.key).map { list -> list.map { it.toDomain() } }

    override suspend fun refreshFeed(filter: ObservationFilter, force: Boolean): AppResult<Unit> {
        val key = filter.key
        val lastUpdate = dao.getUpdatedAt(key)
        if (!force && lastUpdate != null && clock() - lastUpdate < ttlMillis) {
            return AppResult.Success(Unit) // кэш ещё свежий
        }
        return when (val result = safeApiCall { fetchPage(filter, page = 1) }) {
            is AppResult.Success -> {
                val entities = result.data.results.map { it.toEntity() }
                database.withTransaction {
                    dao.upsertObservations(entities)
                    dao.clearFeed(key)
                    dao.insertFeedItems(entities.mapIndexed { index, e -> FeedItemEntity(key, index, e.id) })
                    dao.upsertMeta(CacheMetaEntity(key, clock()))
                }
                AppResult.Success(Unit)
            }
            is AppResult.Failure -> result
        }
    }

    override suspend fun loadMore(filter: ObservationFilter): AppResult<Boolean> {
        val key = filter.key
        val existingIds = dao.feedObservationIds(key).toHashSet()
        val page = (existingIds.size + PAGE_SIZE - 1) / PAGE_SIZE + 1
        return when (val result = safeApiCall { fetchPage(filter, page) }) {
            is AppResult.Success -> {
                // Лента могла сместиться, пока пользователь листал: отбрасываем дубликаты
                val fresh = result.data.results.filter { it.id !in existingIds }.map { it.toEntity() }
                database.withTransaction {
                    dao.upsertObservations(fresh)
                    val start = dao.feedSize(key)
                    dao.insertFeedItems(fresh.mapIndexed { i, e -> FeedItemEntity(key, start + i, e.id) })
                }
                AppResult.Success(page * PAGE_SIZE < result.data.totalResults)
            }
            is AppResult.Failure -> result
        }
    }

    override fun observeObservation(id: Long): Flow<Observation?> =
        dao.observeObservation(id).map { it?.toDomain() }

    override fun observeFavorites(): Flow<List<Observation>> =
        dao.observeFavorites().map { list -> list.map { it.toDomain() } }

    override suspend fun setFavorite(observationId: Long, favorite: Boolean) {
        if (favorite) dao.addFavorite(FavoriteEntity(observationId, clock()))
        else dao.removeFavorite(observationId)
    }

    override suspend fun searchSpecies(query: String): AppResult<List<Species>> =
        safeApiCall { api.autocompleteTaxa(query) }.map { dto -> dto.results.map { it.toSpecies() } }

    override suspend fun getSpecies(id: Long): AppResult<SpeciesDetails> =
        when (val result = safeApiCall { api.getTaxon(id) }) {
            is AppResult.Success -> result.data.results.firstOrNull()
                ?.let { AppResult.Success(it.toDetails()) }
                ?: AppResult.Failure(AppError.Unknown("empty"))
            is AppResult.Failure -> result
        }

    private suspend fun fetchPage(filter: ObservationFilter, page: Int) = api.getObservations(
        latitude = filter.region.latitude,
        longitude = filter.region.longitude,
        radiusKm = filter.region.radiusKm,
        iconicTaxa = filter.taxon?.apiName,
        page = page,
        perPage = PAGE_SIZE
    )

    companion object {
        const val PAGE_SIZE = 30
        const val DEFAULT_TTL_MILLIS = 10 * 60 * 1000L
    }
}
