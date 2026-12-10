@file:Suppress("PackageName")

package com.example.KSHLatio.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.KSHLatio.data.entity.PenyiramanEntity

@Dao
interface PenyiramanDao {
    @Query("SELECT * FROM penyiraman ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getAll(): List<PenyiramanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PenyiramanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<PenyiramanEntity>)

    @Query("DELETE FROM penyiraman")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(list: List<PenyiramanEntity>) {
        clear()
        insertAll(list)
    }
}
