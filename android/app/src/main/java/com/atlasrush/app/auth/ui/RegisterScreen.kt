package com.atlasrush.app.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlasrush.app.R
import com.atlasrush.app.auth.controller.AuthViewModel

@Composable
fun RegisterScreen(
    onSignedIn: () -> Unit,
    onGoToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.signedIn) { if (state.signedIn) onSignedIn() }

    AuthForm(
        state = state,
        title = R.string.register_title,
        submitLabel = R.string.register_submit,
        switchLabel = R.string.register_go_login,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::register,
        onSwitch = onGoToLogin,
        modifier = modifier,
    )
}
