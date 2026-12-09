package com.atlasrush.app.core

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Evita que un texto exista en español pero falte en inglés (o al revés). */
class StringsParityTest {

    private fun keys(path: String): Set<String> {
        val file = File(path)
        assertTrue("No existe $path", file.exists())
        return Regex("""<(?:string|plurals)\s+name="([^"]+)"""")
            .findAll(file.readText()).map { it.groupValues[1] }.toSet()
    }

    @Test
    fun spanishAndEnglishHaveTheSameKeys() {
        val es = keys("src/main/res/values/strings.xml")
        val en = keys("src/main/res/values-en/strings.xml")
        assertEquals("Faltan en inglés", emptySet<String>(), es - en)
        assertEquals("Sobran en inglés", emptySet<String>(), en - es)
    }
}
