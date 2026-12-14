package com.example.expensetracker.domain.model

data class Transaction(
    val id: Long = 0,
    val title: String,
    val amountMinor: Long,
    val type: TransactionType,
    val categoryId: Long,
    val note: String?,
    val transactionDate: String,
    val createdAt: Long,
)
