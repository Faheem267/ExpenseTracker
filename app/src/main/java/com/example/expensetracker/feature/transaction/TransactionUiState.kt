package com.example.expensetracker.feature.transaction

import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

internal const val MAX_AMOUNT_MINOR = 999_999_999_999L
internal val ISO_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

data class TransactionFormState(
    val editingId: Long? = null,
    val title: String = "",
    val amountInput: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val categoryId: Long? = null,
    val date: String = todayIsoDate(),
    val note: String = "",
    val titleError: String? = null,
    val amountError: String? = null,
    val categoryError: String? = null,
    val dateError: String? = null,
    val generalError: String? = null,
) {
    val isEditing: Boolean get() = editingId != null
}

data class TransactionListItemUi(
    val id: Long,
    val title: String,
    val categoryName: String,
    val date: String,
    val type: TransactionType,
    val amountMinor: Long,
    val note: String?,
)

data class TransactionUiState(
    val transactions: List<TransactionListItemUi> = emptyList(),
    val categories: List<Category> = emptyList(),
    val form: TransactionFormState = TransactionFormState(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val showForm: Boolean = false,
    val pendingDelete: TransactionListItemUi? = null,
)

fun todayIsoDate(zoneId: ZoneId = ZoneId.systemDefault()): String =
    LocalDate.now(zoneId).format(ISO_DATE_FORMATTER)

fun parseAmountToMinorUnits(input: String): Long? {
    val normalized = input.trim()
    if (normalized.isEmpty()) return null
    if (!Regex("""^\d+(\.\d{1,2})?$""").matches(normalized)) return null
    val value = try {
        BigDecimal(normalized)
    } catch (_: NumberFormatException) {
        return null
    }
    if (value <= BigDecimal.ZERO) return null
    val minor = value.movePointRight(2).setScale(0, RoundingMode.UNNECESSARY)
    if (minor > BigDecimal.valueOf(MAX_AMOUNT_MINOR)) return null
    return minor.longValueExact()
}

fun formatAmountMinor(amountMinor: Long): String {
    val abs = kotlin.math.abs(amountMinor)
    val whole = abs / 100
    val cents = abs % 100
    return "$whole.${cents.toString().padStart(2, '0')}"
}

fun formatAmountInput(amountMinor: Long): String = formatAmountMinor(amountMinor)

fun isValidIsoDate(value: String): Boolean {
    return try {
        LocalDate.parse(value.trim(), ISO_DATE_FORMATTER)
        true
    } catch (_: DateTimeParseException) {
        false
    }
}

fun epochMillisToIsoDate(millis: Long, zoneId: ZoneId = ZoneId.of("UTC")): String =
    Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate().format(ISO_DATE_FORMATTER)

fun isoDateToEpochMillis(date: String): Long? {
    return try {
        LocalDate.parse(date, ISO_DATE_FORMATTER)
            .atStartOfDay(ZoneId.of("UTC"))
            .toInstant()
            .toEpochMilli()
    } catch (_: DateTimeParseException) {
        null
    }
}

internal fun Transaction.toFormState(): TransactionFormState = TransactionFormState(
    editingId = id,
    title = title,
    amountInput = formatAmountInput(amountMinor),
    type = type,
    categoryId = categoryId,
    date = transactionDate,
    note = note.orEmpty(),
)
