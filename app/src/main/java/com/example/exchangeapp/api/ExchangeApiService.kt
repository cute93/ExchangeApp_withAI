package com.example.exchangeapp.api

import com.example.exchangeapp.models.ExchangeRateResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ExchangeApiService {

    @GET("latest")
    suspend fun getLatestRates(
        @Query("from") fromCurrency: String
    ): ExchangeRateResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://api.frankfurter.app/"

    val instance: ExchangeApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExchangeApiService::class.java)
    }
}
