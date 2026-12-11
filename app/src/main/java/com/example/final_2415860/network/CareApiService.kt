package com.example.final_2415860.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Url

@Serializable
data class CareItemResponse(
    val id: Int,
    val title: String,
    val category: String,
    val description: String,
    val frequency: String,
    val imageUrl: String
)

interface CareApiService {
    @GET
    suspend fun getCareItems(@Url rawUrl: String): List<CareItemResponse>
}

object CareApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://raw.githubusercontent.com/")
        .addConverterFactory(
            Json.asConverterFactory("application/json".toMediaType())
        )
        .build()

    val service: CareApiService by lazy {
        retrofit.create(CareApiService::class.java)
    }
}