package com.atlasrush.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    // v3: los países guardan la capital en español (capitalEs).
    version = 3,
    exportSchema = false,
)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun countryDao(): CountryDao
    abstract fun pendingScoreDao(): PendingScoreDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun gameHistoryDao(): GameHistoryDao
    abstract fun progressDao(): ProgressDao

    companion object {
        /** Agrega la columna sin tocar los datos; la capital en español llega en la próxima descarga. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE countries ADD COLUMN capitalEs TEXT NOT NULL DEFAULT ''")
            }
        }

        fun create(context: Context): AtlasDatabase =
            Room.databaseBuilder(context, AtlasDatabase::class.java, "atlas.db")
                // Solo durante el desarrollo: si cambian las tablas, se crean de nuevo.
                // Migración real 2 → 3: así no se borran el historial ni los puntajes pendientes.
                .addMigrations(MIGRATION_2_3)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
