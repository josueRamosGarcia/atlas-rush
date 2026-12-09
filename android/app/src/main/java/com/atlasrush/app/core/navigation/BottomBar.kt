package com.atlasrush.app.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.atlasrush.app.R

enum class Tab(val route: String, @StringRes val label: Int, val icon: ImageVector) {
    PLAY(Routes.HOME, R.string.tab_play, Icons.Filled.SportsEsports),
    RANKING(Routes.RANKING, R.string.tab_ranking, Icons.Filled.Leaderboard),
    ATLAS(Routes.ATLAS, R.string.tab_atlas, Icons.Filled.Public),
    PROFILE(Routes.PROFILE, R.string.tab_profile, Icons.Filled.Person),
}

@Composable
fun BottomBar(currentRoute: String?, onSelect: (Tab) -> Unit) {
    NavigationBar {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
            )
        }
    }
}
