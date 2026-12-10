@file:Suppress("PackageName")

package com.example.KSHLatio.util

import com.example.KSHLatio.data.model.SupabaseError
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

/** Pesan error yang mudah dipahami pengguna awam (KnF04). */
class AppException(message: String) : Exception(message)

object ErrorMapper {
    const val PESAN_KONEKSI = "Koneksi terputus. Periksa internet Anda lalu coba lagi."

    fun toMessage(t: Throwable, fallback: String = "Terjadi kesalahan, coba lagi."): String = when (t) {
        is AppException -> t.message ?: fallback
        is IOException -> PESAN_KONEKSI
        is HttpException -> fromHttp(t) ?: fallback
        else -> t.message ?: fallback
    }

    private fun fromHttp(e: HttpException): String? {
        val raw = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        val err = runCatching { Gson().fromJson(raw, SupabaseError::class.java) }.getOrNull()
        return when (err?.errorCode) {
            "invalid_credentials" -> "Email atau password salah."
            "email_not_confirmed" -> "Email belum dikonfirmasi. Cek kotak masuk email Anda."
            "user_already_exists", "email_exists" -> "Email sudah terdaftar. Silakan login."
            "weak_password" -> "Password terlalu lemah (minimal 6 karakter)."
            "over_email_send_rate_limit" -> "Terlalu banyak percobaan. Tunggu beberapa menit."
            else -> when (e.code()) {
                401, 403 -> "Sesi berakhir atau akses ditolak. Silakan login ulang."
                404 -> "Tabel belum dibuat di Supabase. Jalankan file supabase_setup.sql."
                in 500..599 -> "Server sedang bermasalah, coba lagi nanti."
                else -> err?.msg ?: err?.message ?: err?.errorDescription
            }
        }
    }
}
