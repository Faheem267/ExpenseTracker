package com.example.expensetracker.core.money

data class AppCurrency(
    val code: String,
    val name: String,
    val symbol: String,
    val fractionDigits: Int,
)

object SupportedCurrencies {
    val USD = AppCurrency(code = "USD", name = "US Dollar", symbol = "$", fractionDigits = 2)
    val PKR = AppCurrency(code = "PKR", name = "Pakistani Rupee", symbol = "Rs", fractionDigits = 2)
    val EUR = AppCurrency(code = "EUR", name = "Euro", symbol = "€", fractionDigits = 2)
    val GBP = AppCurrency(code = "GBP", name = "British Pound", symbol = "£", fractionDigits = 2)
    val INR = AppCurrency(code = "INR", name = "Indian Rupee", symbol = "₹", fractionDigits = 2)
    val AED = AppCurrency(code = "AED", name = "UAE Dirham", symbol = "د.إ", fractionDigits = 2)
    val SAR = AppCurrency(code = "SAR", name = "Saudi Riyal", symbol = "ر.س", fractionDigits = 2)
    val CAD = AppCurrency(code = "CAD", name = "Canadian Dollar", symbol = "C$", fractionDigits = 2)
    val AUD = AppCurrency(code = "AUD", name = "Australian Dollar", symbol = "A$", fractionDigits = 2)
    val JPY = AppCurrency(code = "JPY", name = "Japanese Yen", symbol = "¥", fractionDigits = 0)

    val all: List<AppCurrency> = listOf(
        USD,
        PKR,
        EUR,
        GBP,
        INR,
        AED,
        SAR,
        CAD,
        AUD,
        JPY,
        AppCurrency("CNY", "Chinese Yuan", "¥", 2),
        AppCurrency("CHF", "Swiss Franc", "CHF", 2),
        AppCurrency("SEK", "Swedish Krona", "kr", 2),
        AppCurrency("NZD", "New Zealand Dollar", "NZ$", 2),
        AppCurrency("SGD", "Singapore Dollar", "S$", 2),
        AppCurrency("HKD", "Hong Kong Dollar", "HK$", 2),
        AppCurrency("KWD", "Kuwaiti Dinar", "د.ك", 3),
        AppCurrency("BHD", "Bahraini Dinar", "BD", 3),
        AppCurrency("QAR", "Qatari Riyal", "ر.ق", 2),
        AppCurrency("OMR", "Omani Rial", "ر.ع.", 3),
        AppCurrency("ZAR", "South African Rand", "R", 2),
        AppCurrency("TRY", "Turkish Lira", "₺", 2),
        AppCurrency("MYR", "Malaysian Ringgit", "RM", 2),
        AppCurrency("THB", "Thai Baht", "฿", 2),
        AppCurrency("IDR", "Indonesian Rupiah", "Rp", 2),
        AppCurrency("KRW", "South Korean Won", "₩", 0),
    )

    val byCode: Map<String, AppCurrency> = all.associateBy { it.code }

    fun fromCode(code: String?): AppCurrency = byCode[code?.trim()?.uppercase()] ?: USD
}
