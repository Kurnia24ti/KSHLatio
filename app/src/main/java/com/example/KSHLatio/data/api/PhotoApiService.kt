@file:Suppress("PackageName")

package com.example.KSHLatio.data.api

import com.example.KSHLatio.data.model.PhotoModel
import retrofit2.http.GET

// [P12] Endpoint galeri foto
interface PhotoApiService {
    @GET("list")
    suspend fun getPhotos(): List<PhotoModel>
}
