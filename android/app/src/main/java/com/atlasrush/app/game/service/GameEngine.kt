package com.atlasrush.app.game.service

import com.atlasrush.app.game.entity.AnswerOutcome
import com.atlasrush.app.game.entity.GameMode
import com.atlasrush.app.game.entity.GameResult
import com.atlasrush.app.game.entity.GameState
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.entity.Question
import com.atlasrush.app.game.service.ScoreCalculator.LIVES
import com.atlasrush.app.game.service.ScoreCalculator.QUESTIONS_PER_GAME
import kotlin.random.Random

/**
 * Motor de una partida de campaña: Kotlin puro, sin nada de Android, para poder probarlo.
 * No lleva el reloj: el ViewModel cuenta el tiempo y avisa con [answer] o [timeout].
 *
 * Flujo: [answer]/[timeout] → la pantalla pinta [GameState.lastOutcome] → [next].
 * Si la respuesta termina la partida, [isFinished] se vuelve true de inmediato y ya no hay [next].
 *
 * @param questions las preguntas de la partida; las que sobren después de [questionsPerGame]
 *   quedan de reserva para el comodín "Saltar".
 */
class GameEngine(
    private val mode: GameMode,
    private val level: Level,
    questions: List<Question>,
    private val questionsPerGame: Int = QUESTIONS_PER_GAME,
    private val random: Random = Random.Default,
) {
    private val playable = questions.take(questionsPerGame).toMutableList()
    private val reserve = ArrayDeque(questions.drop(questionsPerGame))
    private val missed = mutableListOf<Question>()

    private var index = 0
    private var lives = LIVES
    private var points = 0
    private var streak = 0
    private var maxCombo = 0
    private var correct = 0
    private var wrong = 0
    private var removedOptions = emptySet<String>()
    private var fiftyFiftyUsed = false
    private var extraTimeUsed = false
    private var skipUsed = false
    private var lastOutcome: AnswerOutcome? = null

    var isFinished = false
        private set
    var isGameOver = false
        private set

    init {
        require(playable.isNotEmpty()) { "Una partida necesita al menos una pregunta" }
    }

    val currentQuestion: Question get() = playable[index]

    /** Hay una respuesta en pantalla esperando a que se llame a [next]. */
    private val waitingForNext: Boolean get() = lastOutcome != null

    val state: GameState
        get() = GameState(
            question = currentQuestion,
            questionNumber = index + 1,
            totalQuestions = playable.size,
            lives = lives,
            points = points,
            streak = streak,
            multiplier = ScoreCalculator.multiplier(streak),
            maxCombo = maxCombo,
            correct = correct,
            wrong = wrong,
            removedOptions = removedOptions,
            fiftyFiftyUsed = fiftyFiftyUsed,
            extraTimeUsed = extraTimeUsed,
            skipUsed = skipUsed,
            lastOutcome = lastOutcome,
            isFinished = isFinished,
            isGameOver = isGameOver,
        )

    /** Responde la pregunta actual. Devuelve null si ahora no se puede responder. */
    fun answer(code: String, secondsLeft: Int): AnswerOutcome? = resolve(code, secondsLeft)

    /** Se acabó el tiempo: cuenta como error. */
    fun timeout(): AnswerOutcome? = resolve(selectedCode = null, secondsLeft = 0)

    private fun resolve(selectedCode: String?, secondsLeft: Int): AnswerOutcome? {
        if (isFinished || waitingForNext) return null
        val question = currentQuestion
        val isCorrect = selectedCode == question.answerCode
        var earned = 0

        if (isCorrect) {
            earned = ScoreCalculator.pointsFor(secondsLeft, streak, level)
            points += earned
            correct++
            streak++
            maxCombo = maxOf(maxCombo, streak)
        } else {
            wrong++
            lives--
            streak = 0 // un error reinicia la racha
            missed += question
        }

        val outcome = AnswerOutcome(selectedCode, question.answerCode, isCorrect, earned)
        lastOutcome = outcome
        if (lives == 0) {
            isFinished = true
            isGameOver = true
        } else if (index == playable.lastIndex) {
            isFinished = true
        }
        return outcome
    }

    /** Pasa a la siguiente pregunta después de mostrar la respuesta. */
    fun next() {
        if (isFinished || !waitingForNext) return
        lastOutcome = null
        removedOptions = emptySet()
        index++
    }

    /** Comodín 50/50: quita 2 opciones incorrectas. Devuelve las quitadas, o null si no se puede. */
    fun useFiftyFifty(): Set<String>? {
        if (fiftyFiftyUsed || !canUseLifeline()) return null
        fiftyFiftyUsed = true
        removedOptions = currentQuestion.options
            .filter { it != currentQuestion.answerCode }
            .shuffled(random)
            .take(2)
            .toSet()
        return removedOptions
    }

    /** Comodín +5 s. El ViewModel suma los segundos al reloj si esto devuelve true. */
    fun useExtraTime(): Boolean {
        if (extraTimeUsed || !canUseLifeline()) return false
        extraTimeUsed = true
        return true
    }

    /** Comodín Saltar: cambia la pregunta por otra; no quita vida, no da puntos ni corta la racha. */
    fun skip(): Boolean {
        if (skipUsed || !canUseLifeline() || reserve.isEmpty()) return false
        skipUsed = true
        playable[index] = reserve.removeFirst()
        removedOptions = emptySet()
        return true
    }

    private fun canUseLifeline(): Boolean = !isFinished && !waitingForNext

    /** Resumen final. Solo tiene sentido cuando [isFinished] es true. */
    fun result(durationSec: Int): GameResult {
        val total = correct + wrong
        return GameResult(
            mode = mode,
            level = level,
            correct = correct,
            total = total,
            points = points,
            maxCombo = maxCombo,
            stars = ScoreCalculator.stars(correct, total, isGameOver),
            gameOver = isGameOver,
            durationSec = durationSec,
            missed = missed.toList(),
        )
    }

    companion object {
        const val EXTRA_TIME_SECONDS = 5
    }
}
