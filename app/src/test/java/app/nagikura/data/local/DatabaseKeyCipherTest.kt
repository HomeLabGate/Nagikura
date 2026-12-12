// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.KeyGenerator
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class DatabaseKeyCipherTest {
    private val wrappingKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val cipher = DatabaseKeyCipher(wrappingKey)

    @Test
    fun generatedKeysHaveExpectedSizeAndAreRandom() {
        val random = SecureRandom()
        val first = DatabaseKeyCipher.generateDatabaseKey(random)
        val second = DatabaseKeyCipher.generateDatabaseKey(random)

        assertEquals(32, first.size)
        assertEquals(32, second.size)
        assertFalse(first.contentEquals(second))
    }

    @Test
    fun wrapAndUnwrapRoundTripUsesFreshIv() {
        val databaseKey = DatabaseKeyCipher.generateDatabaseKey()

        val first = cipher.wrap(databaseKey)
        val second = cipher.wrap(databaseKey)

        assertFalse(first.contentEquals(second))
        assertArrayEquals(databaseKey, cipher.unwrap(first))
        assertArrayEquals(databaseKey, cipher.unwrap(second))
    }

    @Test
    fun unwrapRejectsTamperedCiphertext() {
        val wrapped = cipher.wrap(DatabaseKeyCipher.generateDatabaseKey())
        wrapped[wrapped.lastIndex] = (wrapped.last().toInt() xor 1).toByte()

        assertThrows(AEADBadTagException::class.java) { cipher.unwrap(wrapped) }
    }

    @Test
    fun unwrapRejectsUnsupportedVersion() {
        val wrapped = cipher.wrap(DatabaseKeyCipher.generateDatabaseKey())
        wrapped[0] = 2

        assertThrows(IllegalArgumentException::class.java) { cipher.unwrap(wrapped) }
    }
}
