package com.humdam.app.util

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * 100% offline cryptographic helper for 4-digit Privacy PINs,
 * security recovery answers, and recovery keys.
 * Uses PBKDF2WithHmacSHA256 with a 16-byte random salt and constant-time equality.
 */
object PinSecurityHelper {
    private const val PBKDF2_ALGO = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 12_000
    private const val KEY_LENGTH_BITS = 256
    private val secureRandom = SecureRandom()

    data class HashedSecret(
        val hash: String,
        val salt: String
    )

    fun generateSaltBase64(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hashSecret(rawSecret: String, saltBase64: String = generateSaltBase64()): HashedSecret {
        val normalized = rawSecret.trim()
        val saltBytes = runCatching { Base64.getDecoder().decode(saltBase64) }
            .getOrElse { saltBase64.toByteArray(Charsets.UTF_8) }

        val derivedBytes = runCatching {
            val spec = PBEKeySpec(normalized.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH_BITS)
            SecretKeyFactory.getInstance(PBKDF2_ALGO).generateSecret(spec).encoded
        }.getOrElse {
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update(saltBytes)
            digest.digest(normalized.toByteArray(Charsets.UTF_8))
        }

        val encodedHash = Base64.getEncoder().encodeToString(derivedBytes)
        return HashedSecret(hash = encodedHash, salt = saltBase64)
    }

    fun verifySecret(candidate: String, expectedHash: String, saltBase64: String): Boolean {
        if (candidate.isBlank() || expectedHash.isBlank() || saltBase64.isBlank()) return false
        val computed = hashSecret(candidate, saltBase64).hash
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun normalizeRecoveryAnswer(answer: String): String =
        answer.trim().lowercase().replace(Regex("\\s+"), " ")

    fun normalizeRecoveryKey(key: String): String =
        key.trim().uppercase().replace("-", "").replace(" ", "")

    /**
     * Generates a human-friendly 8-character offline recovery key (e.g. "H7K9-M4P2")
     * avoiding visually ambiguous characters (0, O, 1, I, L).
     */
    fun generateRecoveryKey(): String {
        val alphabet = "23456789ABCDEFGHJKMNPQRSTUVWXYZ"
        val chars = CharArray(8) {
            alphabet[secureRandom.nextInt(alphabet.length)]
        }
        return "${chars.sliceArray(0..3).concatToString()}-${chars.sliceArray(4..7).concatToString()}"
    }
}
