// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal class DatabaseKeyCipher(private val secretKey: SecretKey) {
    fun wrap(databaseKey: ByteArray): ByteArray {
        require(databaseKey.size == DATABASE_KEY_SIZE) { "Invalid database key size" }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val encryptedKey = cipher.doFinal(databaseKey)
        return byteArrayOf(FORMAT_VERSION, cipher.iv.size.toByte()) + cipher.iv + encryptedKey
    }

    fun unwrap(wrappedKey: ByteArray): ByteArray {
        require(wrappedKey.size == WRAPPED_KEY_SIZE) { "Invalid wrapped key size" }
        require(wrappedKey[0] == FORMAT_VERSION) { "Unsupported wrapped key version" }
        require(wrappedKey[1].toInt() == GCM_IV_SIZE) { "Invalid wrapped key IV" }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        val parameters = GCMParameterSpec(GCM_TAG_SIZE_BITS, wrappedKey, HEADER_SIZE, GCM_IV_SIZE)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, parameters)
        return cipher.doFinal(wrappedKey, HEADER_SIZE + GCM_IV_SIZE, ENCRYPTED_KEY_SIZE)
    }

    companion object {
        private const val DATABASE_KEY_SIZE = 32
        private const val FORMAT_VERSION: Byte = 1
        private const val HEADER_SIZE = 2
        private const val GCM_IV_SIZE = 12
        private const val GCM_TAG_SIZE_BITS = 128
        private const val ENCRYPTED_KEY_SIZE = DATABASE_KEY_SIZE + GCM_TAG_SIZE_BITS / 8
        private const val WRAPPED_KEY_SIZE = HEADER_SIZE + GCM_IV_SIZE + ENCRYPTED_KEY_SIZE
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        fun generateDatabaseKey(random: SecureRandom = SecureRandom()): ByteArray =
            ByteArray(DATABASE_KEY_SIZE).also(random::nextBytes)
    }
}
