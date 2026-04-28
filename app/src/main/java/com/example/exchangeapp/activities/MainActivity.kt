package com.example.exchangeapp.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.exchangeapp.databinding.ActivityMainBinding
import com.example.exchangeapp.viewmodels.MainViewModel
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    // swap 후 LiveData가 스피너를 업데이트할 때 무한루프 방지
    private var isUpdatingSpinners = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        setupAmountInput()
        setupSwapButton()
        observeViewModel()
    }

    private fun setupSpinners() {
        val labels = MainViewModel.CURRENCIES.map {
            MainViewModel.CURRENCY_LABELS[it] ?: it
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.spinnerFrom.adapter = adapter
        binding.spinnerTo.adapter = adapter

        binding.spinnerFrom.setSelection(MainViewModel.CURRENCIES.indexOf("USD"))
        binding.spinnerTo.setSelection(MainViewModel.CURRENCIES.indexOf("KRW"))

        binding.spinnerFrom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                if (isUpdatingSpinners) return
                viewModel.setFromCurrency(MainViewModel.CURRENCIES[pos])
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        binding.spinnerTo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                if (isUpdatingSpinners) return
                viewModel.setToCurrency(MainViewModel.CURRENCIES[pos])
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupAmountInput() {
        binding.etAmount.setText("1")

        binding.etAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val amount = s?.toString()?.trim()?.toDoubleOrNull() ?: 0.0
                viewModel.setAmount(amount)
            }
        })
    }

    private fun setupSwapButton() {
        binding.btnSwap.setOnClickListener {
            viewModel.swapCurrencies()
        }
    }

    private fun observeViewModel() {
        viewModel.convertedAmount.observe(this) { amount ->
            if (amount == null) {
                binding.tvResult.text = "—"
            } else {
                val toCurr = viewModel.toCurrency.value ?: ""
                binding.tvResult.text = formatAmount(amount, toCurr)
            }
        }

        viewModel.rateDate.observe(this) { date ->
            binding.tvRateDate.text = "기준일: $date  |  출처: European Central Bank"
        }

        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { msg ->
            msg?.let { Toast.makeText(this, it, Toast.LENGTH_LONG).show() }
        }

        viewModel.fromCurrency.observe(this) { currency ->
            val idx = MainViewModel.CURRENCIES.indexOf(currency)
            if (binding.spinnerFrom.selectedItemPosition != idx) {
                isUpdatingSpinners = true
                binding.spinnerFrom.setSelection(idx)
                isUpdatingSpinners = false
            }
        }

        viewModel.toCurrency.observe(this) { currency ->
            val idx = MainViewModel.CURRENCIES.indexOf(currency)
            if (binding.spinnerTo.selectedItemPosition != idx) {
                isUpdatingSpinners = true
                binding.spinnerTo.setSelection(idx)
                isUpdatingSpinners = false
            }
        }
    }

    private fun formatAmount(amount: Double, currency: String): String {
        val fractionDigits = when (currency) {
            "KRW", "JPY" -> 0
            else -> 2
        }
        val formatter = NumberFormat.getNumberInstance(Locale.KOREA).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        return "${formatter.format(amount)} $currency"
    }
}
