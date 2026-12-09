package com.atlasrush.app.game.controller

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.game.entity.AnswerOutcome
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.GameState
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.entity.QuestionType
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.game.repository.LastGameStore
import com.atlasrush.app.game.repository.MistakeRepository
import com.atlasrush.app.game.service.GameEngine
import com.atlasrush.app.game.service.QuestionGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val loading: Boolean = true,
    val noCountries: Boolean = false,
    val game: GameState? = null,
    val countries: Map<String, CountryEntity> = emptyMap(),
    val remainingMs: Long = 0,
    /** Tiempo total de la pregunta actual (cambia con +5 s), para la barra. */
    val questionMs: Long = 1,
    val finished: Boolean = false,
)

/**
 * Controla una partida: crea el motor, lleva el reloj (el motor no sabe de tiempo),
 * guarda los errores para el repaso y, al terminar, deja el resultado en [LastGameStore].
 */
class GameViewModel(
    savedStateHandle: SavedStateHandle,
    private val gameRepository: GameRepository,
    private val mistakeRepository: MistakeRepository,
    private val lastGameStore: LastGameStore,
) : ViewModel() {
    val mode: GameMode = GameMode.valueOf(checkNotNull(savedStateHandle[ARG_MODE]))
    val level: Level = Level.fromNumber(checkNotNull(savedStateHandle.get<String>(ARG_LEVEL)).toInt())

    private val _state = MutableStateFlow(GameUiState())
    val state = _state.asStateFlow()

    private var engine: GameEngine? = null
    private var timerJob: Job? = null
    private var remainingMs = 0L
    private var questionMs = 0L
    private var paused = false
    private var startedAt = 0L

    init {
        viewModelScope.launch {
            val countries = gameRepository.countries()
            val questions = QuestionGenerator(countries).generate(mode, level)
            if (questions.isEmpty()) {
                _state.update { it.copy(loading = false, noCountries = true) }
                return@launch
            }
            engine = GameEngine(mode, level, questions)
            startedAt = SystemClock.elapsedRealtime()
            _state.update { it.copy(loading = false, countries = countries.associateBy { c -> c.code }) }
            startQuestion()
        }
    }

    fun answer(code: String) {
        val engine = engine ?: return
        val question = engine.currentQuestion
        // Se redondea hacia arriba: responder al instante cuenta todos los segundos.
        val secondsLeft = ((remainingMs + 999) / 1000).toInt()
        engine.answer(code, secondsLeft)?.let { afterAnswer(it, question.type) }
    }

    fun useFiftyFifty() {
        if (engine?.useFiftyFifty() != null) publish()
    }

    fun useExtraTime() {
        if (engine?.useExtraTime() == true) {
            val extra = GameEngine.EXTRA_TIME_SECONDS * 1000L
            remainingMs += extra
            questionMs += extra
            publish()
        }
    }

    fun skip() {
        if (engine?.skip() == true) startQuestion()
    }

    /** La app pasó a segundo plano o se abrió el diálogo de salir: el reloj se detiene. */
    fun pause() {
        paused = true
        timerJob?.cancel()
    }

    fun resume() {
        paused = false
        val engine = engine ?: return
        if (!engine.isFinished && engine.state.lastOutcome == null) startTimer()
    }

    private fun startQuestion() {
        questionMs = level.secondsPerQuestion * 1000L
        remainingMs = questionMs
        publish()
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        if (paused) return
        timerJob = viewModelScope.launch {
            var last = SystemClock.elapsedRealtime()
            while (remainingMs > 0) {
                delay(TICK_MS)
                val now = SystemClock.elapsedRealtime()
                remainingMs = (remainingMs - (now - last)).coerceAtLeast(0)
                last = now
                _state.update { it.copy(remainingMs = remainingMs) }
            }
            val question = engine?.currentQuestion ?: return@launch
            engine?.timeout()?.let { afterAnswer(it, question.type) }
        }
    }

    private fun afterAnswer(outcome: AnswerOutcome, type: QuestionType) {
        timerJob?.cancel()
        publish()
        if (!outcome.isCorrect) {
            viewModelScope.launch { mistakeRepository.recordWrong(outcome.correctCode, type) }
        }
        viewModelScope.launch {
            delay(FEEDBACK_MS) // tiempo para ver el verde/rojo
            val engine = engine ?: return@launch
            if (engine.isFinished) {
                finish(engine)
            } else {
                engine.next()
                startQuestion()
            }
        }
    }

    private fun finish(engine: GameEngine) {
        val durationSec = ((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt()
        lastGameStore.save(engine.result(durationSec))
        _state.update { it.copy(finished = true) }
    }

    private fun publish() {
        _state.update {
            it.copy(game = engine?.state, remainingMs = remainingMs, questionMs = questionMs)
        }
    }

    companion object {
        const val ARG_MODE = "mode"
        const val ARG_LEVEL = "level"
        private const val TICK_MS = 100L
        const val FEEDBACK_MS = 1_000L

        val Factory = viewModelFactory {
            initializer {
                GameViewModel(
                    createSavedStateHandle(),
                    appContainer.gameRepository,
                    appContainer.mistakeRepository,
                    appContainer.lastGameStore,
                )
            }
        }
    }
}
