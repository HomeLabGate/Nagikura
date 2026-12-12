// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.backup

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Backup encryption: PBKDF2-HMAC-SHA256 (210k iterations) + AES-256-GCM.
 * File layout: magic "NKBK1" | salt(16) | iv(12) | ciphertext.
 * A wrong passphrase fails GCM authentication and changes nothing.
 */
object BackupCrypto {
    private val MAGIC = "NKBK1".toByteArray(Charsets.US_ASCII)
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val ITERATIONS = 210_000
    private const val KEY_BITS = 256

    fun encrypt(plain: ByteArray, passphrase: CharArray): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(deriveKey(passphrase, salt), "AES"),
            GCMParameterSpec(128, iv),
        )
        return MAGIC + salt + iv + cipher.doFinal(plain)
    }

    /** Null on wrong passphrase, corrupt file, or unknown format. */
    fun decrypt(bytes: ByteArray, passphrase: CharArray): ByteArray? {
        return try {
            val headerSize = MAGIC.size + SALT_BYTES + IV_BYTES
            if (bytes.size <= headerSize) return null
            if (!bytes.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) return null
            val salt = bytes.copyOfRange(MAGIC.size, MAGIC.size + SALT_BYTES)
            val iv = bytes.copyOfRange(MAGIC.size + SALT_BYTES, headerSize)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                SecretKeySpec(deriveKey(passphrase, salt), "AES"),
                GCMParameterSpec(128, iv),
            )
            cipher.doFinal(bytes.copyOfRange(headerSize, bytes.size))
        } catch (e: Exception) {
            null
        }
    }

    private fun deriveKey(passphrase: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(passphrase, salt, ITERATIONS, KEY_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded
    }
}
