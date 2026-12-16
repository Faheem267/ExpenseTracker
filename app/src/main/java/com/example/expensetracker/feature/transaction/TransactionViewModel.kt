package com.example.expensetracker.feature.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.MoneyFormatter
import com.example.expensetracker.core.money.SupportedCurrencies
import com.example.expensetracker.data.datastore.CurrencyPreferenceRepository
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.CategoryRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val currencyPreferenceRepository: CurrencyPreferenceRepository,
) : ViewModel() {

    private var clock: Clock = Clock.systemDefaultZone()
    private var ioDispatcher: CoroutineDispatcher = Dispatchers.IO
    private var observeJob: Job? = null

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    internal fun setClockForTest(clock: Clock) {
        this.clock = clock
        _uiState.update { state ->
            if (state.form.isEditing) state else state.copy(form = state.form.copy(date = currentDate()))
        }
    }

    internal fun setIoDispatcherForTest(dispatcher: CoroutineDispatcher) {
        this.ioDispatcher = dispatcher
    }

    private fun observeData() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            combine(
                transactionRepository.observeAllTransactions(),
                categoryRepository.observeAllCategories(),
                currencyPreferenceRepository.selectedCurrency,
            ) { transactions, categories, currency ->
                val categoryNames = categories.associate { it.id to it.name }
                val items = transactions.map { it.toListItem(categoryNames[it.categoryId]) }
                _uiState.update { state ->
                    val selectedCategoryStillValid = state.form.categoryId?.let { selectedId ->
                        categories.any { it.id == selectedId && it.type == state.form.type }
                    } ?: false
                    state.copy(
                        transactions = items,
                        categories = categories,
                        currency = currency,
                        isLoading = false,
                        errorMessage = null,
                        form = state.form.copy(
                            categoryId = if (selectedCategoryStillValid) state.form.categoryId else null,
                        ),
                    )
                }
            }.catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Unable to load transactions.",
                    )
                }
            }.collect()
        }
    }

    fun retry() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        observeData()
    }

    fun openAddForm() {
        _uiState.update {
            it.copy(
                showForm = true,
                form = TransactionFormState(date = currentDate()),
                errorMessage = null,
            )
        }
    }

    fun openEditForm(transactionId: Long) {
        viewModelScope.launch(ioDispatcher) {
            val transaction = runCatching { transactionRepository.getTransactionById(transactionId) }
                .getOrElse { throwable ->
                    _uiState.update {
                        it.copy(errorMessage = throwable.message ?: "Unable to open transaction.")
                    }
                    return@launch
                }
            if (transaction == null) {
                _uiState.update { it.copy(errorMessage = "Transaction not found.") }
                return@launch
            }
            val currency = _uiState.value.currency
            _uiState.update {
                it.copy(
                    showForm = true,
                    errorMessage = null,
                    form = transaction.toFormState(currency),
                )
            }
        }
    }

    fun dismissForm() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(showForm = false, form = TransactionFormState(date = currentDate())) }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(form = it.form.copy(title = value, titleError = null, generalError = null)) }
    }

    fun onAmountChanged(value: String) {
        _uiState.update { it.copy(form = it.form.copy(amountInput = value, amountError = null, generalError = null)) }
    }

    fun onTypeChanged(type: TransactionType) {
        _uiState.update { state ->
            val categoryStillValid = state.form.categoryId?.let { selectedId ->
                state.categories.any { it.id == selectedId && it.type == type }
            } ?: false
            state.copy(
                form = state.form.copy(
                    type = type,
                    categoryId = if (categoryStillValid) state.form.categoryId else null,
                    categoryError = null,
                    generalError = null,
                ),
            )
        }
    }

    fun onCategorySelected(categoryId: Long) {
        _uiState.update { it.copy(form = it.form.copy(categoryId = categoryId, categoryError = null, generalError = null)) }
    }

    fun onDateChanged(value: String) {
        _uiState.update { it.copy(form = it.form.copy(date = value, dateError = null, generalError = null)) }
    }

    fun onNoteChanged(value: String) {
        _uiState.update { it.copy(form = it.form.copy(note = value, generalError = null)) }
    }

    fun save() {
        val snapshot = _uiState.value
        if (snapshot.isSaving) return

        val form = snapshot.form
        val title = form.title.trim()
        val currency = snapshot.currency
        val amountMinor = parseAmountToMinorUnits(form.amountInput, currency)
        val note = form.note.trim().ifBlank { null }

        val titleError = if (title.isBlank()) "Title is required." else null
        val amountError = when {
            form.amountInput.trim().isBlank() -> "Amount is required."
            amountMinor == null -> "Enter a valid amount greater than zero."
            else -> null
        }
        val categoryError = when {
            form.categoryId == null -> "Select a category."
            snapshot.categories.none { it.id == form.categoryId && it.type == form.type } -> "Select a valid category."
            else -> null
        }
        val dateError = when {
            form.date.trim().isBlank() -> "Date is required."
            !isValidIsoDate(form.date) -> "Enter a valid date (yyyy-MM-dd)."
            else -> null
        }

        if (titleError != null || amountError != null || categoryError != null || dateError != null) {
            _uiState.update {
                it.copy(
                    form = it.form.copy(
                        titleError = titleError,
                        amountError = amountError,
                        categoryError = categoryError,
                        dateError = dateError,
                        generalError = null,
                    ),
                )
            }
            return
        }

        val categoryId = form.categoryId ?: return
        val validAmount = amountMinor ?: return
        val transaction = Transaction(
            id = form.editingId ?: 0L,
            title = title,
            amountMinor = validAmount,
            type = form.type,
            categoryId = categoryId,
            note = note,
            transactionDate = form.date.trim(),
            createdAt = if (form.editingId == null) clock.millis() else 0L,
        )

        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isSaving = true, form = it.form.copy(generalError = null)) }
            val result = runCatching {
                if (form.editingId == null) {
                    transactionRepository.addTransaction(transaction.copy(createdAt = clock.millis()))
                } else {
                    val existing = transactionRepository.getTransactionById(form.editingId)
                    val createdAt = existing?.createdAt ?: clock.millis()
                    transactionRepository.updateTransaction(transaction.copy(createdAt = createdAt))
                }
            }
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        state.copy(
                            isSaving = false,
                            showForm = false,
                            form = TransactionFormState(date = currentDate()),
                            errorMessage = null,
                        )
                    },
                    onFailure = { throwable ->
                        state.copy(
                            isSaving = false,
                            form = state.form.copy(
                                generalError = throwable.message ?: "Unable to save transaction.",
                            ),
                        )
                    },
                )
            }
        }
    }

    fun requestDelete(transaction: TransactionListItemUi) {
        _uiState.update { it.copy(pendingDelete = transaction) }
    }

    fun dismissDelete() {
        _uiState.update { it.copy(pendingDelete = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.pendingDelete ?: return
        if (_uiState.value.isSaving) return
        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isSaving = true) }
            val result = runCatching {
                val existing = transactionRepository.getTransactionById(target.id)
                    ?: throw IllegalStateException("Transaction not found.")
                transactionRepository.deleteTransaction(existing)
            }
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        state.copy(
                            isSaving = false,
                            pendingDelete = null,
                            errorMessage = null,
                        )
                    },
                    onFailure = { throwable ->
                        state.copy(
                            isSaving = false,
                            pendingDelete = null,
                            errorMessage = throwable.message ?: "Unable to delete transaction.",
                        )
                    },
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun currentDate(): String = java.time.LocalDate.now(clock).format(ISO_DATE_FORMATTER)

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
