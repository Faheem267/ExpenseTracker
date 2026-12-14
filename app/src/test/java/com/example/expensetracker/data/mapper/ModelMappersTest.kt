package com.example.expensetracker.data.mapper

import com.example.expensetracker.data.local.entity.CategoryEntity
import com.example.expensetracker.data.local.entity.TransactionEntity
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class ModelMappersTest {

    @Test
    fun `category entity maps to domain`() {
        val entity = CategoryEntity(
            id = 1L,
            name = "Food",
            type = "EXPENSE",
            icon = "food",
            isDefault = true,
        )

        val domain = entity.toDomain()

        assertEquals(
            Category(id = 1L, name = "Food", type = TransactionType.EXPENSE, icon = "food", isDefault = true),
            domain,
        )
    }

    @Test
    fun `category domain maps to entity`() {
        val domain = Category(
            id = 2L,
            name = "Salary",
            type = TransactionType.INCOME,
            icon = "salary",
            isDefault = true,
        )

        val entity = domain.toEntity()

        assertEquals(
            CategoryEntity(id = 2L, name = "Salary", type = "INCOME", icon = "salary", isDefault = true),
            entity,
        )
    }

    @Test
    fun `transaction entity maps to domain`() {
        val entity = TransactionEntity(
            id = 10L,
            title = "Groceries",
            amountMinor = 15050L,
            type = "EXPENSE",
            categoryId = 3L,
            note = "Weekly shop",
            transactionDate = "2026-12-14",
            createdAt = 1_765_670_400_000L,
        )

        val domain = entity.toDomain()

        assertEquals(
            Transaction(
                id = 10L,
                title = "Groceries",
                amountMinor = 15050L,
                type = TransactionType.EXPENSE,
                categoryId = 3L,
                note = "Weekly shop",
                transactionDate = "2026-12-14",
                createdAt = 1_765_670_400_000L,
            ),
            domain,
        )
    }

    @Test
    fun `transaction domain maps to entity`() {
        val domain = Transaction(
            id = 11L,
            title = "Salary",
            amountMinor = 25_000_000L,
            type = TransactionType.INCOME,
            categoryId = 1L,
            note = null,
            transactionDate = "2026-12-01",
            createdAt = 1_765_670_500_000L,
        )

        val entity = domain.toEntity()

        assertEquals(
            TransactionEntity(
                id = 11L,
                title = "Salary",
                amountMinor = 25_000_000L,
                type = "INCOME",
                categoryId = 1L,
                note = null,
                transactionDate = "2026-12-01",
                createdAt = 1_765_670_500_000L,
            ),
            entity,
        )
    }
}
