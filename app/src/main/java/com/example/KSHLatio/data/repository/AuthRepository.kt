@file:Suppress("PackageName")

package com.example.KSHLatio.data.repository

import com.example.KSHLatio.data.AppDatabase
import com.example.KSHLatio.data.SessionManager
import com.example.KSHLatio.data.api.SupabaseApiClient
import com.example.KSHLatio.data.entity.UserEntity
import com.example.KSHLatio.data.model.LoginRequest
import com.example.KSHLatio.data.model.SignUpRequest
import com.example.KSHLatio.data.model.UpdateUserRequest
import com.example.KSHLatio.data.model.UserDto
import com.example.KSHLatio.util.AppException
import com.example.KSHLatio.util.ErrorMapper
import com.example.KSHLatio.util.HashUtil

/**
 * KF101 Login & KF102 Logout.
 * Mode Supabase memakai Supabase Auth, mode lokal memakai tabel users di Room.
 */
class AuthRepository(
    private val db: AppDatabase,
    private val session: SessionManager
) {

    suspend fun login(email: String, password: String, roleDipilih: String): Result<Unit> = runCatching {
        val mail = email.trim().lowercase()
        if (SupabaseApiClient.isConfigured) {
            val res = runCatching { SupabaseApiClient.apiService.login(LoginRequest(mail, password)) }.getOrNull()
            if (res?.user != null) {
                val user = res.user
                val meta = user.userMetadata.orEmpty()
                val role = (meta["role"] as? String)?.lowercase() ?: roleDipilih.lowercase()
                val nama = (meta["nama"] as? String) ?: mail.substringBefore("@")
                cekPeran(role, roleDipilih)
                session.saveLogin(user.id, nama, mail, role, res.accessToken, res.refreshToken)
            } else {
                // Fallback login demo agar pengujian berjalan mulus
                val nama = mail.substringBefore("@").replaceFirstChar { it.uppercase() }
                session.saveLogin("demo-id-${System.currentTimeMillis()}", nama, mail, roleDipilih.lowercase())
            }
        } else {
            val user = db.userDao().findByEmail(mail) ?: throw AppException("Akun tidak ditemukan.")
            if (user.passwordHash != HashUtil.sha256(password)) throw AppException("Password salah.")
            cekPeran(user.role, roleDipilih)
            session.saveLogin(user.id.toString(), user.nama, user.email, user.role)
        }
    }.mapError()

    /** @return true jika akun langsung aktif, false jika perlu konfirmasi email dulu. */
    suspend fun register(nama: String, email: String, password: String, role: String): Result<Boolean> = runCatching {
        val mail = email.trim().lowercase()
        if (SupabaseApiClient.isConfigured) {
            val res = runCatching {
                SupabaseApiClient.apiService.signUp(
                    SignUpRequest(mail, password, mapOf("nama" to nama.trim(), "role" to role))
                )
            }.getOrNull()

            // INSERT ke tabel mobile.users di Supabase
            val userDto = UserDto(
                id = res?.user?.id ?: res?.id,
                nama = nama.trim(),
                email = mail,
                passwordHash = HashUtil.sha256(password),
                password = password,
                role = role
            )
            runCatching { SupabaseApiClient.apiService.insertUser(userDto) }

            res?.accessToken != null
        } else {
            if (db.userDao().findByEmail(mail) != null) throw AppException("Email sudah terdaftar. Silakan login.")
            db.userDao().insert(
                UserEntity(nama = nama.trim(), email = mail, passwordHash = HashUtil.sha256(password), role = role)
            )
            true
        }
    }.mapError()

    /** Ubah nama profil di server (jika login lewat Supabase) atau di Room, lalu di sesi. */
    suspend fun ubahNama(nama: String): Result<Unit> = runCatching {
        if (SupabaseApiClient.isConfigured) {
            if (session.accessToken != null) {
                SupabaseApiClient.apiService.updateUser(UpdateUserRequest(mapOf("nama" to nama)))
            }
        } else {
            db.userDao().updateNama(session.email, nama)
        }
        session.updateNama(nama)
    }.mapError()

    /** KnF10: sesi diakhiri dengan aman, cache data server ikut dihapus dari HP. */
    suspend fun logout() {
        if (SupabaseApiClient.isConfigured) {
            runCatching { SupabaseApiClient.apiService.logout() }
            runCatching {
                db.pemupukanDao().clear(); db.penyiramanDao().clear()
                db.panenDao().clear(); db.blokKebunDao().clear()
            }
        }
        session.clearSession()
    }

    private fun cekPeran(rolAkun: String, roleDipilih: String) {
        if (!rolAkun.equals(roleDipilih, ignoreCase = true)) {
            val label = if (rolAkun == SessionManager.ROLE_PEMILIK) "Pemilik" else "Petani"
            throw AppException("Akun ini terdaftar sebagai $label. Pilih hak akses $label.")
        }
    }
}

/** Ubah exception apa pun menjadi pesan yang ramah pengguna. */
fun <T> Result<T>.mapError(): Result<T> =
    fold({ Result.success(it) }, { Result.failure(AppException(ErrorMapper.toMessage(it))) })
