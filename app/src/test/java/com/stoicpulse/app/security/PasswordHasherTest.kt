package com.stoicpulse.app.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `hashPassword creates unique random salt per invocation`() {
        val first = PasswordHasher.hashPassword("stoic123")
        val second = PasswordHasher.hashPassword("stoic123")

        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.hash, second.hash)
    }

    @Test
    fun `verifyPassword validates correct password and rejects wrong password`() {
        val hashed = PasswordHasher.hashPassword("meditations42")

        assertTrue(PasswordHasher.verifyPassword("meditations42", hashed.hash, hashed.salt))
        assertFalse(PasswordHasher.verifyPassword("wrongpass", hashed.hash, hashed.salt))
        assertFalse(PasswordHasher.verifyPassword("", hashed.hash, hashed.salt))
    }

    @Test
    fun `verifyPassword returns false for corrupted base64 salt`() {
        val hashed = PasswordHasher.hashPassword("philosopher")
        assertFalse(PasswordHasher.verifyPassword("philosopher", hashed.hash, "not_valid_base64!!"))
    }
}
