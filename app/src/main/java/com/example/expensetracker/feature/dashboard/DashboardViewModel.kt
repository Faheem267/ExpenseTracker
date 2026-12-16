package com.example.expensetracker.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.core.money.SupportedCurrencies
import com.example.expensetracker.data.datastore.CurrencyPreferenceRepository
import com.example.expensetracker.domain.repository.CategoryRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import com.example.expensetracker.feature.transaction.TransactionListItemUi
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
class DashboardViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    currencyPreferenceRepository: CurrencyPreferenceRepository,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<DashboardUiState> = combine(
        selectedMonth,
        transactionRepository.observeAllTransactions(),
        categoryRepository.observeAllCategories(),
        currencyPreferenceRepository.selectedCurrency,
    ) { month, transactions, categories, currency ->
        val monthTransactions = filterTransactionsForMonth(transactions, month)
            .sortedWith(compareByDescending<com.example.expensetracker.domain.model.Transaction> { it.transactionDate }.thenByDescending { it.createdAt })
        val summary = calculateMonthlySummary(transactions, month)
        val categoryNames = categories.associate { it.id to it.name }
        DashboardUiState(
            selectedMonth = month,
            currency = currency,
            totalIncomeMinor = summary.totalIncomeMinor,
            totalExpenseMinor = summary.totalExpenseMinor,
            balanceMinor = summary.balanceMinor,
            recentTransactions = monthTransactions.take(5).map { t ->
                TransactionListItemUi(
                    id = t.id,
                    title = t.title,
                    categoryName = categoryNames[t.categoryId] ?: "Unknown category",
                    categoryId = t.categoryId,
                    date = t.transactionDate,
                    type = t.type,
                    amountMinor = t.amountMinor,
                    note = t.note,
                )
            },
            isLoading = false,
        )
    }.catch { e ->
        emit(DashboardUiState(isLoading = false, errorMessage = e.message ?: "Unable to load dashboard."))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DashboardUiState())

    fun previousMonth() { selectedMonth.value = selectedMonth.value.minusMonths(1) }
    fun nextMonth() { selectedMonth.value = selectedMonth.value.plusMonths(1) }
}
