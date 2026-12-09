package com.atlasrush.app.auth.service

enum class CredentialsError { USERNAME_EMPTY, USERNAME_FORMAT, PASSWORD_EMPTY, PASSWORD_SHORT, PASSWORD_LONG }

data class CredentialsCheck(
    val username: CredentialsError? = null,
    val password: CredentialsError? = null,
) {
    val isValid: Boolean get() = username == null && password == null
}

/** Revisa los datos en el celular con las mismas reglas que la API. */
object CredentialsValidator {
    private val USERNAME = Regex("^[a-zA-Z0-9_]{3,20}$")
    private const val MIN_PASSWORD = 6
    private const val MAX_PASSWORD_BYTES = 72 // límite de bcrypt en el servidor

    fun forLogin(username: String, password: String) = CredentialsCheck(
        username = CredentialsError.USERNAME_EMPTY.takeIf { username.isBlank() },
        password = CredentialsError.PASSWORD_EMPTY.takeIf { password.isEmpty() },
    )

    fun forRegister(username: String, password: String) = CredentialsCheck(
        username = CredentialsError.USERNAME_FORMAT.takeUnless { USERNAME.matches(username) },
        password = when {
            password.length < MIN_PASSWORD -> CredentialsError.PASSWORD_SHORT
            password.toByteArray().size > MAX_PASSWORD_BYTES -> CredentialsError.PASSWORD_LONG
            else -> null
        },
    )
}
