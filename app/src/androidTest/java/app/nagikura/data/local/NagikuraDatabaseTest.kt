// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.security.KeyStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NagikuraDatabaseTest {
    private lateinit var context: Context
    private lateinit var databaseName: String
    private lateinit var preferencesName: String
    private lateinit var keyAlias: String
    private var database: NagikuraDatabase? = null

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        val uniqueName = System.nanoTime().toString()
        databaseName = "nagikura-test-$uniqueName.db"
        preferencesName = "nagikura-test-preferences-$uniqueName"
        keyAlias = "nagikura-test-key-$uniqueName"
    }

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(databaseName)
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE).edit().clear().commit()
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        keyStore.deleteEntry(keyAlias)
    }

    @Test
    fun encryptedDatabasePersistsAndRejectsPlainSQLiteAccess() {
        val expected = AppMetadataEntity(name = "synthetic-entry", value = "sample-value")
        database = NagikuraDatabase.create(
            context,
            databaseName,
            DatabaseKeyStore(context, preferencesName, keyAlias),
        )
        runBlocking { database?.appMetadataDao()?.put(expected) }
        database?.close()
        database = null

        database = NagikuraDatabase.create(
            context,
            databaseName,
            DatabaseKeyStore(context, preferencesName, keyAlias),
        )
        val restored = runBlocking { database?.appMetadataDao()?.find(expected.name) }
        assertEquals(expected, restored)
        database?.close()
        database = null

        val header = context.getDatabasePath(databaseName).inputStream().use {
            it.readNBytes(SQLITE_HEADER.size)
        }
        assertEquals(SQLITE_HEADER.size, header.size)
        assertFalse(SQLITE_HEADER.contentEquals(header))

        // Room can recreate a database that plain SQLite reports as corrupt.
        // Probe read-only and leave the encrypted file untouched on failure.
        try {
            SQLiteDatabase.openDatabase(
                context.getDatabasePath(databaseName).path,
                null,
                SQLiteDatabase.OPEN_READONLY,
                { /* Keep the file for the encrypted reopen below. */ },
            ).use { plain ->
                plain.rawQuery("SELECT count(*) FROM sqlite_master", null).use { it.moveToFirst() }
            }
            fail("Opening an encrypted database without its key must fail")
        } catch (expectedException: SQLiteException) {
            // The framework SQLite opener cannot interpret SQLCipher's encrypted pages.
        }

        database = NagikuraDatabase.create(
            context,
            databaseName,
            DatabaseKeyStore(context, preferencesName, keyAlias),
        )
        assertEquals(expected, runBlocking { database?.appMetadataDao()?.find(expected.name) })
    }

    companion object {
        private val SQLITE_HEADER = "SQLite format 3".toByteArray()
    }
}
