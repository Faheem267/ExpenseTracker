package com.example.expensetracker.feature.transaction

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun TransactionDeleteDialogHost(
    state: TransactionUiState,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    val pendingDelete = state.pendingDelete ?: return
    AlertDialog(
        onDismissRequest = onDismissDelete,
        title = { Text("Delete transaction?") },
        text = { Text("Delete \"${pendingDelete.title}\"? This cannot be undone.") },
        confirmButton = {
            TextButton(onClick = onConfirmDelete, enabled = !state.isSaving) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissDelete, enabled = !state.isSaving) {
                Text("Cancel")
            }
        },
    )
}
