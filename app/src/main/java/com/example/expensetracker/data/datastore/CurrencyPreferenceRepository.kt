package com.example.expensetracker.data.datastore

import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.SupportedCurrencies
import kotlinx.coroutines.flow.Flow

interface CurrencyPreferenceRepository {
    val selectedCurrency: Flow<AppCurrency>
    suspend fun setCurrency(code: String)
}
