package com.stoicpulse.app.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic password hashing utility backed by PBKDF2WithHmacSHA256.
 * Uses per-user random salts, API-24-compatible pure-Kotlin Base64 encoding,
 * and constant-time comparison via [MessageDigest.isEqual].
 */
object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    private const val BASE64_ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    private val BASE64_DECODE_TABLE = IntArray(128) { -1 }.apply {
        BASE64_ALPHABET.forEachIndexed { index, ch -> this[ch.code] = index }
    }

    data class HashedPassword(
        val hash: String,
        val salt: String,
    )

    fun hashPassword(plainPassword: String): HashedPassword {
        require(plainPassword.isNotEmpty()) { "Password must not be empty" }
        val saltBytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(saltBytes)
        val derived = deriveKey(plainPassword.toCharArray(), saltBytes)
        return HashedPassword(
            hash = encodeBase64(derived),
            salt = encodeBase64(saltBytes),
        )
    }

    fun verifyPassword(
        plainPassword: String,
        expectedHash: String,
        saltBase64: String,
    ): Boolean {
        if (plainPassword.isEmpty() || expectedHash.isBlank() || saltBase64.isBlank()) {
            return false
        }
        return try {
            val saltBytes = decodeBase64(saltBase64)
            val expectedBytes = decodeBase64(expectedHash)
            val actualBytes = deriveKey(plainPassword.toCharArray(), saltBytes)
            MessageDigest.isEqual(expectedBytes, actualBytes)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun deriveKey(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encodeBase64(data: ByteArray): String {
        val out = StringBuilder(((data.size + 2) / 3) * 4)
        var i = 0
        while (i < data.size) {
            val b0 = data[i].toInt() and 0xFF
            val hasB1 = i + 1 < data.size
            val hasB2 = i + 2 < data.size
            val b1 = if (hasB1) data[i + 1].toInt() and 0xFF else 0
            val b2 = if (hasB2) data[i + 2].toInt() and 0xFF else 0

            val triple = (b0 shl 16) or (b1 shl 8) or b2
            out.append(BASE64_ALPHABET[(triple shr 18) and 0x3F])
            out.append(BASE64_ALPHABET[(triple shr 12) and 0x3F])
            out.append(if (hasB1) BASE64_ALPHABET[(triple shr 6) and 0x3F] else '=')
            out.append(if (hasB2) BASE64_ALPHABET[triple and 0x3F] else '=')
            i += 3
        }
        return out.toString()
    }

    private fun decodeBase64(input: String): ByteArray {
        val clean = input.trim()
        if (clean.isEmpty() || clean.length % 4 != 0) {
            throw IllegalArgumentException("Invalid Base64 length")
        }
        val padding = clean.takeLastWhile { it == '=' }.length
        if (padding > 2) {
            throw IllegalArgumentException("Invalid Base64 padding")
        }
        val expectedLength = (clean.length / 4) * 3 - padding
        val result = ByteArray(expectedLength)
        var outIndex = 0

        for (i in clean.indices step 4) {
            val c0 = decodeChar(clean[i])
            val c1 = decodeChar(clean[i + 1])
            val c2Char = clean[i + 2]
            val c3Char = clean[i + 3]

            val c2 = if (c2Char == '=' && i + 4 == clean.length) 0 else decodeChar(c2Char)
            val c3 = if (c3Char == '=' && i + 4 == clean.length) 0 else decodeChar(c3Char)

            val triple = (c0 shl 18) or (c1 shl 12) or (c2 shl 6) or c3
            result[outIndex++] = ((triple shr 16) and 0xFF).toByte()
            if (outIndex < expectedLength) result[outIndex++] = ((triple shr 8) and 0xFF).toByte()
            if (outIndex < expectedLength) result[outIndex++] = (triple and 0xFF).toByte()
        }
        return result
    }

    private fun decodeChar(ch: Char): Int {
        val code = ch.code
        val decoded = if (code < 128) BASE64_DECODE_TABLE[code] else -1
        if (decoded < 0) {
            throw IllegalArgumentException("Invalid Base64 character: $ch")
        }
        return decoded
    }
}
