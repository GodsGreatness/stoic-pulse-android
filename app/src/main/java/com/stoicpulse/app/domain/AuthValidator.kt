package com.stoicpulse.app.domain

/**
 * Pure-Kotlin input validation for authentication forms so all rules are
 * covered cleanly by fast JVM unit tests without Android framework dependencies.
 */
object AuthValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    sealed interface ValidationResult {
        data object Valid : ValidationResult
        data class Invalid(val message: String) : ValidationResult
    }

    fun validateLogin(email: String, password: String): ValidationResult {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            return ValidationResult.Invalid("Email address is required")
        }
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return ValidationResult.Invalid("Please enter a valid email address")
        }
        if (password.isEmpty()) {
            return ValidationResult.Invalid("Password is required")
        }
        return ValidationResult.Valid
    }

    fun validateRegistration(
        username: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
    ): ValidationResult {
        val cleanName = username.trim()
        val cleanEmail = email.trim()
        val digitsOnly = phone.filter { it.isDigit() }

        return when {
            cleanName.length < 2 ->
                ValidationResult.Invalid("Name must be at least 2 characters")
            cleanEmail.isEmpty() || !EMAIL_REGEX.matches(cleanEmail) ->
                ValidationResult.Invalid("Please enter a valid email address")
            digitsOnly.length < 7 ->
                ValidationResult.Invalid("Phone number must contain at least 7 digits")
            password.length < 6 ->
                ValidationResult.Invalid("Password must be at least 6 characters")
            password != confirmPassword ->
                ValidationResult.Invalid("Passwords do not match")
            else -> ValidationResult.Valid
        }
    }
}
