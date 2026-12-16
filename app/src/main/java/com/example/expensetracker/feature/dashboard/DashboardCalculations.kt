package com.example.expensetracker.feature.dashboard

import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.feature.transaction.TransactionListItemUi
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeParseException

data class MonthlySummary(
    val totalIncomeMinor: Long,
    val totalExpenseMinor: Long,
) {
    val balanceMinor: Long get() = totalIncomeMinor - totalExpenseMinor
}

fun calculateMonthlySummary(transactions: List<Transaction>, month: YearMonth): MonthlySummary {
    var income = 0L
    var expense = 0L
    transactions.forEach { transaction ->
        val date = parseIsoDateOrNull(transaction.transactionDate) ?: return@forEach
        if (YearMonth.from(date) != month) return@forEach
        when (transaction.type) {
            TransactionType.INCOME -> income += transaction.amountMinor
            TransactionType.EXPENSE -> expense += transaction.amountMinor
        }
    }
    return MonthlySummary(totalIncomeMinor = income, totalExpenseMinor = expense)
}

fun filterTransactionsForMonth(transactions: List<Transaction>, month: YearMonth): List<Transaction> =
    transactions.filter { transaction ->
        parseIsoDateOrNull(transaction.transactionDate)?.let { YearMonth.from(it) == month } == true
    }

fun parseIsoDateOrNull(value: String): LocalDate? = try {
    LocalDate.parse(value)
} catch (_: DateTimeParseException) {
    null
}
