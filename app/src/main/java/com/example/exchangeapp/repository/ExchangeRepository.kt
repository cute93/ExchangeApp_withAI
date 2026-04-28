package com.example.exchangeapp.repository

import com.example.exchangeapp.api.RetrofitClient
import com.example.exchangeapp.models.ExchangeRateResponse

class ExchangeRepository {

    private val api = RetrofitClient.instance

    suspend fun getRates(fromCurrency: String): Result<ExchangeRateResponse> = runCatching {
        api.getLatestRates(fromCurrency)
    }
}
