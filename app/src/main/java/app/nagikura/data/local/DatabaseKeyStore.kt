// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.annotation.WorkerThread
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

internal class DatabaseKeyStore(
    context: Context,
    private val preferencesName: String = PREFERENCES_NAME,
    private val keyAlias: String = KEY_ALIAS,
) {
    private val applicationContext = context.applicationContext

    @WorkerThread
    fun databaseKey(): ByteArray = synchronized(PROCESS_LOCK) {
        val cipher = DatabaseKeyCipher(getOrCreateSecretKey())
        val preferences = applicationContext
            .getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
        val wrappedKey = preferences.getString(WRAPPED_KEY_PREFERENCE, null)
        if (wrappedKey != null) {
            return@synchronized cipher.unwrap(Base64.decode(wrappedKey, Base64.NO_WRAP))
        }

        val databaseKey = DatabaseKeyCipher.generateDatabaseKey()
        val encodedKey = Base64.encodeToString(cipher.wrap(databaseKey), Base64.NO_WRAP)
        // The key must be durable before a new database can safely use it.
        val saved = preferences.edit().putString(WRAPPED_KEY_PREFERENCE, encodedKey).commit()
        if (!saved) {
            databaseKey.fill(0)
            throw IllegalStateException("Could not persist the wrapped database key")
        }
        databaseKey
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existingKey = keyStore.getKey(keyAlias, null)
        if (existingKey != null) {
            return existingKey as? SecretKey
                ?: throw IllegalStateException("The database keystore entry is not a secret key")
        }

        val keyGenerator = KeyGenerator
            .getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val specification = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
        keyGenerator.init(specification)
        return keyGenerator.generateKey()
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val PREFERENCES_NAME = "nagikura_database_key"
        private const val KEY_ALIAS = "nagikura_database_wrapping_key"
        private const val WRAPPED_KEY_PREFERENCE = "wrapped_database_key"
        private val PROCESS_LOCK = Any()
    }
}
