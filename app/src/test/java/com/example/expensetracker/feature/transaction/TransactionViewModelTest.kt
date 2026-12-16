package com.example.expensetracker.feature.transaction

import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.SupportedCurrencies
import com.example.expensetracker.data.datastore.CurrencyPreferenceRepository
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.CategoryRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val transactionRepository = mockk<TransactionRepository>()
    private val categoryRepository = mockk<CategoryRepository>()
    private val currencyPreferenceRepository = FakeCurrencyPreferenceRepository()

    private val categoriesFlow = MutableStateFlow<List<Category>>(emptyList())
    private val transactionsFlow = MutableStateFlow<List<Transaction>>(emptyList())

    private val food = Category(id = 1L, name = "Food", type = TransactionType.EXPENSE, icon = "food", isDefault = true)
    private val salary = Category(id = 2L, name = "Salary", type = TransactionType.INCOME, icon = "salary", isDefault = true)

    private lateinit var viewModel: TransactionViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { categoryRepository.observeAllCategories() } returns categoriesFlow
        every { transactionRepository.observeAllTransactions() } returns transactionsFlow
        viewModel = TransactionViewModel(transactionRepository, categoryRepository, currencyPreferenceRepository)
        viewModel.setIoDispatcherForTest(dispatcher)
        viewModel.setClockForTest(Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneId.of("UTC")))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state loads empty transactions`() = runTest(dispatcher) {
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.transactions.isEmpty())
        assertEquals("2026-12-15", state.form.date)
        assertEquals(SupportedCurrencies.USD, state.currency)
        assertNull(state.errorMessage)
    }

    @Test
    fun `transactions are observed and mapped with category names`() = runTest(dispatcher) {
        categoriesFlow.value = listOf(food, salary)
        transactionsFlow.value = listOf(
            Transaction(
                id = 10L,
                title = "Lunch",
                amountMinor = 2500L,
                type = TransactionType.EXPENSE,
                categoryId = food.id,
                note = null,
                transactionDate = "2026-12-15",
                createdAt = 100L,
            )
        )
        advanceUntilIdle()

        val item = viewModel.uiState.value.transactions.single()
        assertEquals("Lunch", item.title)
        assertEquals("Food", item.categoryName)
        assertEquals(2500L, item.amountMinor)
    }

    @Test
    fun `save inserts valid expense transaction`() = runTest(dispatcher) {
        categoriesFlow.value = listOf(food)
        coEvery { transactionRepository.addTransaction(any()) } returns 99L
        advanceUntilIdle()

        viewModel.openAddForm()
        viewModel.onTitleChanged("Groceries")
        viewModel.onAmountChanged("150.50")
        viewModel.onTypeChanged(TransactionType.EXPENSE)
        viewModel.onCategorySelected(food.id)
        viewModel.onDateChanged("2026-12-15")
        viewModel.onNoteChanged("Weekly")
        viewModel.save()
        advanceUntilIdle()

        coVerify {
            transactionRepository.addTransaction(
                match {
                    it.id == 0L &&
                        it.title == "Groceries" &&
                        it.amountMinor == 15050L &&
                        it.type == TransactionType.EXPENSE &&
                        it.categoryId == food.id &&
                        it.note == "Weekly" &&
                        it.transactionDate == "2026-12-15" &&
                        it.createdAt == Instant.parse("2026-12-15T10:00:00Z").toEpochMilli()
                }
            )
        }
        assertFalse(viewModel.uiState.value.showForm)
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    fun `save updates existing transaction and preserves createdAt`() = runTest(dispatcher) {
        val existing = Transaction(
            id = 5L,
            title = "Old",
            amountMinor = 1000L,
            type = TransactionType.EXPENSE,
            categoryId = food.id,
            note = null,
            transactionDate = "2026-12-10",
            createdAt = 777L,
        )
        categoriesFlow.value = listOf(food)
        transactionsFlow.value = listOf(existing)
        coEvery { transactionRepository.getTransactionById(5L) } returns existing
        coEvery { transactionRepository.updateTransaction(any()) } returns Unit
        advanceUntilIdle()

        viewModel.openEditForm(5L)
        advanceUntilIdle()
        viewModel.onTitleChanged("Updated")
        viewModel.onAmountChanged("20.00")
        viewModel.save()
        advanceUntilIdle()

        coVerify {
            transactionRepository.updateTransaction(
                match {
                    it.id == 5L &&
                        it.title == "Updated" &&
                        it.amountMinor == 2000L &&
                        it.createdAt == 777L
                }
            )
        }
    }

    @Test
    fun `delete confirms and removes transaction`() = runTest(dispatcher) {
        val existing = Transaction(
            id = 5L,
            title = "Lunch",
            amountMinor = 1000L,
            type = TransactionType.EXPENSE,
            categoryId = food.id,
            note = null,
            transactionDate = "2026-12-10",
            createdAt = 777L,
        )
        categoriesFlow.value = listOf(food)
        transactionsFlow.value = listOf(existing)
        coEvery { transactionRepository.getTransactionById(5L) } returns existing
        coEvery { transactionRepository.deleteTransaction(existing) } returns Unit
        advanceUntilIdle()

        val item = viewModel.uiState.value.transactions.single()
        viewModel.requestDelete(item)
        assertEquals(item, viewModel.uiState.value.pendingDelete)
        viewModel.confirmDelete()
        advanceUntilIdle()

        coVerify { transactionRepository.deleteTransaction(existing) }
        assertNull(viewModel.uiState.value.pendingDelete)
    }

    @Test
    fun `invalid title shows validation error and does not save`() = runTest(dispatcher) {
        categoriesFlow.value = listOf(food)
        advanceUntilIdle()

        viewModel.openAddForm()
        viewModel.onTitleChanged("   ")
        viewModel.onAmountChanged("10.00")
        viewModel.onCategorySelected(food.id)
        viewModel.save()
        advanceUntilIdle()

        assertEquals("Title is required.", viewModel.uiState.value.form.titleError)
        coVerify(exactly = 0) { transactionRepository.addTransaction(any()) }
    }

    @Test
    fun `invalid amount shows validation error`() = runTest(dispatcher) {
        categoriesFlow.value = listOf(food)
        advanceUntilIdle()

        viewModel.openAddForm()
        viewModel.onTitleChanged("Lunch")
        viewModel.onAmountChanged("0")
        viewModel.onCategorySelected(food.id)
        viewModel.save()
        advanceUntilIdle()

        assertEquals("Enter a valid amount greater than zero.", viewModel.uiState.value.form.amountError)
        coVerify(exactly = 0) { transactionRepository.addTransaction(any()) }
    }

    @Test
    fun `missing category shows validation error`() = runTest(dispatcher) {
        categoriesFlow.value = listOf(food)
        advanceUntilIdle()

        viewModel.openAddForm()
        viewModel.onTitleChanged("Lunch")
        viewModel.onAmountChanged("10.00")
        viewModel.save()
        advanceUntilIdle()

        assertEquals("Select a category.", viewModel.uiState.value.form.categoryError)
    }

    @Test
    fun `repository save error is surfaced`() = runTest(dispatcher) {
        categoriesFlow.value = listOf(food)
        coEvery { transactionRepository.addTransaction(any()) } throws RuntimeException("db down")
        advanceUntilIdle()

        viewModel.openAddForm()
        viewModel.onTitleChanged("Lunch")
        viewModel.onAmountChanged("10.00")
        viewModel.onCategorySelected(food.id)
        viewModel.save()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertTrue(state.showForm)
        assertEquals("db down", state.form.generalError)
    }

    private class FakeCurrencyPreferenceRepository : CurrencyPreferenceRepository {
        private val flow = MutableStateFlow(SupportedCurrencies.USD)
        override val selectedCurrency: Flow<AppCurrency> = flow
        override suspend fun setCurrency(code: String) {
            flow.value = SupportedCurrencies.fromCode(code)
        }
    }
}
