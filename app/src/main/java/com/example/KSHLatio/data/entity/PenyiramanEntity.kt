@file:Suppress("PackageName")

package com.example.KSHLatio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** KF104 - data penyiraman: tanggal dan kondisi kebun. */
@Entity(tableName = "penyiraman")
data class PenyiramanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggal: String,
    val kondisiKebun: String,
    val blok: String,
    val catatan: String,
    val petani: String,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis()
)
