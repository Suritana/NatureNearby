package com.example.naturenearby.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ObservationDao {

    @Query(
        """
        SELECT o.*, (fav.observationId IS NOT NULL) AS isFavorite
        FROM observations o
        INNER JOIN feed_items fi ON fi.observationId = o.id
        LEFT JOIN favorites fav ON fav.observationId = o.id
        WHERE fi.filterKey = :filterKey
        ORDER BY fi.position ASC
        """
    )
    fun observeFeed(filterKey: String): Flow<List<ObservationWithFavorite>>

    @Query(
        """
        SELECT o.*, (fav.observationId IS NOT NULL) AS isFavorite
        FROM observations o
        LEFT JOIN favorites fav ON fav.observationId = o.id
        WHERE o.id = :id
        """
    )
    fun observeObservation(id: Long): Flow<ObservationWithFavorite?>

    @Query(
        """
        SELECT o.*, 1 AS isFavorite
        FROM observations o
        INNER JOIN favorites fav ON fav.observationId = o.id
        ORDER BY fav.addedAt DESC
        """
    )
    fun observeFavorites(): Flow<List<ObservationWithFavorite>>

    @Upsert
    suspend fun upsertObservations(items: List<ObservationEntity>)

    @Query("DELETE FROM feed_items WHERE filterKey = :filterKey")
    suspend fun clearFeed(filterKey: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedItems(items: List<FeedItemEntity>)

    @Query("SELECT observationId FROM feed_items WHERE filterKey = :filterKey")
    suspend fun feedObservationIds(filterKey: String): List<Long>

    @Query("SELECT COUNT(*) FROM feed_items WHERE filterKey = :filterKey")
    suspend fun feedSize(filterKey: String): Int

    @Query("SELECT updatedAt FROM cache_meta WHERE cacheKey = :cacheKey")
    suspend fun getUpdatedAt(cacheKey: String): Long?

    @Upsert
    suspend fun upsertMeta(meta: CacheMetaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE observationId = :observationId")
    suspend fun removeFavorite(observationId: Long)
}
