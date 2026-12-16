package com.example.expensetracker.feature.dashboard

import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.SupportedCurrencies
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.feature.transaction.TransactionListItemUi
import java.time.YearMonth

data class DashboardUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val currency: AppCurrency = SupportedCurrencies.USD,
    val totalIncomeMinor: Long = 0L,
    val totalExpenseMinor: Long = 0L,
    val balanceMinor: Long = 0L,
    val recentTransactions: List<TransactionListItemUi> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
) {
    val hasTransactionsForMonth: Boolean get() = totalIncomeMinor != 0L || totalExpenseMinor != 0L || recentTransactions.isNotEmpty()
}
