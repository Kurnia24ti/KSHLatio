@file:Suppress("PackageName")

package com.example.KSHLatio.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// [P12] Retrofit client catfact.ninja
object CatFactApiClient {
    private const val BASE_URL = "https://catfact.ninja/"

    val apiService: CatFactApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatFactApiService::class.java)
    }
}
