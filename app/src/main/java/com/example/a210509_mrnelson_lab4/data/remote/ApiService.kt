package com.example.a210509_mrnelson_lab4.data.remote

import retrofit2.http.GET

data class WaterTip(
    val id: Int,
    val title: String,
    val content: String
)

interface ApiService {
    @GET("tips.json") // The path appended to your base GitHub url block
    suspend fun getTips(): List<WaterTip>
}
