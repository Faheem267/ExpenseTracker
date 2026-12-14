package com.example.expensetracker.data.local

import com.example.expensetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultCategoriesTest {

    @Test
    fun `contains twelve unique default categories`() {
        val categories = DefaultCategories.all()

        assertEquals(12, categories.size)
        assertEquals(categories.size, categories.distinctBy { it.name to it.type }.size)
        assertTrue(categories.all { it.isDefault })
    }

    @Test
    fun `contains expected income and expense categories`() {
        val categories = DefaultCategories.all()
        val income = categories.filter { it.type == TransactionType.INCOME.name }
        val expense = categories.filter { it.type == TransactionType.EXPENSE.name }

        assertEquals(
            listOf("Salary", "Business", "Freelance", "Investment", "Other Income"),
            income.map { it.name },
        )
        assertEquals(
            listOf("Food", "Transport", "Shopping", "Bills", "Health", "Entertainment", "Other Expense"),
            expense.map { it.name },
        )
    }
}
