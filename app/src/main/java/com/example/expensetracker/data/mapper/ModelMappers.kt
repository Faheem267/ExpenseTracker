package com.example.expensetracker.data.mapper

import com.example.expensetracker.data.local.entity.CategoryEntity
import com.example.expensetracker.data.local.entity.TransactionEntity
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType

internal fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    type = TransactionType.valueOf(type),
    icon = icon,
    isDefault = isDefault,
)

internal fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    type = type.name,
    icon = icon,
    isDefault = isDefault,
)

internal fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    title = title,
    amountMinor = amountMinor,
    type = TransactionType.valueOf(type),
    categoryId = categoryId,
    note = note,
    transactionDate = transactionDate,
    createdAt = createdAt,
)

internal fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    title = title,
    amountMinor = amountMinor,
    type = type.name,
    categoryId = categoryId,
    note = note,
    transactionDate = transactionDate,
    createdAt = createdAt,
)
