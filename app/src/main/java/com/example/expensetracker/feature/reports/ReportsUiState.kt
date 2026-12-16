package com.example.expensetracker.feature.reports

import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.SupportedCurrencies
import java.time.YearMonth

data class CategoryExpenseBreakdown(
    val categoryName: String,
    val amountMinor: Long,
    val percentOfTotal: Float,
)

data class ReportsUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val currency: AppCurrency = SupportedCurrencies.USD,
    val totalIncomeMinor: Long = 0L,
    val totalExpenseMinor: Long = 0L,
    val netBalanceMinor: Long = 0L,
    val categoryBreakdown: List<CategoryExpenseBreakdown> = emptyList(),
    val isLoading: Boolean = true,
)
