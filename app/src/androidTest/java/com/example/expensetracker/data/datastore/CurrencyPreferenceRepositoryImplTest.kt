package com.example.expensetracker.data.datastore

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CurrencyPreferenceRepositoryImplTest {

    @Test
    fun currencySelectionIsPersisted() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = CurrencyPreferenceRepositoryImpl(context)
        val originalCode = repository.selectedCurrency.first().code

        repository.setCurrency("JPY")
        assertEquals("JPY", repository.selectedCurrency.first().code)

        repository.setCurrency(originalCode)
        assertEquals(originalCode, repository.selectedCurrency.first().code)
    }
}
