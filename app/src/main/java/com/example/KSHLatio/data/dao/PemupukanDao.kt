@file:Suppress("PackageName")

package com.example.KSHLatio.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.KSHLatio.data.entity.PemupukanEntity

@Dao
interface PemupukanDao {
    @Query("SELECT * FROM pemupukan ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getAll(): List<PemupukanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PemupukanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<PemupukanEntity>)

    @Query("DELETE FROM pemupukan")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(list: List<PemupukanEntity>) {
        clear()
        insertAll(list)
    }
}
