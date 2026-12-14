package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.TransactionDao
import com.example.expensetracker.data.local.entity.TransactionEntity
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransactionRepositoryImplTest {

    private val dao = mockk<TransactionDao>()
    private val repository = TransactionRepositoryImpl(dao)

    private val transaction = Transaction(
        id = 10L,
        title = "Groceries",
        amountMinor = 15_050L,
        type = TransactionType.EXPENSE,
        categoryId = 3L,
        note = "Weekly shop",
        transactionDate = "2026-12-14",
        createdAt = 1_766_000_000_000L,
    )
    private val entity = TransactionEntity(
        id = 10L,
        title = "Groceries",
        amountMinor = 15_050L,
        type = "EXPENSE",
        categoryId = 3L,
        note = "Weekly shop",
        transactionDate = "2026-12-14",
        createdAt = 1_766_000_000_000L,
    )

    @Test
    fun `addTransaction maps to entity and returns dao id`() = runTest {
        coEvery { dao.insert(any()) } returns 42L

        val result = repository.addTransaction(transaction)

        assertEquals(42L, result)
        coVerify {
            dao.insert(
                match {
                    it.title == "Groceries" &&
                        it.amountMinor == 15_050L &&
                        it.type == "EXPENSE" &&
                        it.categoryId == 3L &&
                        it.note == "Weekly shop" &&
                        it.transactionDate == "2026-12-14" &&
                        it.createdAt == 1_766_000_000_000L
                },
            )
        }
    }

    @Test
    fun `updateTransaction delegates mapped entity`() = runTest {
        coEvery { dao.update(any()) } returns Unit

        repository.updateTransaction(transaction)

        coVerify { dao.update(match { it.id == 10L && it.amountMinor == 15_050L }) }
    }

    @Test
    fun `deleteTransaction delegates mapped entity`() = runTest {
        coEvery { dao.delete(any()) } returns Unit

        repository.deleteTransaction(transaction)

        coVerify { dao.delete(match { it.id == 10L }) }
    }

    @Test
    fun `getTransactionById maps entity to domain`() = runTest {
        coEvery { dao.getById(10L) } returns entity

        assertEquals(transaction, repository.getTransactionById(10L))
        coVerify(exactly = 1) { dao.getById(10L) }
    }

    @Test
    fun `getTransactionById returns null when not found`() = runTest {
        coEvery { dao.getById(99L) } returns null

        assertNull(repository.getTransactionById(99L))
    }

    @Test
    fun `observeAllTransactions maps entities`() = runTest {
        every { dao.observeAll() } returns flowOf(listOf(entity))

        assertEquals(listOf(transaction), repository.observeAllTransactions().first())
        verify(exactly = 1) { dao.observeAll() }
    }

    @Test
    fun `observeTransactionsByDateRange delegates dates and maps entities`() = runTest {
        every {
            dao.observeByDateRange("2026-12-01", "2026-12-31")
        } returns flowOf(listOf(entity))

        assertEquals(
            listOf(transaction),
            repository.observeTransactionsByDateRange("2026-12-01", "2026-12-31").first(),
        )
        verify(exactly = 1) { dao.observeByDateRange("2026-12-01", "2026-12-31") }
    }

    @Test
    fun `observeTransactionsByCategory delegates category and maps entities`() = runTest {
        every { dao.observeByCategory(3L) } returns flowOf(listOf(entity))

        assertEquals(
            listOf(transaction),
            repository.observeTransactionsByCategory(3L).first(),
        )
        verify(exactly = 1) { dao.observeByCategory(3L) }
    }
}
