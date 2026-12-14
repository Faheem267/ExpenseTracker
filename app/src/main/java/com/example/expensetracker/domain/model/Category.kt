package com.example.expensetracker.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val icon: String,
    val isDefault: Boolean = false,
)
