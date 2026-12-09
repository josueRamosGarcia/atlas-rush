package com.atlasrush.app.core.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.atlasrush.app.AtlasRushApp
import com.atlasrush.app.auth.ui.LoginScreen
import com.atlasrush.app.auth.ui.RegisterScreen
import com.atlasrush.app.countries.ui.AtlasScreen
import com.atlasrush.app.countries.ui.CountryDetailScreen
import com.atlasrush.app.daily.ui.DailyScreen
import com.atlasrush.app.game.entity.GameResult
import com.atlasrush.app.game.entity.Level
import com.atlasrush.app.game.ui.GameScreen
import com.atlasrush.app.game.ui.LevelSelectScreen
import com.atlasrush.app.game.ui.ModeSelectScreen
import com.atlasrush.app.game.ui.ResultScreen
import com.atlasrush.app.game.ui.ReviewScreen
import com.atlasrush.app.home.ui.HomeScreen
import com.atlasrush.app.home.ui.SplashScreen
import com.atlasrush.app.profile.ui.ProfileScreen
import com.atlasrush.app.ranking.ui.RankingScreen
import kotlinx.coroutines.flow.map

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Si la sesión se borra (cerrar sesión o token vencido) se regresa a Login.
    val sessionStore = (LocalContext.current.applicationContext as AtlasRushApp).container.sessionStore
    val loggedOut by remember(sessionStore) { sessionStore.session.map { it == null } }
        .collectAsStateWithLifecycle(initialValue = false)
    LaunchedEffect(loggedOut, currentRoute) {
        if (loggedOut && currentRoute != null && currentRoute !in Routes.PUBLIC) {
            navController.replaceAll(Routes.LOGIN)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (Tab.entries.any { it.route == currentRoute }) {
                BottomBar(currentRoute) { navController.openTab(it) }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onLogin = { navController.replaceAll(Routes.LOGIN) },
                    onHome = { navController.replaceAll(Routes.HOME) },
                )
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    // Se pasa por Splash para descargar los países antes de entrar.
                    onSignedIn = { navController.replaceAll(Routes.SPLASH) },
                    onGoToRegister = { navController.navigate(Routes.REGISTER) { launchSingleTop = true } },
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    onSignedIn = { navController.replaceAll(Routes.SPLASH) },
                    onGoToLogin = { navController.popBackStack() },
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    onCampaign = { navController.navigate(Routes.CAMPAIGN) { launchSingleTop = true } },
                    onDaily = { navController.navigate(Routes.DAILY) { launchSingleTop = true } },
                    onReview = { navController.navigate(Routes.REVIEW) { launchSingleTop = true } },
                    onAtlas = { navController.openTab(Tab.ATLAS) },
                )
            }
            composable(Routes.RANKING) { RankingScreen() }
            composable(Routes.ATLAS) {
                AtlasScreen(onOpenCountry = { navController.navigate(Routes.country(it)) })
            }
            composable(Routes.COUNTRY) {
                CountryDetailScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.PROFILE) { ProfileScreen() }
            composable(Routes.DAILY) {
                DailyScreen(
                    onBack = { navController.popBackStack() },
                    onRanking = { navController.openTab(Tab.RANKING) },
                )
            }

            // Campaña: modo → nivel → partida → resultados.
            composable(Routes.CAMPAIGN) {
                ModeSelectScreen(
                    onSelect = { navController.navigate(Routes.levels(it)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.LEVELS) {
                LevelSelectScreen(
                    onPlay = { level ->
                        val mode = it.arguments?.getString("mode") ?: return@LevelSelectScreen
                        navController.navigate("game/$mode/${level.number}")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.GAME) {
                GameScreen(
                    // La partida sale del historial: "atrás" en resultados vuelve a los niveles.
                    onFinished = {
                        navController.navigate(Routes.RESULT) {
                            popUpTo(Routes.GAME) { inclusive = true }
                        }
                    },
                    onExit = { navController.popBackStack() },
                )
            }
            composable(Routes.RESULT) {
                ResultScreen(
                    onRetry = { navController.playAgain(it, it.level) },
                    onNextLevel = { navController.playAgain(it, Level.fromNumber(it.level.number + 1)) },
                    onHome = { navController.popBackStack(Routes.HOME, inclusive = false) },
                    onLearnMore = { navController.navigate(Routes.country(it)) },
                )
            }
            composable(Routes.REVIEW) {
                ReviewScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

/** Desde resultados abre otra partida y quita los resultados del historial. */
private fun NavController.playAgain(result: GameResult, level: Level) {
    navigate(Routes.game(result.mode, level)) {
        popUpTo(Routes.RESULT) { inclusive = true }
    }
}

/** Navega y borra el historial, para que "atrás" no regrese a la pantalla anterior. */
private fun NavController.replaceAll(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

private fun NavController.openTab(tab: Tab) {
    navigate(tab.route) {
        // El inicio del grafo (Splash) ya no está en el historial: la base de las pestañas es Home.
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
