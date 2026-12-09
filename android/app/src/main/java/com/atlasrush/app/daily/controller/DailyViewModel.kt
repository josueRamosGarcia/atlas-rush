package com.atlasrush.app.daily.controller

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.core.network.ApiError
import com.atlasrush.app.core.network.ApiResult
import com.atlasrush.app.countries.entity.CountryEntity
import com.atlasrush.app.daily.entity.DailySubmitResponseDto
import com.atlasrush.app.daily.repository.DailyLoad
import com.atlasrush.app.daily.repository.DailyRepository
import com.atlasrush.app.daily.service.DailyRun
import com.atlasrush.app.game.controller.GameViewModel
import com.atlasrush.app.game.entity.AnswerOutcome
import com.atlasrush.app.game.entity.Question
import com.atlasrush.app.game.repository.GameRepository
import com.atlasrush.app.game.repository.MistakeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Qué muestra la pantalla del reto. */
enum class DailyPhase { LOADING, ERROR, ALREADY_PLAYED, PLAYING, SUBMITTING, SUBMIT_ERROR, DONE, EXPIRED }

data class DailyUiState(
    val phase: DailyPhase = DailyPhase.LOADING,
    val countries: Map<String, CountryEntity> = emptyMap(),
    val question: Question? = null,
    val questionNumber: Int = 1,
    val totalQuestions: Int = 10,
    val points: Int = 0,
    val streak: Int = 0,
    val multiplier: Int = 1,
    val outcome: AnswerOutcome? = null,
    val remainingMs: Long = 0,
    val questionMs: Long = 1,
    val correct: Int = 0,
    val result: DailySubmitResponseDto? = null,
)

/** Controla el reto diario: carga las preguntas, lleva el reloj y envía las respuestas al servidor. */
class DailyViewModel(
    private val dailyRepository: DailyRepository,
    private val gameRepository: GameRepository,
    private val mistakeRepository: MistakeRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(DailyUiState())
    val state = _state.asStateFlow()

    private var run: DailyRun? = null
    private var timerJob: Job? = null
    private var remainingMs = 0L
    private var questionMs = 0L
    private var paused = false

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(phase = DailyPhase.LOADING) }
        viewModelScope.launch {
            when (val result = dailyRepository.load()) {
                is ApiResult.Failure -> _state.update { it.copy(phase = DailyPhase.ERROR) }
                is ApiResult.Success -> when (val load = result.data) {
                    DailyLoad.AlreadyPlayed -> _state.update { it.copy(phase = DailyPhase.ALREADY_PLAYED) }
                    is DailyLoad.Playable -> {
                        val countries = gameRepository.countries().associateBy { it.code }
                        val challenge = load.challenge
                        // Sin los países en el celular no se pueden pintar las opciones.
                        if (challenge.questions.size < 1 || challenge.questions.any { q -> q.question.options.any { it !in countries } }) {
                            _state.update { it.copy(phase = DailyPhase.ERROR) }
                            return@launch
                        }
                        run = DailyRun(challenge)
                        _state.update { it.copy(countries = countries, totalQuestions = challenge.questions.size) }
                        startQuestion()
                    }
                }
            }
        }
    }

    fun answer(code: String) {
        val run = run ?: return
        if (_state.value.phase != DailyPhase.PLAYING || _state.value.outcome != null) return
        // Se redondea hacia arriba: responder al instante cuenta todos los segundos.
        val secondsLeft = ((remainingMs + 999) / 1000).toInt()
        val question = run.currentQuestion.question
        run.answer(code, secondsLeft)?.let { afterAnswer(it, question) }
    }

    fun pause() {
        paused = true
        timerJob?.cancel()
    }

    fun resume() {
        paused = false
        if (_state.value.phase == DailyPhase.PLAYING && _state.value.outcome == null && run?.isFinished == false) {
            startTimer()
        }
    }

    fun retrySubmit() = submit()

    private fun startQuestion() {
        val run = run ?: return
        val current = run.currentQuestion.question
        questionMs = run.secondsPerQuestion * 1000L
        remainingMs = questionMs
        _state.update {
            it.copy(
                phase = DailyPhase.PLAYING,
                question = current,
                questionNumber = run.index + 1,
                outcome = null,
                points = run.points,
                streak = run.streak,
                multiplier = run.multiplier,
                correct = run.correct,
                remainingMs = remainingMs,
                questionMs = questionMs,
            )
        }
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
            val run = run ?: return@launch
            val question = run.currentQuestion.question
            run.answer(null, 0)?.let { afterAnswer(it, question) }
        }
    }

    private fun afterAnswer(outcome: AnswerOutcome, question: Question) {
        timerJob?.cancel()
        val run = run ?: return
        _state.update {
            it.copy(outcome = outcome, points = run.points, streak = run.streak, correct = run.correct)
        }
        if (!outcome.isCorrect) {
            viewModelScope.launch { mistakeRepository.recordWrong(outcome.correctCode, question.type) }
        }
        viewModelScope.launch {
            delay(FEEDBACK_MS)
            if (run.isFinished) submit() else startQuestion()
        }
    }

    private fun submit() {
        val run = run ?: return
        _state.update { it.copy(phase = DailyPhase.SUBMITTING) }
        viewModelScope.launch {
            when (val result = dailyRepository.submit(run.answers)) {
                is ApiResult.Success -> _state.update { it.copy(phase = DailyPhase.DONE, result = result.data) }
                is ApiResult.Failure -> {
                    val code = (result.error as? ApiError.Http)?.code
                    val phase = when (code) {
                        409 -> DailyPhase.ALREADY_PLAYED
                        400 -> DailyPhase.EXPIRED // pasó la medianoche UTC: el reto ya es otro
                        else -> DailyPhase.SUBMIT_ERROR
                    }
                    _state.update { it.copy(phase = phase) }
                }
            }
        }
    }

    companion object {
        private const val TICK_MS = 100L
        private const val FEEDBACK_MS = GameViewModel.FEEDBACK_MS

        val Factory = viewModelFactory {
            initializer {
                DailyViewModel(
                    appContainer.dailyRepository,
                    appContainer.gameRepository,
                    appContainer.mistakeRepository,
                )
            }
        }
    }
}
