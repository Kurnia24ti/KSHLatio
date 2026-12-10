@file:Suppress("PackageName")

package com.example.KSHLatio.data.api

import com.example.KSHLatio.data.model.CatFactModel
import retrofit2.http.GET

// [P12] Endpoint fakta kucing
interface CatFactApiService {
    @GET("fact")
    suspend fun getCatFact(): CatFactModel
}
