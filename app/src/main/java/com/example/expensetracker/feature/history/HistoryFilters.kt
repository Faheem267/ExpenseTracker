package com.example.expensetracker.feature.history

import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.feature.transaction.TransactionListItemUi
import java.time.LocalDate
import java.time.format.DateTimeParseException

fun filterHistoryItems(
    items: List<TransactionListItemUi>,
    query: String,
    typeFilter: HistoryTypeFilter,
    categoryId: Long?,
    startDate: String,
    endDate: String,
): List<TransactionListItemUi> {
    val q = query.trim().lowercase()
    val start = startDate.trim().takeIf { it.isNotEmpty() }?.let(::parseDateOrNull)
    val end = endDate.trim().takeIf { it.isNotEmpty() }?.let(::parseDateOrNull)
    return items.filter { item ->
        val matchesQuery = q.isBlank() || item.title.lowercase().contains(q) || (item.note?.lowercase()?.contains(q) == true)
        val matchesType = when (typeFilter) {
            HistoryTypeFilter.ALL -> true
            HistoryTypeFilter.INCOME -> item.type == TransactionType.INCOME
            HistoryTypeFilter.EXPENSE -> item.type == TransactionType.EXPENSE
        }
        val matchesCategory = categoryId == null || item.categoryId == categoryId
        val itemDate = parseDateOrNull(item.date)
        val matchesStart = start == null || (itemDate != null && !itemDate.isBefore(start))
        val matchesEnd = end == null || (itemDate != null && !itemDate.isAfter(end))
        matchesQuery && matchesType && matchesCategory && matchesStart && matchesEnd
    }
}

private fun parseDateOrNull(value: String): LocalDate? = try {
    LocalDate.parse(value)
} catch (_: DateTimeParseException) {
    null
}
