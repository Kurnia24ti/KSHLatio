@file:Suppress("PackageName")

package com.example.KSHLatio.data.api

import com.example.KSHLatio.data.model.AuthResponse
import com.example.KSHLatio.data.model.AuthUser
import com.example.KSHLatio.data.model.KebunDto
import com.example.KSHLatio.data.model.LoginRequest
import com.example.KSHLatio.data.model.PanenDto
import com.example.KSHLatio.data.model.PemupukanDto
import com.example.KSHLatio.data.model.PenyiramanDto
import com.example.KSHLatio.data.model.RefreshRequest
import com.example.KSHLatio.data.model.SignUpRequest
import com.example.KSHLatio.data.model.UpdateUserRequest
import com.example.KSHLatio.data.model.UserDto
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

/**
 * [P12] REST API Supabase.
 * - auth/v1  : login, daftar, logout (Supabase Auth)
 * - rest/v1  : CRUD tabel pada schema "mobile" (users, kebun, panen)
 */
interface SupabaseApiService {

    // ---------- Autentikasi (Supabase Auth) ----------
    @POST("auth/v1/token?grant_type=password")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/v1/signup")
    suspend fun signUp(@Body body: SignUpRequest): AuthResponse

    @POST("auth/v1/token?grant_type=refresh_token")
    fun refreshToken(@Body body: RefreshRequest): Call<AuthResponse>

    @PUT("auth/v1/user")
    suspend fun updateUser(@Body body: UpdateUserRequest): AuthUser

    @POST("auth/v1/logout")
    suspend fun logout(): Response<Unit>

    // ---------- Tabel users (schema: mobile) ----------
    @GET("rest/v1/users?select=*")
    suspend fun getUsers(): List<UserDto>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/users")
    suspend fun insertUser(@Body body: UserDto): List<UserDto>

    // ---------- Tabel kebun (schema: mobile) ----------
    @GET("rest/v1/kebun?select=*&order=nama.asc")
    suspend fun getKebun(): List<KebunDto>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/kebun")
    suspend fun addKebun(@Body body: KebunDto): List<KebunDto>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/kebun")
    suspend fun updateKebun(@Query("id") idEq: String, @Body body: KebunDto): List<KebunDto>

    @DELETE("rest/v1/kebun")
    suspend fun deleteKebun(@Query("id") idEq: String): Response<Unit>

    // Alias kompatibilitas
    @GET("rest/v1/kebun?select=*&order=nama.asc")
    suspend fun getBlok(): List<KebunDto>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/kebun")
    suspend fun addBlok(@Body body: KebunDto): List<KebunDto>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/kebun")
    suspend fun updateBlok(@Query("id") idEq: String, @Body body: KebunDto): List<KebunDto>

    @DELETE("rest/v1/kebun")
    suspend fun deleteBlok(@Query("id") idEq: String): Response<Unit>

    // ---------- Tabel panen (schema: mobile) ----------
    @GET("rest/v1/panen?select=*&order=tanggal.desc,created_at.desc")
    suspend fun getPanen(): List<PanenDto>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/panen")
    suspend fun addPanen(@Body body: PanenDto): List<PanenDto>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/panen")
    suspend fun updatePanen(@Query("id") idEq: String, @Body body: PanenDto): List<PanenDto>

    @DELETE("rest/v1/panen")
    suspend fun deletePanen(@Query("id") idEq: String): Response<Unit>

    // ---------- Pemupukan & Penyiraman (schema: mobile) ----------
    @GET("rest/v1/pemupukan?select=*&order=tanggal.desc,created_at.desc")
    suspend fun getPemupukan(): List<PemupukanDto>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/pemupukan")
    suspend fun addPemupukan(@Body body: PemupukanDto): List<PemupukanDto>

    @GET("rest/v1/penyiraman?select=*&order=tanggal.desc,created_at.desc")
    suspend fun getPenyiraman(): List<PenyiramanDto>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/penyiraman")
    suspend fun addPenyiraman(@Body body: PenyiramanDto): List<PenyiramanDto>
}