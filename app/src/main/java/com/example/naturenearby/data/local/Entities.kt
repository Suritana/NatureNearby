package com.example.naturenearby.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Наблюдение. Таблица общая для ленты и избранного, строки не удаляются при обновлении ленты. */
@Entity(tableName = "observations")
data class ObservationEntity(
    @PrimaryKey val id: Long,
    val commonName: String?,
    val scientificName: String?,
    val speciesGuess: String?,
    val taxonId: Long?,
    val photoUrl: String?,
    val observer: String,
    val observedOn: String?,
    val place: String?,
    val latitude: Double?,
    val longitude: Double?,
    val qualityGrade: String?,
    val iconicTaxon: String?,
    val uri: String
)

/** Позиция наблюдения в ленте конкретного фильтра. */
@Entity(
    tableName = "feed_items",
    primaryKeys = ["filterKey", "position"],
    indices = [Index("observationId")]
)
data class FeedItemEntity(
    val filterKey: String,
    val position: Int,
    val observationId: Long
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val observationId: Long,
    val addedAt: Long
)

/** Время последнего обновления ленты (для инвалидации кэша по TTL). */
@Entity(tableName = "cache_meta")
data class CacheMetaEntity(
    @PrimaryKey val cacheKey: String,
    val updatedAt: Long
)

/** Результат JOIN: наблюдение + признак «в избранном». */
data class ObservationWithFavorite(
    @Embedded val observation: ObservationEntity,
    val isFavorite: Boolean
)
