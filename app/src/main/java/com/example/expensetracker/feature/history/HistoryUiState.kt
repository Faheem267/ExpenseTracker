package com.example.expensetracker.feature.history

import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.SupportedCurrencies
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.feature.transaction.TransactionListItemUi

enum class HistoryTypeFilter { ALL, INCOME, EXPENSE }

data class HistoryUiState(
    val query: String = "",
    val typeFilter: HistoryTypeFilter = HistoryTypeFilter.ALL,
    val selectedCategoryId: Long? = null,
    val startDate: String = "",
    val endDate: String = "",
    val categories: List<Category> = emptyList(),
    val currency: AppCurrency = SupportedCurrencies.USD,
    val allTransactions: List<TransactionListItemUi> = emptyList(),
    val filteredTransactions: List<TransactionListItemUi> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
