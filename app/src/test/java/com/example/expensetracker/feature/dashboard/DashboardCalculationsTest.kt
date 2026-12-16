package com.example.expensetracker.feature.dashboard

import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardCalculationsTest {

    @Test
    fun `calculates monthly income expense and balance`() {
        val month = YearMonth.of(2026, 12)
        val transactions = listOf(
            tx(1, 50000, TransactionType.INCOME, "2026-12-01"),
            tx(2, 2000, TransactionType.EXPENSE, "2026-12-05"),
            tx(3, 1500, TransactionType.EXPENSE, "2026-12-20"),
            tx(4, 9999, TransactionType.EXPENSE, "2026-11-30"),
        )

        val summary = calculateMonthlySummary(transactions, month)

        assertEquals(50000L, summary.totalIncomeMinor)
        assertEquals(3500L, summary.totalExpenseMinor)
        assertEquals(46500L, summary.balanceMinor)
    }

    @Test
    fun `empty month returns zeros`() {
        val summary = calculateMonthlySummary(emptyList(), YearMonth.of(2026, 12))
        assertEquals(0L, summary.totalIncomeMinor)
        assertEquals(0L, summary.totalExpenseMinor)
        assertEquals(0L, summary.balanceMinor)
    }

    @Test
    fun `filters transactions for selected month`() {
        val month = YearMonth.of(2026, 12)
        val transactions = listOf(
            tx(1, 100, TransactionType.INCOME, "2026-12-01"),
            tx(2, 200, TransactionType.EXPENSE, "2027-01-01"),
        )
        val result = filterTransactionsForMonth(transactions, month)
        assertEquals(listOf(1L), result.map { it.id })
    }

    private fun tx(id: Long, amount: Long, type: TransactionType, date: String) = Transaction(
        id = id,
        title = "t$id",
        amountMinor = amount,
        type = type,
        categoryId = 1L,
        note = null,
        transactionDate = date,
        createdAt = id,
    )
}
