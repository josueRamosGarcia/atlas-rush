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

// DAOs del juego. En la Fase 3 se les agregan las consultas que haga falta.

@Dao
interface PendingScoreDao {
    @Insert
    suspend fun insert(score: PendingScoreEntity)

    @Query("SELECT * FROM pending_scores ORDER BY createdAt")
    suspend fun all(): List<PendingScoreEntity>

    @Delete
    suspend fun delete(score: PendingScoreEntity)
}

@Dao
interface MistakeDao {
    @Query("SELECT COUNT(*) FROM mistakes")
    fun observeCount(): Flow<Int>

    @Upsert
    suspend fun upsert(mistake: MistakeEntity)

    @Delete
    suspend fun delete(mistake: MistakeEntity)
}

@Dao
interface GameHistoryDao {
    @Insert
    suspend fun insert(game: GameHistoryEntity)

    @Query("SELECT * FROM game_history ORDER BY playedAt DESC LIMIT 50")
    fun observeRecent(): Flow<List<GameHistoryEntity>>
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress")
    fun observeAll(): Flow<List<ProgressEntity>>

    @Upsert
    suspend fun upsert(progress: ProgressEntity)
}
