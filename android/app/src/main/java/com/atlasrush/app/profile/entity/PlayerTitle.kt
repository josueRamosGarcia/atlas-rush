package com.atlasrush.app.profile.entity

import androidx.annotation.StringRes
import com.atlasrush.app.R

/** Título del jugador según sus puntos totales (se calcula aquí para poder traducirlo). */
enum class PlayerTitle(val minPoints: Int, @StringRes val label: Int) {
    TOURIST(0, R.string.title_tourist),
    EXPLORER(5_000, R.string.title_explorer),
    CARTOGRAPHER(20_000, R.string.title_cartographer),
    AMBASSADOR(50_000, R.string.title_ambassador),
    ATLAS_MASTER(100_000, R.string.title_atlas_master);

    companion object {
        fun fromPoints(points: Int): PlayerTitle =
            entries.lastOrNull { points >= it.minPoints } ?: TOURIST
    }
}
