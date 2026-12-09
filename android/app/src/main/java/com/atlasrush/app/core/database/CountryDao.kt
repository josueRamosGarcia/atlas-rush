package com.atlasrush.app.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.atlasrush.app.countries.entity.CountryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CountryDao {
    @Query("SELECT COUNT(*) FROM countries")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM countries")
    suspend fun count(): Int

    @Query("SELECT * FROM countries")
    suspend fun all(): List<CountryEntity>

    @Query("SELECT * FROM countries ORDER BY nameEs")
    fun observeAll(): Flow<List<CountryEntity>>

    @Query("SELECT * FROM countries WHERE code = :code")
    suspend fun find(code: String): CountryEntity?

    @Upsert
    suspend fun upsertAll(countries: List<CountryEntity>)

    @Query("DELETE FROM countries")
    suspend fun deleteAll()

    /** Cambia toda la caché en un solo paso: nunca queda a medias. */
    @Transaction
    suspend fun replaceAll(countries: List<CountryEntity>) {
        deleteAll()
        upsertAll(countries)
    }
}
