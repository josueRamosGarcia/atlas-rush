package com.atlasrush.app.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.auth.service.StartDestination
import com.atlasrush.app.core.ui.components.ErrorView
import com.atlasrush.app.core.ui.components.LoadingView
import com.atlasrush.app.home.controller.SplashViewModel

@Composable
fun SplashScreen(
    onLogin: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.destination) {
        when (state.destination) {
            StartDestination.LOGIN -> onLogin()
            StartDestination.HOME -> onHome()
            StartDestination.NEEDS_CONNECTION, null -> Unit
        }
    }

    if (state.destination == StartDestination.NEEDS_CONNECTION) {
        ErrorView(
            message = stringResource(R.string.splash_needs_connection),
            onRetry = viewModel::start,
            modifier = modifier,
        )
    } else {
        LoadingView(
            message = stringResource(
                if (state.wakingServer) R.string.splash_waking_server else R.string.splash_loading
            ),
            modifier = modifier,
        )
    }
}
