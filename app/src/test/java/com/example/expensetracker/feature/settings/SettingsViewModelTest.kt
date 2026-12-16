package com.example.expensetracker.feature.settings

import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.SupportedCurrencies
import com.example.expensetracker.data.datastore.CurrencyPreferenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeCurrencyPreferenceRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `default currency is usd`() = runTest(dispatcher) {
        val viewModel = SettingsViewModel(repository)
        advanceUntilIdle()

        assertEquals(SupportedCurrencies.USD, viewModel.uiState.value.selectedCurrency)
        assertNull(viewModel.uiState.value.pendingCurrency)
        assertFalse(viewModel.uiState.value.showChangeConfirmation)
    }

    @Test
    fun `selecting a different currency asks for confirmation`() = runTest(dispatcher) {
        val viewModel = SettingsViewModel(repository)
        advanceUntilIdle()

        viewModel.onCurrencySelected(SupportedCurrencies.EUR)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(SupportedCurrencies.EUR, state.pendingCurrency)
        assertTrue(state.showChangeConfirmation)
        assertEquals("USD", repository.selectedCurrencyCode)
    }

    @Test
    fun `confirming currency change saves preference and shows message`() = runTest(dispatcher) {
        val viewModel = SettingsViewModel(repository)
        advanceUntilIdle()

        viewModel.onCurrencySelected(SupportedCurrencies.PKR)
        viewModel.confirmCurrencyChange()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("PKR", repository.selectedCurrencyCode)
        assertEquals(SupportedCurrencies.PKR, state.selectedCurrency)
        assertNull(state.pendingCurrency)
        assertEquals(
            "Currency changed to PKR. Existing amounts were not converted.",
            state.changeMessage,
        )

        viewModel.onMessageShown()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.changeMessage)
    }

    @Test
    fun `dismissing currency change does not save preference`() = runTest(dispatcher) {
        val viewModel = SettingsViewModel(repository)
        advanceUntilIdle()

        viewModel.onCurrencySelected(SupportedCurrencies.GBP)
        viewModel.dismissCurrencyChange()
        advanceUntilIdle()

        assertEquals("USD", repository.selectedCurrencyCode)
        assertNull(viewModel.uiState.value.pendingCurrency)
        assertFalse(viewModel.uiState.value.showChangeConfirmation)
    }

    private class FakeCurrencyPreferenceRepository : CurrencyPreferenceRepository {
        private val currency = MutableStateFlow<AppCurrency>(SupportedCurrencies.USD)

        val selectedCurrencyCode: String
            get() = currency.value.code

        override val selectedCurrency: Flow<AppCurrency> = currency

        override suspend fun setCurrency(code: String) {
            currency.value = SupportedCurrencies.fromCode(code)
        }
    }
}
