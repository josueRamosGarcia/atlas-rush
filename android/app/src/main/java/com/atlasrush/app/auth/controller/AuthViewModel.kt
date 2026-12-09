package com.atlasrush.app.auth.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.atlasrush.app.auth.repository.AuthRepository
import com.atlasrush.app.auth.service.CredentialsCheck
import com.atlasrush.app.auth.service.CredentialsError
import com.atlasrush.app.auth.service.CredentialsValidator
import com.atlasrush.app.core.di.appContainer
import com.atlasrush.app.core.network.ApiError
import com.atlasrush.app.core.network.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val username: String = "",
    val password: String = "",
    val usernameError: CredentialsError? = null,
    val passwordError: CredentialsError? = null,
    val requestError: ApiError? = null,
    val loading: Boolean = false,
    val signedIn: Boolean = false,
)

/** Lo usan Login y Registro; cada pantalla tiene su propia copia. */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state = _state.asStateFlow()

    fun onUsernameChange(value: String) =
        _state.update { it.copy(username = value.trim(), usernameError = null, requestError = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, requestError = null) }

    fun login() = submit(CredentialsValidator::forLogin, repository::login)

    fun register() = submit(CredentialsValidator::forRegister, repository::register)

    private fun submit(
        validate: (String, String) -> CredentialsCheck,
        send: suspend (String, String) -> ApiResult<Unit>,
    ) {
        val current = _state.value
        if (current.loading) return

        val check = validate(current.username, current.password)
        _state.update { it.copy(usernameError = check.username, passwordError = check.password) }
        if (!check.isValid) return

        _state.update { it.copy(loading = true, requestError = null) }
        viewModelScope.launch {
            when (val result = send(current.username, current.password)) {
                is ApiResult.Success -> _state.update { it.copy(signedIn = true) }
                is ApiResult.Failure ->
                    _state.update { it.copy(loading = false, requestError = result.error) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { AuthViewModel(appContainer.authRepository) }
        }
    }
}
