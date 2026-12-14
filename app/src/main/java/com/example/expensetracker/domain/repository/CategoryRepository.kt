package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    suspend fun addCategory(category: Category): Long

    suspend fun updateCategory(category: Category)

    suspend fun deleteCategory(category: Category)

    suspend fun getCategoryById(id: Long): Category?

    fun observeAllCategories(): Flow<List<Category>>

    fun observeCategoriesByType(type: TransactionType): Flow<List<Category>>
}
