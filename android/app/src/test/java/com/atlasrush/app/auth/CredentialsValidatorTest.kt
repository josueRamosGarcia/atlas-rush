package com.atlasrush.app.auth

import com.atlasrush.app.auth.service.CredentialsError
import com.atlasrush.app.auth.service.CredentialsValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialsValidatorTest {
    @Test
    fun registroValido() {
        assertTrue(CredentialsValidator.forRegister("ana_23", "secreto").isValid)
    }

    @Test
    fun usuarioConFormatoInvalido() {
        for (username in listOf("ab", "a".repeat(21), "con espacio", "añoñ")) {
            val check = CredentialsValidator.forRegister(username, "secreto")
            assertEquals(username, CredentialsError.USERNAME_FORMAT, check.username)
        }
    }

    @Test
    fun contrasenaCortaOLarga() {
        assertEquals(
            CredentialsError.PASSWORD_SHORT,
            CredentialsValidator.forRegister("ana", "12345").password,
        )
        // 37 letras "ñ" son 74 bytes: pasan de los 72 que admite el servidor.
        assertEquals(
            CredentialsError.PASSWORD_LONG,
            CredentialsValidator.forRegister("ana", "ñ".repeat(37)).password,
        )
    }

    @Test
    fun loginSoloExigeQueNoEsteVacio() {
        assertTrue(CredentialsValidator.forLogin("a", "1").isValid)
        val check = CredentialsValidator.forLogin("", "")
        assertEquals(CredentialsError.USERNAME_EMPTY, check.username)
        assertEquals(CredentialsError.PASSWORD_EMPTY, check.password)
    }
}
