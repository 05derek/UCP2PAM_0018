package com.example.ternakku.utils

import android.util.Patterns

object Validator {
    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    // Tambahan Clean Code: Fungsi untuk mengecek apakah input hanya berisi angka
    fun isNumeric(input: String): Boolean {
        return input.isEmpty() || input.all { it.isDigit() }
    }
}