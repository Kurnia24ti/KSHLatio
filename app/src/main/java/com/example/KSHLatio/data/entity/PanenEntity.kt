@file:Suppress("PackageName")

package com.example.KSHLatio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** KF105 - data panen: jumlah hasil panen, tanggal, blok kebun. */
@Entity(tableName = "panen")
data class PanenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jumlahKg: Double,
    val tanggal: String,
    val blok: String,
    val petani: String,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis()
)
