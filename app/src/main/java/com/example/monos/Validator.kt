package com.example.monos

object Validator {

    // Test 1 y 2: Validar formato de email
    fun isEmailValid(email: String): Boolean {
        // Regla simple: no vacío y tiene un @
        return email.isNotEmpty() && email.contains("@")
    }

    // Test 3 y 4: Validar contraseña segura
    fun isPasswordValid(password: String): Boolean {
        // Regla: Al menos 6 caracteres
        return password.length >= 6
    }

    // Test 5: Validar texto genérico (para el título del producto)
    fun isTextValid(text: String): Boolean {
        return text.isNotBlank()
    }
}