@file:Suppress("PackageName")

package com.example.KSHLatio.data.api

import com.example.KSHLatio.data.SessionManager
import com.example.KSHLatio.data.model.RefreshRequest
import com.example.ksh_latio.BuildConfig
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * [P12] Retrofit client untuk Supabase.
 * Kredensial diambil dari local.properties -> BuildConfig (SUPABASE_URL, SUPABASE_KEY).
 */
object SupabaseApiClient {

    /** true jika URL & key Supabase sudah diisi; false = aplikasi berjalan di mode lokal (Room). */
    val isConfigured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_KEY.isNotBlank()

    private lateinit var session: SessionManager

    fun init(sessionManager: SessionManager) {
        session = sessionManager
    }

    private val baseUrl: String
        get() = BuildConfig.SUPABASE_URL.trimEnd('/') + "/"

    /** Client tanpa authenticator, khusus untuk memperbarui token. */
    private val refreshService: SupabaseApiService by lazy {
        buildRetrofit(buildOkHttp(withAuthenticator = false)).create(SupabaseApiService::class.java)
    }

    val apiService: SupabaseApiService by lazy {
        buildRetrofit(buildOkHttp(withAuthenticator = true)).create(SupabaseApiService::class.java)
    }

    private fun buildRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    private fun buildOkHttp(withAuthenticator: Boolean): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val method = chain.request().method
                val token = if (::session.isInitialized) session.accessToken else null
                val reqBuilder = chain.request().newBuilder()
                    .header("apikey", BuildConfig.SUPABASE_KEY)
                    .header("Authorization", "Bearer ${token ?: BuildConfig.SUPABASE_KEY}")
                    .header("Accept-Profile", BuildConfig.SUPABASE_SCHEMA)
                    .header("Content-Profile", BuildConfig.SUPABASE_SCHEMA)
                    .header("Content-Type", "application/json")

                val req = reqBuilder.build()
                chain.proceed(req)
            }
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
        }
        if (withAuthenticator) builder.authenticator(TokenAuthenticator())
        return builder.build()
    }

    /** Saat server membalas 401 (token kedaluwarsa), minta token baru lalu ulangi request. */
    private class TokenAuthenticator : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            if (!::session.isInitialized) return null
            if (response.request.url.encodedPath.contains("/auth/v1/")) return null
            if (response.priorResponse != null) return null
            val refresh = session.refreshToken ?: return null

            val result = runCatching { refreshService.refreshToken(RefreshRequest(refresh)).execute() }
                .getOrNull()
            val body = result?.body()
            if (result == null || !result.isSuccessful || body?.accessToken == null) return null

            session.accessToken = body.accessToken
            session.refreshToken = body.refreshToken ?: refresh
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${body.accessToken}")
                .build()
        }
    }
}