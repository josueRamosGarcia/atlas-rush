package com.atlasrush.app.profile.entity

import com.atlasrush.app.R
import kotlinx.serialization.Serializable

/** Logro desbloqueado, tal como lo manda `/players/me/achievements`. */
@Serializable
data class AchievementDto(val code: String)

/** Los 6 logros del juego (el código es el mismo que usa el servidor). */
enum class AchievementType(val code: String, val title: Int, val description: Int) {
    FIRST_GAME("FIRST_GAME", R.string.ach_first_game, R.string.ach_first_game_desc),
    PERFECT_LEVEL("PERFECT_LEVEL", R.string.ach_perfect_level, R.string.ach_perfect_level_desc),
    COMBO_10("COMBO_10", R.string.ach_combo_10, R.string.ach_combo_10_desc),
    DAILY_DONE("DAILY_DONE", R.string.ach_daily_done, R.string.ach_daily_done_desc),
    POINTS_1000("POINTS_1000", R.string.ach_points_1000, R.string.ach_points_1000_desc),
    WORLD_EXPLORER("WORLD_EXPLORER", R.string.ach_world_explorer, R.string.ach_world_explorer_desc),
}
