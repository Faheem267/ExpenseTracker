package com.example.expensetracker.feature.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.MoneyFormatter
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.TransactionType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionForm(
    state: TransactionFormState,
    categories: List<Category>,
    currency: AppCurrency,
    isSaving: Boolean,
    onTitleChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onTypeChanged: (TransactionType) -> Unit,
    onCategorySelected: (Long) -> Unit,
    onDateChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredCategories = remember(categories, state.type) {
        categories.filter { it.type == state.type }
    }
    var categoryExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val selectedCategoryName = filteredCategories.firstOrNull { it.id == state.categoryId }?.name ?: ""

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (state.isEditing) "Edit transaction" else "Add transaction",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Currency: ${currency.name} (${currency.code})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.type == TransactionType.EXPENSE,
                onClick = { onTypeChanged(TransactionType.EXPENSE) },
                label = { Text("Expense") },
                enabled = !isSaving,
            )
            FilterChip(
                selected = state.type == TransactionType.INCOME,
                onClick = { onTypeChanged(TransactionType.INCOME) },
                label = { Text("Income") },
                enabled = !isSaving,
            )
        }

        OutlinedTextField(
            value = state.title,
            onValueChange = onTitleChanged,
            label = { Text("Title *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = state.titleError != null,
            supportingText = state.titleError?.let { { Text(it) } },
            enabled = !isSaving,
        )

        OutlinedTextField(
            value = state.amountInput,
            onValueChange = onAmountChanged,
            label = { Text("Amount (${currency.symbol}) *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = state.amountError != null,
            supportingText = state.amountError?.let { { Text(it) } } ?: { Text(MoneyFormatter.fractionDigitsHint(currency)) },
            enabled = !isSaving,
        )

        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { if (!isSaving) categoryExpanded = !categoryExpanded },
        ) {
            OutlinedTextField(
                value = selectedCategoryName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category *") },
                placeholder = { Text("Select a category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                isError = state.categoryError != null,
                supportingText = state.categoryError?.let { { Text(it) } }
                    ?: if (filteredCategories.isEmpty()) {
                        { Text("No ${state.type.name.lowercase()} categories available.") }
                    } else {
                        null
                    },
                enabled = !isSaving,
            )
            ExposedDropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false },
            ) {
                filteredCategories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = {
                            onCategorySelected(category.id)
                            categoryExpanded = false
                        },
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.date,
            onValueChange = {},
            readOnly = true,
            label = { Text("Date *") },
            modifier = Modifier.fillMaxWidth(),
            isError = state.dateError != null,
            supportingText = state.dateError?.let { { Text(it) } },
            enabled = !isSaving,
            trailingIcon = {
                TextButton(onClick = { if (!isSaving) showDatePicker = true }) {
                    Text("Pick")
                }
            },
        )

        OutlinedTextField(
            value = state.note,
            onValueChange = onNoteChanged,
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4,
            enabled = !isSaving,
        )

        if (state.generalError != null) {
            Text(
                text = state.generalError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                enabled = !isSaving,
            ) {
                Text("Cancel")
            }
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f),
                enabled = !isSaving,
            ) {
                Text(if (isSaving) "Saving..." else "Save")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showDatePicker) {
        val initial = isoDateToEpochMillis(state.date)
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = pickerState.selectedDateMillis
                        if (millis != null) {
                            onDateChanged(epochMillisToIsoDate(millis))
                        }
                        showDatePicker = false
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}
