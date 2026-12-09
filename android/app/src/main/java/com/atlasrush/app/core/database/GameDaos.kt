package com.atlasrush.app.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.atlasrush.app.game.entity.GameHistoryEntity
import com.atlasrush.app.game.entity.MistakeEntity
import com.atlasrush.app.game.entity.PendingScoreEntity
import com.atlasrush.app.game.entity.ProgressEntity
import kotlinx.coroutines.flow.Flow

// DAOs del juego. Todas las consultas filtran por "owner" (el usuario dueño del dato).

@Dao
interface PendingScoreDao {
    @Insert
    suspend fun insert(score: PendingScoreEntity)

    @Query("SELECT * FROM pending_scores WHERE owner = :owner ORDER BY createdAt")
    suspend fun forOwner(owner: String): List<PendingScoreEntity>

    @Delete
    suspend fun delete(score: PendingScoreEntity)
}

@Dao
interface MistakeDao {
    @Query("SELECT COUNT(*) FROM mistakes WHERE owner = :owner")
    fun observeCount(owner: String): Flow<Int>

    @Query("SELECT * FROM mistakes WHERE owner = :owner ORDER BY lastWrongAt DESC")
    suspend fun forOwner(owner: String): List<MistakeEntity>

    @Query("SELECT * FROM mistakes WHERE owner = :owner AND countryCode = :countryCode AND type = :type")
    suspend fun find(owner: String, countryCode: String, type: String): MistakeEntity?

    @Upsert
    suspend fun upsert(mistake: MistakeEntity)

    @Delete
    suspend fun delete(mistake: MistakeEntity)
}

@Dao
interface GameHistoryDao {
    @Insert
    suspend fun insert(game: GameHistoryEntity)

    @Query("SELECT * FROM game_history WHERE owner = :owner ORDER BY playedAt DESC LIMIT 50")
    fun observeRecent(owner: String): Flow<List<GameHistoryEntity>>

    /** Mejor puntaje anterior en un nivel (para mostrar "Nuevo récord"). */
    @Query("SELECT MAX(points) FROM game_history WHERE owner = :owner AND mode = :mode AND level = :level")
    suspend fun bestPoints(owner: String, mode: String, level: Int): Int?
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress WHERE owner = :owner")
    fun observeForOwner(owner: String): Flow<List<ProgressEntity>>

    @Query("SELECT * FROM progress WHERE owner = :owner AND mode = :mode AND level = :level")
    suspend fun find(owner: String, mode: String, level: Int): ProgressEntity?

    @Upsert
    suspend fun upsert(progress: ProgressEntity)
}
