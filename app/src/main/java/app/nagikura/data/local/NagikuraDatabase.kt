// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import android.content.Context
import androidx.annotation.WorkerThread
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [
        AppMetadataEntity::class,
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        RecurringEntity::class,
        GoalEntity::class,
        DebtEntity::class,
        PersonEntity::class,
        SplitExpenseEntity::class,
        SplitShareEntity::class,
        SmsDraftEntity::class,
    ],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class NagikuraDatabase : RoomDatabase() {
    abstract fun appMetadataDao(): AppMetadataDao
    abstract fun financeDao(): FinanceDao

    companion object {
        private const val DATABASE_NAME = "nagikura.db"

        @WorkerThread
        internal fun create(
            context: Context,
            databaseName: String = DATABASE_NAME,
            keyStore: DatabaseKeyStore = DatabaseKeyStore(context),
        ): NagikuraDatabase {
            // SQLCipher needs its JNI bindings before Room opens the first connection.
            System.loadLibrary("sqlcipher")
            val passphrase = keyStore.databaseKey()
            return Room.databaseBuilder(
                context.applicationContext,
                NagikuraDatabase::class.java,
                databaseName,
            )
                .openHelperFactory(SupportOpenHelperFactory(passphrase))
                .build()
        }
    }
}
