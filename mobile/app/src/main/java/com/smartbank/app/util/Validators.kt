package com.smartbank.app.util

import android.util.Patterns

object Validators {
    fun isEmailValid(email: String) = Patterns.EMAIL_ADDRESS.matcher(email).matches()
    fun isPasswordValid(password: String) = password.length >= 6

    /** "120,5" ou "120.5" -> 120.5 ; null si invalide ou <= 0 */
    fun parseAmount(text: String): Double? =
        text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }
}
