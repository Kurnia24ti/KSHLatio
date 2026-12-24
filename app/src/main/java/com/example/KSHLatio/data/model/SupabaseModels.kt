@file:Suppress("PackageName")

package com.example.KSHLatio.data.model

import com.google.gson.annotations.SerializedName

// ===================== [P12] Model JSON Supabase =====================

/** Body login Supabase Auth (grant_type=password). */
data class LoginRequest(val email: String, val password: String)

/** Body daftar akun; nama & role disimpan di user_metadata. */
data class SignUpRequest(
    val email: String,
    val password: String,
    val data: Map<String, String>
)

/** Ubah user_metadata (nama) akun yang sedang login. */
data class UpdateUserRequest(val data: Map<String, String>)

data class RefreshRequest(@SerializedName("refresh_token") val refreshToken: String)

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("refresh_token") val refreshToken: String?,
    val user: AuthUser?,
    val id: String?,
    @SerializedName("user_metadata") val userMetadata: Map<String, Any>?
)

data class AuthUser(
    val id: String,
    val email: String?,
    @SerializedName("user_metadata") val userMetadata: Map<String, Any>?
)

data class SupabaseError(
    @SerializedName("error_code") val errorCode: String?,
    val msg: String?,
    val message: String?,
    @SerializedName("error_description") val errorDescription: String?
)

/** User DTO untuk tabel mobile.users di Supabase. */
data class UserDto(
    val id: String? = null,
    val nama: String,
    val email: String,
    @SerializedName("password_hash") val passwordHash: String? = null,
    val password: String? = null,
    val role: String,
    @SerializedName("created_at") val createdAt: String? = null
)

/** Kebun DTO untuk tabel mobile.kebun di Supabase. */
data class KebunDto(
    val id: Long? = null,
    val nama: String,
    @SerializedName("luas_ha") val luasHa: Double = 0.0,
    @SerializedName("jumlah_pohon") val jumlahPohon: Int = 0,
    val kondisi: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

typealias BlokKebunDto = KebunDto

data class PemupukanDto(
    val id: Long? = null,
    @SerializedName("jenis_pupuk") val jenisPupuk: String,
    @SerializedName("jumlah_kg") val jumlahKg: Double,
    val tanggal: String,
    val blok: String,
    val petani: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("user_id") val userId: String? = null
)

data class PenyiramanDto(
    val id: Long? = null,
    val tanggal: String,
    @SerializedName("kondisi_kebun") val kondisiKebun: String,
    val blok: String,
    val catatan: String,
    val petani: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("user_id") val userId: String? = null
)

data class PanenDto(
    val id: Long? = null,
    @SerializedName("jumlah_kg") val jumlahKg: Double,
    val tanggal: String,
    val blok: String,
    val petani: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("user_id") val userId: String? = null
)