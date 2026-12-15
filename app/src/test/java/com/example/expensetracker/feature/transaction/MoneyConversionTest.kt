package com.example.expensetracker.feature.transaction

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyConversionTest {

    @Test
    fun `150_50 converts to 15050`() {
        assertEquals(15050L, parseAmountToMinorUnits("150.50"))
    }

    @Test
    fun `100 converts to 10000`() {
        assertEquals(10000L, parseAmountToMinorUnits("100"))
    }

    @Test
    fun `zero is rejected`() {
        assertNull(parseAmountToMinorUnits("0"))
        assertNull(parseAmountToMinorUnits("0.00"))
    }

    @Test
    fun `negative values are rejected`() {
        assertNull(parseAmountToMinorUnits("-1"))
        assertNull(parseAmountToMinorUnits("-0.01"))
    }

    @Test
    fun `invalid decimal input is rejected`() {
        assertNull(parseAmountToMinorUnits("abc"))
        assertNull(parseAmountToMinorUnits("1.2.3"))
        assertNull(parseAmountToMinorUnits("1,00"))
        assertNull(parseAmountToMinorUnits(""))
    }

    @Test
    fun `excess decimal precision is rejected`() {
        assertNull(parseAmountToMinorUnits("1.999"))
        assertNull(parseAmountToMinorUnits("10.001"))
    }

    @Test
    fun `formatAmountMinor renders two decimals`() {
        assertEquals("150.50", formatAmountMinor(15050L))
        assertEquals("100.00", formatAmountMinor(10000L))
        assertEquals("0.05", formatAmountMinor(5L))
    }

    @Test
    fun `iso date validation accepts valid dates`() {
        assertTrue(isValidIsoDate("2026-12-15"))
        assertFalse(isValidIsoDate("2026-2-1"))
        assertFalse(isValidIsoDate("not-a-date"))
    }
}
