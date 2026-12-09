package com.atlasrush.app.game.repository

import com.atlasrush.app.core.database.MistakeDao
import com.atlasrush.app.core.session.SessionStore
import com.atlasrush.app.game.entity.MistakeEntity
import com.atlasrush.app.game.entity.QuestionType
import com.atlasrush.app.game.service.MistakeRules
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Preguntas falladas del usuario actual (solo en el celular, Room). */
@OptIn(ExperimentalCoroutinesApi::class)
class MistakeRepository(
    private val sessionStore: SessionStore,
    private val dao: MistakeDao,
) {
    private val owner: Flow<String?> = sessionStore.session.map { it?.username }.distinctUntilChanged()

    val count: Flow<Int> = owner.flatMapLatest { owner ->
        if (owner == null) flowOf(0) else dao.observeCount(owner)
    }

    suspend fun all(): List<MistakeEntity> {
        val owner = owner.first() ?: return emptyList()
        return dao.forOwner(owner)
    }

    /** Fallo en partida o repaso. */
    suspend fun recordWrong(countryCode: String, type: QuestionType) {
        val owner = owner.first() ?: return
        val existing = dao.find(owner, countryCode, type.name)
        dao.upsert(MistakeRules.afterWrong(existing, owner, countryCode, type, System.currentTimeMillis()))
    }

    /** Acierto en el repaso: tras 2 seguidos la pregunta sale de la lista. */
    suspend fun recordReviewCorrect(countryCode: String, type: QuestionType) {
        val owner = owner.first() ?: return
        val existing = dao.find(owner, countryCode, type.name) ?: return
        val updated = MistakeRules.afterReviewCorrect(existing)
        if (updated == null) dao.delete(existing) else dao.upsert(updated)
    }
}
