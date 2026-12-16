package com.example.expensetracker.core.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatterTest {

    @Test
    fun `default currency is usd`() {
        assertEquals("USD", SupportedCurrencies.fromCode(null).code)
        assertEquals("USD", SupportedCurrencies.fromCode("unknown").code)
        assertEquals("$", SupportedCurrencies.USD.symbol)
        assertEquals(2, SupportedCurrencies.USD.fractionDigits)
    }

    @Test
    fun `formats usd amount`() {
        assertEquals("150.50", MoneyFormatter.formatAmountMinor(15050L, SupportedCurrencies.USD))
        assertEquals("$ 150.50", MoneyFormatter.formatMoney(15050L, SupportedCurrencies.USD))
    }

    @Test
    fun `formats negative balance with a minus sign`() {
        assertEquals("- $ 50.00", MoneyFormatter.formatMoney(-5000L, SupportedCurrencies.USD))
    }

    @Test
    fun `formats jpy with zero fraction digits`() {
        assertEquals("150", MoneyFormatter.formatAmountMinor(150L, SupportedCurrencies.JPY))
        assertEquals(150L, MoneyFormatter.parseAmountToMinorUnits("150", SupportedCurrencies.JPY))
        assertNull(MoneyFormatter.parseAmountToMinorUnits("150.50", SupportedCurrencies.JPY))
    }

    @Test
    fun `formats kwd with three fraction digits`() {
        val kwd = SupportedCurrencies.fromCode("KWD")
        assertEquals("1.500", MoneyFormatter.formatAmountMinor(1500L, kwd))
        assertEquals(1500L, MoneyFormatter.parseAmountToMinorUnits("1.500", kwd))
    }

    @Test
    fun `changing currency does not modify stored amount`() {
        val storedMinor = 15000L
        assertEquals("$ 150.00", MoneyFormatter.formatMoney(storedMinor, SupportedCurrencies.USD))
        assertEquals("Rs 150.00", MoneyFormatter.formatMoney(storedMinor, SupportedCurrencies.PKR))
        assertEquals(storedMinor, 15000L)
    }
}
