@file:Suppress("PackageName")

package com.example.KSHLatio

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.example.KSHLatio.data.AppDatabase
import com.example.KSHLatio.data.SessionManager
import com.example.KSHLatio.data.api.SupabaseApiClient
import com.example.KSHLatio.data.repository.AuthRepository
import com.example.KSHLatio.data.repository.SawitRepository

/** Titik awal aplikasi: menyiapkan database, sesi, dan repository sekali saja. */
class SawitApp : Application() {

    val session by lazy { SessionManager(this) }
    val database by lazy { AppDatabase.getInstance(this) }
    val authRepository by lazy { AuthRepository(database, session) }
    val sawitRepository by lazy { SawitRepository(database, session) }

    override fun onCreate() {
        super.onCreate()
        SupabaseApiClient.init(session)
        // Jika mode data berubah (lokal <-> Supabase), sesi lama tidak berlaku lagi: wajib login ulang
        val mode = if (SupabaseApiClient.isConfigured) "supabase" else "lokal"
        if (session.modeData != mode) {
            session.clearSession()
            session.modeData = mode
        }
        // Sesi Supabase yang sah selalu punya token; tanpa token wajib login ulang
        if (SupabaseApiClient.isConfigured && session.isLogin && session.accessToken == null) session.clearSession()
        // [P6] Terapkan preferensi tema yang tersimpan
        AppCompatDelegate.setDefaultNightMode(
            if (session.isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}

/** Akses singkat dari Activity / Fragment. */
val android.content.Context.app: SawitApp get() = applicationContext as SawitApp
