package com.example.expensetracker.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.datastore.CurrencyPreferenceRepository
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.repository.CategoryRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import com.example.expensetracker.feature.transaction.TransactionListItemUi
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HistoryViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    currencyPreferenceRepository: CurrencyPreferenceRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val typeFilter = MutableStateFlow(HistoryTypeFilter.ALL)
    private val selectedCategoryId = MutableStateFlow<Long?>(null)
    private val startDate = MutableStateFlow("")
    private val endDate = MutableStateFlow("")

    private data class Filters(
        val query: String,
        val typeFilter: HistoryTypeFilter,
        val categoryId: Long?,
        val startDate: String,
        val endDate: String,
    )

    private val filters = combine(query, typeFilter, selectedCategoryId, startDate, endDate) { q, t, c, s, e ->
        Filters(q, t, c, s, e)
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        filters,
        transactionRepository.observeAllTransactions(),
        categoryRepository.observeAllCategories(),
        currencyPreferenceRepository.selectedCurrency,
    ) { f, transactions, categories, currency ->
        val categoryNames = categories.associate { it.id to it.name }
        val all = transactions.map { it.toListItem(categoryNames[it.categoryId]) }
        val filtered = filterHistoryItems(all, f.query, f.typeFilter, f.categoryId, f.startDate, f.endDate)
        HistoryUiState(
            query = f.query,
            typeFilter = f.typeFilter,
            selectedCategoryId = f.categoryId,
            startDate = f.startDate,
            endDate = f.endDate,
            categories = categories,
            currency = currency,
            allTransactions = all,
            filteredTransactions = filtered,
            isLoading = false,
        )
    }.catch { e ->
        emit(HistoryUiState(isLoading = false, errorMessage = e.message ?: "Unable to load history."))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, HistoryUiState())

    fun onQueryChanged(value: String) { query.value = value }
    fun onTypeFilterChanged(value: HistoryTypeFilter) { typeFilter.value = value }
    fun onCategorySelected(categoryId: Long?) { selectedCategoryId.value = categoryId }
    fun onStartDateChanged(value: String) { startDate.value = value }
    fun onEndDateChanged(value: String) { endDate.value = value }
    fun clearFilters() {
        query.value = ""
        typeFilter.value = HistoryTypeFilter.ALL
        selectedCategoryId.value = null
        startDate.value = ""
        endDate.value = ""
    }

    private fun Transaction.toListItem(categoryName: String?): TransactionListItemUi =
        TransactionListItemUi(
            id = id,
            title = title,
            categoryName = categoryName ?: "Unknown category",
            categoryId = categoryId,
            date = transactionDate,
            type = type,
            amountMinor = amountMinor,
            note = note,
        )
}
