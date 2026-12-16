package com.example.expensetracker.feature.history

import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.feature.transaction.TransactionListItemUi
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryFiltersTest {
    private val items = listOf(
        item(1, "Salary", "Monthly", 1, TransactionType.INCOME, "2026-12-01"),
        item(2, "Groceries", "Food", 2, TransactionType.EXPENSE, "2026-12-10"),
        item(3, "Bus", "Transport note", 3, TransactionType.EXPENSE, "2026-11-30"),
    )

    @Test
    fun `search matches title and note`() {
        assertEquals(listOf(2L), filterHistoryItems(items, "gro", HistoryTypeFilter.ALL, null, "", "").map { it.id })
        assertEquals(listOf(3L), filterHistoryItems(items, "transport", HistoryTypeFilter.ALL, null, "", "").map { it.id })
    }

    @Test
    fun `filters by type`() {
        assertEquals(listOf(1L), filterHistoryItems(items, "", HistoryTypeFilter.INCOME, null, "", "").map { it.id })
        assertEquals(listOf(2L, 3L), filterHistoryItems(items, "", HistoryTypeFilter.EXPENSE, null, "", "").map { it.id })
    }

    @Test
    fun `filters by category`() {
        assertEquals(listOf(2L), filterHistoryItems(items, "", HistoryTypeFilter.ALL, 2L, "", "").map { it.id })
    }

    @Test
    fun `filters by date range`() {
        assertEquals(listOf(1L, 2L), filterHistoryItems(items, "", HistoryTypeFilter.ALL, null, "2026-12-01", "2026-12-31").map { it.id })
    }

    private fun item(id: Long, title: String, note: String?, categoryId: Long, type: TransactionType, date: String) =
        TransactionListItemUi(id, title, "Cat$categoryId", categoryId, date, type, 100L, note)
}
