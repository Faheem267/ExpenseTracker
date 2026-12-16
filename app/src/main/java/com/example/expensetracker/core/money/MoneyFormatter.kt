package com.example.expensetracker.core.money

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

object MoneyFormatter {
    const val MAX_AMOUNT_MINOR = 999_999_999_999L

    fun parseAmountToMinorUnits(input: String, currency: AppCurrency): Long? {
        val normalized = input.trim()
        if (normalized.isEmpty()) return null
        val regex = amountRegex(currency.fractionDigits)
        if (!regex.matches(normalized)) return null
        val value = try {
            BigDecimal(normalized)
        } catch (_: NumberFormatException) {
            return null
        }
        if (value <= BigDecimal.ZERO) return null
        val minor = value.movePointRight(currency.fractionDigits).setScale(0, RoundingMode.UNNECESSARY)
        if (minor > BigDecimal.valueOf(MAX_AMOUNT_MINOR)) return null
        return try {
            minor.longValueExact()
        } catch (_: ArithmeticException) {
            null
        }
    }

    fun formatAmountMinor(amountMinor: Long, currency: AppCurrency): String {
        val absMinor = abs(amountMinor)
        val factor = BigDecimal.TEN.pow(currency.fractionDigits)
        val amount = BigDecimal(absMinor).divide(factor, currency.fractionDigits, RoundingMode.UNNECESSARY)
        return amount.toPlainString()
    }

    fun formatAmountInput(amountMinor: Long, currency: AppCurrency): String =
        formatAmountMinor(amountMinor, currency)

    fun formatMoney(amountMinor: Long, currency: AppCurrency): String {
        val sign = if (amountMinor < 0) "- " else ""
        return "$sign${currency.symbol} ${formatAmountMinor(amountMinor, currency)}"
    }

    fun formatSignedMoney(amountMinor: Long, currency: AppCurrency, isIncome: Boolean): String {
        val sign = if (isIncome) "+" else "-"
        return "$sign ${formatMoney(amountMinor, currency)}"
    }

    fun fractionDigitsHint(currency: AppCurrency): String = when (currency.fractionDigits) {
        0 -> "Enter a whole number amount."
        1 -> "Use up to 1 decimal place."
        else -> "Use up to ${currency.fractionDigits} decimal places."
    }

    private fun amountRegex(fractionDigits: Int): Regex = if (fractionDigits == 0) {
        Regex("""^\d+$""")
    } else {
        Regex("""^\d+(\.\d{1,$fractionDigits})?$""")
    }
}
