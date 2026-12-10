@file:Suppress("PackageName")

package com.example.KSHLatio.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.KSHLatio.data.entity.PanenEntity

@Dao
interface PanenDao {
    @Query("SELECT * FROM panen ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getAll(): List<PanenEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PanenEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<PanenEntity>)

    @Delete
    suspend fun delete(item: PanenEntity)

    @Query("DELETE FROM panen WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM panen")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(list: List<PanenEntity>) {
        clear()
        insertAll(list)
    }
}