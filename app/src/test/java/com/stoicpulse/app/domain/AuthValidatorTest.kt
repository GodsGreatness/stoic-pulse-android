package com.stoicpulse.app.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun `valid registration passes`() {
        val result = AuthValidator.validateRegistration(
            username = "Marcus Aurelius",
            email = "marcus@rome.org",
            phone = "024-555-0194",
            password = "virtue123",
            confirmPassword = "virtue123",
        )
        assertTrue(result is AuthValidator.ValidationResult.Valid)
    }

    @Test
    fun `mismatched passwords fail registration`() {
        val result = AuthValidator.validateRegistration(
            username = "Seneca",
            email = "seneca@stoic.dev",
            phone = "0245550100",
            password = "secret12",
            confirmPassword = "secret99",
        )
        assertTrue(result is AuthValidator.ValidationResult.Invalid)
    }

    @Test
    fun `invalid email fails login`() {
        val result = AuthValidator.validateLogin(email = "not-an-email", password = "password123")
        assertTrue(result is AuthValidator.ValidationResult.Invalid)
    }

    @Test
    fun `short phone fails registration`() {
        val result = AuthValidator.validateRegistration(
            username = "Epictetus",
            email = "epictetus@stoic.dev",
            phone = "1234",
            password = "password123",
            confirmPassword = "password123",
        )
        assertTrue(result is AuthValidator.ValidationResult.Invalid)
    }
}
