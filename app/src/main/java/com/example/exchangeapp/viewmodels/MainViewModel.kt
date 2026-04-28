package com.example.exchangeapp.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exchangeapp.repository.ExchangeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    companion object {
        val CURRENCIES = listOf("KRW", "USD", "EUR", "JPY", "GBP", "CNY")
        val CURRENCY_LABELS = mapOf(
            "KRW" to "KRW — 한국 원",
            "USD" to "USD — 미국 달러",
            "EUR" to "EUR — 유로",
            "JPY" to "JPY — 일본 엔",
            "GBP" to "GBP — 영국 파운드",
            "CNY" to "CNY — 중국 위안"
        )
    }

    private val repo = ExchangeRepository()

    private val _fromCurrency = MutableLiveData("USD")
    val fromCurrency: LiveData<String> = _fromCurrency

    private val _toCurrency = MutableLiveData("KRW")
    val toCurrency: LiveData<String> = _toCurrency

    private val _rates = MutableLiveData<Map<String, Double>>()

    private val _convertedAmount = MutableLiveData<Double?>()
    val convertedAmount: LiveData<Double?> = _convertedAmount

    private val _rateDate = MutableLiveData<String>()
    val rateDate: LiveData<String> = _rateDate

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    var currentAmount: Double = 1.0

    private var fetchJob: Job? = null

    init {
        fetchRates("USD")
    }

    fun setFromCurrency(currency: String) {
        if (_fromCurrency.value == currency) return
        _fromCurrency.value = currency
        _convertedAmount.value = null
        fetchRates(currency)
    }

    fun setToCurrency(currency: String) {
        _toCurrency.value = currency
        recalculate()
    }

    fun setAmount(amount: Double) {
        currentAmount = amount
        recalculate()
    }

    fun swapCurrencies() {
        val oldFrom = _fromCurrency.value ?: return
        val oldTo = _toCurrency.value ?: return
        _fromCurrency.value = oldTo
        _toCurrency.value = oldFrom
        _convertedAmount.value = null
        fetchRates(oldTo)
    }

    private fun fetchRates(fromCurrency: String) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repo.getRates(fromCurrency)
                .onSuccess { response ->
                    _rates.value = response.rates
                    _rateDate.value = response.date
                    _isLoading.value = false
                    recalculate()
                }
                .onFailure { e ->
                    _isLoading.value = false
                    _error.value = "환율 정보를 불러오지 못했습니다: ${e.message}"
                }
        }
    }

    private fun recalculate() {
        val toCurr = _toCurrency.value ?: return
        val rates = _rates.value ?: return
        val from = _fromCurrency.value ?: return

        val result = if (from == toCurr) {
            currentAmount
        } else {
            val rate = rates[toCurr] ?: return
            currentAmount * rate
        }
        _convertedAmount.value = result
    }
}
