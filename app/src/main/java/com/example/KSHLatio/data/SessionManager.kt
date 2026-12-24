@file:Suppress("PackageName")

package com.example.KSHLatio.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * [P6] SharedPreferences "user_pref" untuk sesi login, peran, token Supabase, dan tema.
 */
class SessionManager(context: Context) {

    private val pref: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    val isLogin: Boolean get() = pref.getBoolean(KEY_IS_LOGIN, false)
    val userId: String get() = pref.getString(KEY_USER_ID, "").orEmpty()
    val nama: String get() = pref.getString(KEY_NAMA, "").orEmpty().ifBlank { "Pengguna" }
    val email: String get() = pref.getString(KEY_EMAIL, "").orEmpty()
    val role: String get() = pref.getString(KEY_ROLE, ROLE_PETANI).orEmpty()
    val isPemilik: Boolean get() = role == ROLE_PEMILIK

    var accessToken: String?
        get() = pref.getString(KEY_ACCESS_TOKEN, null)
        set(value) = pref.edit { putString(KEY_ACCESS_TOKEN, value) }

    var refreshToken: String?
        get() = pref.getString(KEY_REFRESH_TOKEN, null)
        set(value) = pref.edit { putString(KEY_REFRESH_TOKEN, value) }

    var isDarkMode: Boolean
        get() = pref.getBoolean(KEY_DARK_MODE, false)
        set(value) = pref.edit { putBoolean(KEY_DARK_MODE, value) }

    /** Mode data saat sesi dibuat: "lokal" atau "supabase". */
    var modeData: String?
        get() = pref.getString(KEY_MODE_DATA, null)
        set(value) = pref.edit { putString(KEY_MODE_DATA, value) }

    /** Email terakhir untuk fitur "Ingat saya" di halaman login. */
    var rememberedEmail: String?
        get() = pref.getString(KEY_REMEMBER_EMAIL, null)
        set(value) = pref.edit { putString(KEY_REMEMBER_EMAIL, value) }

    fun saveLogin(
        userId: String, nama: String, email: String, role: String,
        accessToken: String? = null, refreshToken: String? = null
    ) = pref.edit {
        putBoolean(KEY_IS_LOGIN, true)
        putString(KEY_USER_ID, userId)
        putString(KEY_NAMA, nama)
        putString(KEY_EMAIL, email)
        putString(KEY_ROLE, role)
        putString(KEY_ACCESS_TOKEN, accessToken)
        putString(KEY_REFRESH_TOKEN, refreshToken)
    }

    fun updateNama(nama: String) = pref.edit { putString(KEY_NAMA, nama) }

    /** KF102/KnF10: hapus seluruh data sesi, tetapi pertahankan preferensi tema & email yang diingat. */
    fun clearSession() = pref.edit {
        remove(KEY_IS_LOGIN); remove(KEY_USER_ID); remove(KEY_NAMA); remove(KEY_EMAIL)
        remove(KEY_ROLE); remove(KEY_ACCESS_TOKEN); remove(KEY_REFRESH_TOKEN)
    }

    companion object {
        const val PREF_NAME = "user_pref"
        const val ROLE_PEMILIK = "pemilik"
        const val ROLE_PETANI = "petani"

        private const val KEY_IS_LOGIN = "isLogin"
        private const val KEY_USER_ID = "userId"
        private const val KEY_NAMA = "nama"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
        private const val KEY_ACCESS_TOKEN = "accessToken"
        private const val KEY_REFRESH_TOKEN = "refreshToken"
        private const val KEY_DARK_MODE = "isDarkMode"
        private const val KEY_REMEMBER_EMAIL = "rememberEmail"
        private const val KEY_MODE_DATA = "modeData"
    }
}
