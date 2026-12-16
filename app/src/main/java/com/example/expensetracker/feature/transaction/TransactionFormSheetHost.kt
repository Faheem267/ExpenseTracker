package com.example.expensetracker.feature.transaction

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormSheetHost(
    state: TransactionUiState,
    onDismissForm: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onTypeChanged: (com.example.expensetracker.domain.model.TransactionType) -> Unit,
    onCategorySelected: (Long) -> Unit,
    onDateChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismissForm, sheetState = sheetState) {
        TransactionForm(
            state = state.form,
            categories = state.categories,
            currency = state.currency,
            isSaving = state.isSaving,
            onTitleChanged = onTitleChanged,
            onAmountChanged = onAmountChanged,
            onTypeChanged = onTypeChanged,
            onCategorySelected = onCategorySelected,
            onDateChanged = onDateChanged,
            onNoteChanged = onNoteChanged,
            onSave = onSave,
            onCancel = onDismissForm,
        )
    }
}
