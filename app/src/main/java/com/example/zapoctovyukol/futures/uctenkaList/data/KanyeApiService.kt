package com.example.zapoctovyukol.futures.uctenkaList.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface KanyeApiService {
    @GET("/")
    suspend fun ziskatCitaci(): KanyeQuote

    companion object {
        // Url na api od kud taháme
        private const val BASE_URL = "https://api.kanye.rest/"

        // získáváme instance třídy KanyeApiService
        val instance: KanyeApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(KanyeApiService::class.java)
        }
    }
}
