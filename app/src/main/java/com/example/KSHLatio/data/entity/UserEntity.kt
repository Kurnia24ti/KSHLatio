@file:Suppress("PackageName")

package com.example.KSHLatio.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Akun pengguna untuk MODE LOKAL (saat Supabase belum dikonfigurasi).
 * Password tidak disimpan mentah, hanya hash SHA-256.
 */
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val email: String,
    val passwordHash: String,
    /** "pemilik" atau "petani" */
    val role: String,
    val createdAt: Long = System.currentTimeMillis()
)
