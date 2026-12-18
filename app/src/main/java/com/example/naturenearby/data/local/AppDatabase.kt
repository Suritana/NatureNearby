package com.example.naturenearby.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ObservationEntity::class,
        FeedItemEntity::class,
        FavoriteEntity::class,
        CacheMetaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun observationDao(): ObservationDao
}
