// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface AppMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(metadata: AppMetadataEntity)

    @Query("SELECT * FROM app_metadata WHERE name = :name")
    suspend fun find(name: String): AppMetadataEntity?
}
