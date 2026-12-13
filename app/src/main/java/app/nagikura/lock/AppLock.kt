// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.lock

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** PIN storage as a salted PBKDF2 hash; the PIN itself is never stored. */
object PinHasher {
    private const val ITERATIONS = 120_000

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hash(pin: String, saltHex: String): String {
        val salt = saltHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, 256)
        val encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded
        return encoded.joinToString("") { "%02x".format(it) }
    }

    fun verify(pin: String, saltHex: String, expectedHash: String): Boolean {
        if (saltHex.isEmpty() || expectedHash.isEmpty()) return false
        val actual = hash(pin, saltHex)
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.US_ASCII),
            expectedHash.toByteArray(Charsets.US_ASCII),
        )
    }
}

/** Lock timing: lock when the app was left longer than the chosen delay. */
object LockTiming {
    fun shouldLock(
        lockEnabled: Boolean,
        lastBackgroundAtMillis: Long,
        nowMillis: Long,
        delayMinutes: Int,
        alreadyUnlockedThisSession: Boolean,
    ): Boolean {
        if (!lockEnabled) return false
        if (!alreadyUnlockedThisSession) return true
        if (lastBackgroundAtMillis <= 0) return false
        val delayMillis = delayMinutes.coerceAtLeast(0) * 60_000L
        return nowMillis - lastBackgroundAtMillis >= delayMillis
    }
}
