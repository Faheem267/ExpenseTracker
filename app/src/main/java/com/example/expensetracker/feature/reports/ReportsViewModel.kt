package com.example.expensetracker.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.core.money.SupportedCurrencies
import com.example.expensetracker.data.datastore.CurrencyPreferenceRepository
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.CategoryRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import com.example.expensetracker.feature.dashboard.calculateMonthlySummary
import com.example.expensetracker.feature.dashboard.filterTransactionsForMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ReportsViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    currencyPreferenceRepository: CurrencyPreferenceRepository,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<ReportsUiState> = combine(
        selectedMonth,
        transactionRepository.observeAllTransactions(),
        categoryRepository.observeAllCategories(),
        currencyPreferenceRepository.selectedCurrency,
    ) { month, transactions, categories, currency ->
        val summary = calculateMonthlySummary(transactions, month)
        val monthTransactions = filterTransactionsForMonth(transactions, month)
        val categoryNames = categories.associate { it.id to it.name }
        val expenseTotals = monthTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryId }
            .map { (categoryId, items) ->
                val total = items.sumOf { it.amountMinor }
                categoryId to total
            }
            .sortedByDescending { it.second }

        val totalExpense = summary.totalExpenseMinor.coerceAtLeast(0L)
        val breakdown = expenseTotals.map { (categoryId, total) ->
            CategoryExpenseBreakdown(
                categoryName = categoryNames[categoryId] ?: "Unknown category",
                amountMinor = total,
                percentOfTotal = if (totalExpense == 0L) 0f else (total.toFloat() / totalExpense.toFloat()),
            )
        }

        ReportsUiState(
            selectedMonth = month,
            currency = currency,
            totalIncomeMinor = summary.totalIncomeMinor,
            totalExpenseMinor = summary.totalExpenseMinor,
            netBalanceMinor = summary.balanceMinor,
            categoryBreakdown = breakdown,
            isLoading = false,
        )
    }.catch { e ->
        emit(ReportsUiState(isLoading = false))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ReportsUiState())

    fun previousMonth() { selectedMonth.value = selectedMonth.value.minusMonths(1) }
    fun nextMonth() { selectedMonth.value = selectedMonth.value.plusMonths(1) }
}
