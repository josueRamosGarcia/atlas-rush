package com.atlasrush.app.game.entity

/** Qué se pregunta. Los nombres coinciden con los de la API. */
enum class QuestionType {
    /** Se ve una bandera y se elige el país. */
    FLAG_TO_COUNTRY,

    /** Se ve un país y se elige su capital. */
    COUNTRY_TO_CAPITAL,

    /** Se ve un país y se elige su bandera. */
    COUNTRY_TO_FLAG,
}

/** Modo de juego. [questionType] es null en Mixto: cada pregunta toma un tipo al azar. */
enum class GameMode(val questionType: QuestionType?) {
    FLAG_TO_COUNTRY(QuestionType.FLAG_TO_COUNTRY),
    COUNTRY_TO_CAPITAL(QuestionType.COUNTRY_TO_CAPITAL),
    COUNTRY_TO_FLAG(QuestionType.COUNTRY_TO_FLAG),
    MIXED(null),
}

/** Los 6 niveles de la campaña (§1.4). [region] es null en "Mundo" (todas las regiones). */
enum class Level(val number: Int, val region: String?, val secondsPerQuestion: Int) {
    AMERICAS(1, "Americas", 15),
    EUROPE(2, "Europe", 13),
    ASIA(3, "Asia", 12),
    AFRICA(4, "Africa", 11),
    OCEANIA(5, "Oceania", 10),
    WORLD(6, null, 8);

    companion object {
        fun fromNumber(number: Int): Level = entries.first { it.number == number }
    }
}

/**
 * Una pregunta. La respuesta correcta y las 4 opciones son códigos de país ("MX");
 * la pantalla decide si pinta nombre, capital o bandera según el [type].
 */
data class Question(
    val type: QuestionType,
    val answerCode: String,
    val options: List<String>,
)

/** Lo que pasó al responder (o al acabarse el tiempo: [selectedCode] = null). */
data class AnswerOutcome(
    val selectedCode: String?,
    val correctCode: String,
    val isCorrect: Boolean,
    val pointsEarned: Int,
)

/** Foto del estado de la partida que la pantalla puede pintar. */
data class GameState(
    val question: Question,
    /** Número de la pregunta actual, empezando en 1. */
    val questionNumber: Int,
    val totalQuestions: Int,
    val lives: Int,
    val points: Int,
    /** Aciertos seguidos hasta ahora. */
    val streak: Int,
    /** Multiplicador que tendrá el próximo acierto. */
    val multiplier: Int,
    val maxCombo: Int,
    val correct: Int,
    val wrong: Int,
    /** Opciones quitadas por el 50/50 en la pregunta actual. */
    val removedOptions: Set<String>,
    val fiftyFiftyUsed: Boolean,
    val extraTimeUsed: Boolean,
    val skipUsed: Boolean,
    /** Respuesta que se está mostrando en verde/rojo; mientras no sea null hay que llamar a next(). */
    val lastOutcome: AnswerOutcome?,
    val isFinished: Boolean,
    val isGameOver: Boolean,
)

/** Resumen de una partida terminada (lo que se guarda y se envía a la API). */
data class GameResult(
    val mode: GameMode,
    val level: Level,
    val correct: Int,
    val total: Int,
    val points: Int,
    val maxCombo: Int,
    val stars: Int,
    val gameOver: Boolean,
    val durationSec: Int,
    /** Preguntas falladas (para "Aprender más" y para el repaso). */
    val missed: List<Question>,
)
