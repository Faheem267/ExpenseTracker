package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.TransactionDao
import com.example.expensetracker.data.mapper.toDomain
import com.example.expensetracker.data.mapper.toEntity
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.repository.TransactionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
) : TransactionRepository {
    override suspend fun addTransaction(transaction: Transaction): Long =
        transactionDao.insert(transaction.toEntity())

    override suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.update(transaction.toEntity())
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.delete(transaction.toEntity())
    }

    override suspend fun getTransactionById(id: Long): Transaction? =
        transactionDao.getById(id)?.toDomain()

    override fun observeAllTransactions(): Flow<List<Transaction>> =
        transactionDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeTransactionsByDateRange(
        startDate: String,
        endDate: String,
    ): Flow<List<Transaction>> =
        transactionDao.observeByDateRange(startDate, endDate)
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeTransactionsByCategory(categoryId: Long): Flow<List<Transaction>> =
        transactionDao.observeByCategory(categoryId)
            .map { entities -> entities.map { it.toDomain() } }
}
