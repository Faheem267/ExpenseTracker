package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    suspend fun addTransaction(transaction: Transaction): Long

    suspend fun updateTransaction(transaction: Transaction)

    suspend fun deleteTransaction(transaction: Transaction)

    suspend fun getTransactionById(id: Long): Transaction?

    fun observeAllTransactions(): Flow<List<Transaction>>

    fun observeTransactionsByDateRange(startDate: String, endDate: String): Flow<List<Transaction>>

    fun observeTransactionsByCategory(categoryId: Long): Flow<List<Transaction>>
}
