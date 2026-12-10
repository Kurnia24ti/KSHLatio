@file:Suppress("PackageName")

package com.example.KSHLatio.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// [P12] Retrofit client picsum.photos
object PhotoApiClient {
    private const val BASE_URL = "https://picsum.photos/v2/"

    val apiService: PhotoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PhotoApiService::class.java)
    }
}
