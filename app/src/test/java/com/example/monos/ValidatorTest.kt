package com.example.monos

import org.junit.Test
import org.junit.Assert.* // Importamos las herramientas de afirmación

class ValidatorTest {

    // TEST 1: Verificar que un email correcto pase
    @Test
    fun email_isCorrect_ReturnsTrue() {
        val email = "test@monos.com"
        val resultado = Validator.isEmailValid(email)
        assertTrue("El email debería ser válido", resultado)
    }

    // TEST 2: Verificar que un email sin arroba falle
    @Test
    fun email_withoutAt_ReturnsFalse() {
        val email = "testmonos.com"
        val resultado = Validator.isEmailValid(email)
        assertFalse("El email sin @ debería ser inválido", resultado)
    }

    // TEST 3: Verificar que una contraseña corta falle
    @Test
    fun password_tooShort_ReturnsFalse() {
        val pass = "123"
        val resultado = Validator.isPasswordValid(pass)
        assertFalse("La contraseña corta debería fallar", resultado)
    }

    // TEST 4: Verificar que una contraseña larga pase
    @Test
    fun password_longEnough_ReturnsTrue() {
        val pass = "123456"
        val resultado = Validator.isPasswordValid(pass)
        assertTrue("La contraseña de 6 chars debería pasar", resultado)
    }

    // TEST 5: Verificar que el título no esté vacío (espacios en blanco)
    @Test
    fun title_onlySpaces_ReturnsFalse() {
        val titulo = "   "
        val resultado = Validator.isTextValid(titulo)
        assertFalse("El título con solo espacios debería ser inválido", resultado)
    }
}