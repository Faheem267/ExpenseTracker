package com.example.expensetracker.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.expensetracker.data.local.entity.CategoryEntity
import com.example.expensetracker.domain.model.TransactionType

internal object DefaultCategories {
    fun all(): List<CategoryEntity> = income() + expense()

    private fun income(): List<CategoryEntity> = listOf(
        CategoryEntity(name = "Salary", type = TransactionType.INCOME.name, icon = "salary", isDefault = true),
        CategoryEntity(name = "Business", type = TransactionType.INCOME.name, icon = "business", isDefault = true),
        CategoryEntity(name = "Freelance", type = TransactionType.INCOME.name, icon = "freelance", isDefault = true),
        CategoryEntity(name = "Investment", type = TransactionType.INCOME.name, icon = "investment", isDefault = true),
        CategoryEntity(name = "Other Income", type = TransactionType.INCOME.name, icon = "other_income", isDefault = true),
    )

    private fun expense(): List<CategoryEntity> = listOf(
        CategoryEntity(name = "Food", type = TransactionType.EXPENSE.name, icon = "food", isDefault = true),
        CategoryEntity(name = "Transport", type = TransactionType.EXPENSE.name, icon = "transport", isDefault = true),
        CategoryEntity(name = "Shopping", type = TransactionType.EXPENSE.name, icon = "shopping", isDefault = true),
        CategoryEntity(name = "Bills", type = TransactionType.EXPENSE.name, icon = "bills", isDefault = true),
        CategoryEntity(name = "Health", type = TransactionType.EXPENSE.name, icon = "health", isDefault = true),
        CategoryEntity(name = "Entertainment", type = TransactionType.EXPENSE.name, icon = "entertainment", isDefault = true),
        CategoryEntity(name = "Other Expense", type = TransactionType.EXPENSE.name, icon = "other_expense", isDefault = true),
    )
}

internal class DefaultCategorySeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        DefaultCategories.all().forEach { category ->
            db.execSQL(
                """
                INSERT INTO categories (name, type, icon, is_default)
                VALUES (?, ?, ?, ?)
                """.trimIndent(),
                arrayOf(
                    category.name,
                    category.type,
                    category.icon,
                    if (category.isDefault) 1 else 0,
                ),
            )
        }
    }
}
