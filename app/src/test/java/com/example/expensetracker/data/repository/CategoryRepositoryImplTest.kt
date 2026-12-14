package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.CategoryDao
import com.example.expensetracker.data.local.entity.CategoryEntity
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.TransactionType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryRepositoryImplTest {

    private val dao = mockk<CategoryDao>()
    private val repository = CategoryRepositoryImpl(dao)

    private val category = Category(
        id = 1L,
        name = "Food",
        type = TransactionType.EXPENSE,
        icon = "food",
        isDefault = true,
    )
    private val entity = CategoryEntity(
        id = 1L,
        name = "Food",
        type = "EXPENSE",
        icon = "food",
        isDefault = true,
    )

    @Test
    fun `addCategory maps to entity and returns dao id`() = runTest {
        coEvery { dao.insert(any()) } returns 7L

        val result = repository.addCategory(category)

        assertEquals(7L, result)
        coVerify {
            dao.insert(
                match {
                    it.id == 1L &&
                        it.name == "Food" &&
                        it.type == "EXPENSE" &&
                        it.icon == "food" &&
                        it.isDefault
                },
            )
        }
    }

    @Test
    fun `updateCategory delegates mapped entity`() = runTest {
        coEvery { dao.update(any()) } returns Unit

        repository.updateCategory(category)

        coVerify { dao.update(match { it.name == "Food" && it.type == "EXPENSE" }) }
    }

    @Test
    fun `deleteCategory delegates mapped entity`() = runTest {
        coEvery { dao.delete(any()) } returns Unit

        repository.deleteCategory(category)

        coVerify { dao.delete(match { it.id == 1L }) }
    }

    @Test
    fun `getCategoryById maps entity to domain`() = runTest {
        coEvery { dao.getById(1L) } returns entity

        assertEquals(category, repository.getCategoryById(1L))
        coVerify(exactly = 1) { dao.getById(1L) }
    }

    @Test
    fun `getCategoryById returns null when not found`() = runTest {
        coEvery { dao.getById(2L) } returns null

        assertNull(repository.getCategoryById(2L))
    }

    @Test
    fun `observeAllCategories maps entities`() = runTest {
        every { dao.observeAll() } returns flowOf(listOf(entity))

        assertEquals(listOf(category), repository.observeAllCategories().first())
        verify(exactly = 1) { dao.observeAll() }
    }

    @Test
    fun `observeCategoriesByType passes type name and maps entities`() = runTest {
        every { dao.observeByType("EXPENSE") } returns flowOf(listOf(entity))

        assertEquals(
            listOf(category),
            repository.observeCategoriesByType(TransactionType.EXPENSE).first(),
        )
        verify(exactly = 1) { dao.observeByType("EXPENSE") }
    }
}
