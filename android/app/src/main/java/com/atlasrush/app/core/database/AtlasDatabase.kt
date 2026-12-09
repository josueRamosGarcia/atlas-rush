package com.atlasrush.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.game.entity.GameHistoryEntity
import com.atlasrush.app.game.entity.MistakeEntity
import com.atlasrush.app.game.entity.PendingScoreEntity
import com.atlasrush.app.game.entity.ProgressEntity

@Database(
    entities = [
        CountryEntity::class,
        PendingScoreEntity::class,
        MistakeEntity::class,
        GameHistoryEntity::class,
        ProgressEntity::class,
    ],
    // v2 (Fase 3): las tablas del juego guardan su "owner".
    version = 2,
    exportSchema = false,
)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun countryDao(): CountryDao
    abstract fun pendingScoreDao(): PendingScoreDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun gameHistoryDao(): GameHistoryDao
    abstract fun progressDao(): ProgressDao

    companion object {
        fun create(context: Context): AtlasDatabase =
            Room.databaseBuilder(context, AtlasDatabase::class.java, "atlas.db")
                // Solo durante el desarrollo: si cambian las tablas, se crean de nuevo.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
