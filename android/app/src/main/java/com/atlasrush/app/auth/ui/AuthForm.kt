package com.atlasrush.app.auth.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.atlasrush.app.R
import com.atlasrush.app.auth.controller.AuthUiState
import com.atlasrush.app.auth.service.CredentialsError
import com.atlasrush.app.core.network.ApiError
import com.atlasrush.app.core.ui.components.PrimaryButton

/** Formulario compartido por Login y Registro: solo pinta el estado y avisa los eventos. */
@Composable
fun AuthForm(
    state: AuthUiState,
    @StringRes title: Int,
    @StringRes submitLabel: Int,
    @StringRes switchLabel: Int,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSwitch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(
            Icons.Filled.Public,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp),
        )
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = state.username,
            onValueChange = onUsernameChange,
            label = { Text(stringResource(R.string.auth_username)) },
            isError = state.usernameError != null,
            supportingText = state.usernameError?.let { error -> { Text(error.message()) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(R.string.auth_password)) },
            isError = state.passwordError != null,
            supportingText = state.passwordError?.let { error -> { Text(error.message()) } },
            singleLine = true,
            visualTransformation =
                if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = stringResource(R.string.auth_toggle_password),
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            modifier = Modifier.fillMaxWidth(),
        )

        state.requestError?.let { error ->
            Text(
                error.message(),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }

        PrimaryButton(
            text = stringResource(submitLabel),
            onClick = onSubmit,
            loading = state.loading,
        )
        if (state.loading) {
            Text(
                stringResource(R.string.auth_loading_hint),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
        TextButton(onClick = onSwitch, enabled = !state.loading) {
            Text(stringResource(switchLabel))
        }
    }
}

@Composable
private fun CredentialsError.message(): String = stringResource(
    when (this) {
        CredentialsError.USERNAME_EMPTY -> R.string.error_username_empty
        CredentialsError.USERNAME_FORMAT -> R.string.error_username_format
        CredentialsError.PASSWORD_EMPTY -> R.string.error_password_empty
        CredentialsError.PASSWORD_SHORT -> R.string.error_password_short
        CredentialsError.PASSWORD_LONG -> R.string.error_password_long
    }
)

@Composable
private fun ApiError.message(): String = stringResource(
    when (this) {
        ApiError.NoConnection -> R.string.error_no_connection
        ApiError.Unexpected -> R.string.error_unexpected
        is ApiError.Http -> when {
            code == 401 -> R.string.error_bad_credentials
            code == 409 -> R.string.error_username_taken
            code == 422 -> R.string.error_invalid_data
            code >= 500 -> R.string.error_server_unavailable
            else -> R.string.error_unexpected
        }
    }
)
