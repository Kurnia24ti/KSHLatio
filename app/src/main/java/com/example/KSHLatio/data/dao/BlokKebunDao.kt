@file:Suppress("PackageName")

package com.example.KSHLatio.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.KSHLatio.data.entity.BlokKebunEntity

@Dao
interface BlokKebunDao {
    @Query("SELECT * FROM blok_kebun ORDER BY nama ASC")
    suspend fun getAll(): List<BlokKebunEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(blok: BlokKebunEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<BlokKebunEntity>)

    @Update
    suspend fun update(blok: BlokKebunEntity)

    @Delete
    suspend fun delete(blok: BlokKebunEntity)

    @Query("DELETE FROM blok_kebun")
    suspend fun clear()

    /** Ganti seluruh cache dengan data terbaru dari server. */
    @Transaction
    suspend fun replaceAll(list: List<BlokKebunEntity>) {
        clear()
        insertAll(list)
    }
}
