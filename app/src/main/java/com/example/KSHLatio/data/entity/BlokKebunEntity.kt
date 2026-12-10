@file:Suppress("PackageName")

package com.example.KSHLatio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabel blok kebun (SKPL Bab 7 - Kebutuhan Database). */
@Entity(tableName = "blok_kebun")
data class BlokKebunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val luasHa: Double,
    val jumlahPohon: Int,
    val createdAt: Long = System.currentTimeMillis()
)
