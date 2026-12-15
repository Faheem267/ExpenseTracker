package com.example.expensetracker.data.local

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.expensetracker.data.local.dao.CategoryDao
import com.example.expensetracker.data.local.dao.TransactionDao
import com.example.expensetracker.data.local.entity.CategoryEntity
import com.example.expensetracker.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseDatabaseTest {

    private lateinit var database: ExpenseDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var transactionDao: TransactionDao

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(context, ExpenseDatabase::class.java).build()
        categoryDao = database.categoryDao()
        transactionDao = database.transactionDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndRetrieveCategory() = runTest {
        val id = categoryDao.insert(expenseCategory())

        val stored = categoryDao.getById(id)

        assertEquals(expenseCategory().copy(id = id), stored)
    }

    @Test
    fun updateCategory() = runTest {
        val id = categoryDao.insert(expenseCategory())

        categoryDao.update(expenseCategory().copy(id = id, name = "Groceries"))

        assertEquals("Groceries", categoryDao.getById(id)?.name)
    }

    @Test
    fun observeAllCategoriesEmitsUpdates() = runTest {
        categoryDao.insert(expenseCategory())

        val categories = categoryDao.observeAll().first()

        assertEquals(1, categories.size)
        assertEquals("Food", categories.single().name)
    }

    @Test
    fun observeCategoriesByTypeFiltersCorrectly() = runTest {
        categoryDao.insert(expenseCategory())
        categoryDao.insert(incomeCategory())

        val expense = categoryDao.observeByType("EXPENSE").first()

        assertEquals(listOf("Food"), expense.map { it.name })
    }

    @Test
    fun deleteCategoryWithoutTransactionsSucceeds() = runTest {
        val id = categoryDao.insert(expenseCategory())

        categoryDao.delete(expenseCategory().copy(id = id))

        assertNull(categoryDao.getById(id))
    }

    @Test
    fun insertAndRetrieveTransaction() = runTest {
        val categoryId = categoryDao.insert(expenseCategory())

        val id = transactionDao.insert(expenseTransaction(categoryId))

        assertEquals(expenseTransaction(categoryId).copy(id = id), transactionDao.getById(id))
    }

    @Test
    fun updateTransaction() = runTest {
        val categoryId = categoryDao.insert(expenseCategory())
        val id = transactionDao.insert(expenseTransaction(categoryId))

        transactionDao.update(
            expenseTransaction(categoryId).copy(id = id, title = "Groceries", amountMinor = 20_000L),
        )

        val stored = transactionDao.getById(id)
        assertEquals("Groceries", stored?.title)
        assertEquals(20_000L, stored?.amountMinor)
    }

    @Test
    fun deleteTransaction() = runTest {
        val categoryId = categoryDao.insert(expenseCategory())
        val id = transactionDao.insert(expenseTransaction(categoryId))

        transactionDao.delete(expenseTransaction(categoryId).copy(id = id))

        assertNull(transactionDao.getById(id))
    }

    @Test
    fun observeAllTransactionsOrdersByDateDescending() = runTest {
        val categoryId = categoryDao.insert(expenseCategory())
        transactionDao.insert(expenseTransaction(categoryId, date = "2026-12-01"))
        transactionDao.insert(expenseTransaction(categoryId, date = "2026-12-14"))

        val transactions = transactionDao.observeAll().first()

        assertEquals(listOf("2026-12-14", "2026-12-01"), transactions.map { it.transactionDate })
    }

    @Test
    fun observeTransactionsByDateRangeIsInclusive() = runTest {
        val categoryId = categoryDao.insert(expenseCategory())
        transactionDao.insert(expenseTransaction(categoryId, date = "2026-11-30"))
        transactionDao.insert(expenseTransaction(categoryId, date = "2026-12-01"))
        transactionDao.insert(expenseTransaction(categoryId, date = "2026-12-31"))
        transactionDao.insert(expenseTransaction(categoryId, date = "2027-01-01"))

        val transactions = transactionDao.observeByDateRange("2026-12-01", "2026-12-31").first()

        assertEquals(
            listOf("2026-12-31", "2026-12-01"),
            transactions.map { it.transactionDate },
        )
    }

    @Test
    fun observeTransactionsByCategoryFiltersCorrectly() = runTest {
        val foodId = categoryDao.insert(expenseCategory())
        val transportId = categoryDao.insert(expenseCategory().copy(name = "Transport"))
        transactionDao.insert(expenseTransaction(foodId, title = "Lunch"))
        transactionDao.insert(expenseTransaction(transportId, title = "Bus"))

        val transactions = transactionDao.observeByCategory(foodId).first()

        assertEquals(listOf("Lunch"), transactions.map { it.title })
    }

    @Test
    fun deletingReferencedCategoryFails() = runTest {
        val category = expenseCategory()
        val categoryId = categoryDao.insert(category)
        transactionDao.insert(expenseTransaction(categoryId))

        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking { categoryDao.delete(category.copy(id = categoryId)) }
        }

        assertTrue(categoryDao.getById(categoryId) != null)
    }

    @Test
    fun deletingTransactionAllowsCategoryDeletion() = runTest {
        val category = expenseCategory()
        val categoryId = categoryDao.insert(category)
        val transaction = expenseTransaction(categoryId)
        val transactionId = transactionDao.insert(transaction)

        transactionDao.delete(transaction.copy(id = transactionId))
        categoryDao.delete(category.copy(id = categoryId))

        assertNull(categoryDao.getById(categoryId))
    }

    @Test
    fun insertingTransactionWithUnknownCategoryFails() = runTest {
        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking { transactionDao.insert(expenseTransaction(categoryId = 999L)) }
        }
    }

    @Test
    fun defaultCategoriesAreSeededOnlyOnCreation() = runTest {
        val seeded = Room.inMemoryDatabaseBuilder(context, ExpenseDatabase::class.java)
            .addCallback(DefaultCategorySeedCallback())
            .build()

        try {
            val categories = seeded.categoryDao().observeAll().first()

            assertEquals(12, categories.size)
            assertEquals(5, categories.count { it.type == "INCOME" })
            assertEquals(7, categories.count { it.type == "EXPENSE" })
            assertTrue(categories.all { it.isDefault })
        } finally {
            seeded.close()
        }
    }

    @Test
    fun transactionChangesArePersistedAndObserved() = runTest {
        val categoryId = categoryDao.insert(expenseCategory())
        val insertedId = transactionDao.insert(expenseTransaction(categoryId, title = "Coffee"))

        val afterInsert = transactionDao.observeAll().first()
        assertEquals(listOf("Coffee"), afterInsert.map { it.title })

        transactionDao.update(
            expenseTransaction(categoryId, title = "Coffee updated").copy(id = insertedId)
        )
        val afterUpdate = transactionDao.observeAll().first()
        assertEquals("Coffee updated", afterUpdate.single().title)

        transactionDao.delete(expenseTransaction(categoryId).copy(id = insertedId))
        val afterDelete = transactionDao.observeAll().first()
        assertTrue(afterDelete.isEmpty())
    }

    private fun expenseCategory() = CategoryEntity(
        name = "Food",
        type = "EXPENSE",
        icon = "food",
        isDefault = true,
    )

    private fun incomeCategory() = CategoryEntity(
        name = "Salary",
        type = "INCOME",
        icon = "salary",
        isDefault = true,
    )

    private fun expenseTransaction(
        categoryId: Long,
        title: String = "Groceries",
        date: String = "2026-12-14",
    ) = TransactionEntity(
        title = title,
        amountMinor = 15_050L,
        type = "EXPENSE",
        categoryId = categoryId,
        note = "Weekly shop",
        transactionDate = date,
        createdAt = 1_766_000_000_000L,
    )
}

