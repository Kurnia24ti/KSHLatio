@file:Suppress("PackageName")

package com.example.KSHLatio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** KF103 - data pemupukan: jenis pupuk, jumlah, tanggal, blok kebun. */
@Entity(tableName = "pemupukan")
data class PemupukanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jenisPupuk: String,
    val jumlahKg: Double,
    /** Format ISO yyyy-MM-dd */
    val tanggal: String,
    val blok: String,
    val petani: String,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis()
)
