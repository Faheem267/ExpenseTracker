package com.example.expensetracker.feature.transaction

import com.example.expensetracker.core.money.SupportedCurrencies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyConversionTest {

    @Test
    fun `150_50 converts to 15050 for usd`() {
        assertEquals(15050L, parseAmountToMinorUnits("150.50", SupportedCurrencies.USD))
    }

    @Test
    fun `100 converts to 10000 for usd`() {
        assertEquals(10000L, parseAmountToMinorUnits("100", SupportedCurrencies.USD))
    }

    @Test
    fun `zero is rejected`() {
        assertNull(parseAmountToMinorUnits("0", SupportedCurrencies.USD))
        assertNull(parseAmountToMinorUnits("0.00", SupportedCurrencies.USD))
    }

    @Test
    fun `negative values are rejected`() {
        assertNull(parseAmountToMinorUnits("-1", SupportedCurrencies.USD))
        assertNull(parseAmountToMinorUnits("-0.01", SupportedCurrencies.USD))
    }

    @Test
    fun `invalid decimal input is rejected`() {
        assertNull(parseAmountToMinorUnits("abc", SupportedCurrencies.USD))
        assertNull(parseAmountToMinorUnits("1.2.3", SupportedCurrencies.USD))
        assertNull(parseAmountToMinorUnits("1,00", SupportedCurrencies.USD))
        assertNull(parseAmountToMinorUnits("", SupportedCurrencies.USD))
    }

    @Test
    fun `excess decimal precision is rejected`() {
        assertNull(parseAmountToMinorUnits("1.999", SupportedCurrencies.USD))
        assertNull(parseAmountToMinorUnits("10.001", SupportedCurrencies.USD))
    }

    @Test
    fun `formatAmountMinor renders two decimals`() {
        assertEquals("150.50", formatAmountMinor(15050L, SupportedCurrencies.USD))
        assertEquals("100.00", formatAmountMinor(10000L, SupportedCurrencies.USD))
        assertEquals("0.05", formatAmountMinor(5L, SupportedCurrencies.USD))
    }

    @Test
    fun `iso date validation accepts valid dates`() {
        assertTrue(isValidIsoDate("2026-12-15"))
        assertFalse(isValidIsoDate("2026-2-1"))
        assertFalse(isValidIsoDate("not-a-date"))
    }
}
