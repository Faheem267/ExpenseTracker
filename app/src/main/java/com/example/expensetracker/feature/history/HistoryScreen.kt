package com.example.expensetracker.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.feature.transaction.TransactionListItem
import com.example.expensetracker.feature.transaction.TransactionListItemUi

@Composable
fun HistoryRoute(
    viewModel: HistoryViewModel,
    onTransactionClick: (Long) -> Unit,
    onDeleteClick: (TransactionListItemUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        onQueryChanged = viewModel::onQueryChanged,
        onTypeFilterChanged = viewModel::onTypeFilterChanged,
        onCategorySelected = viewModel::onCategorySelected,
        onStartDateChanged = viewModel::onStartDateChanged,
        onEndDateChanged = viewModel::onEndDateChanged,
        onClearFilters = viewModel::clearFilters,
        onTransactionClick = onTransactionClick,
        onDeleteClick = onDeleteClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onQueryChanged: (String) -> Unit,
    onTypeFilterChanged: (HistoryTypeFilter) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onStartDateChanged: (String) -> Unit,
    onEndDateChanged: (String) -> Unit,
    onClearFilters: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onDeleteClick: (TransactionListItemUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    var categoryExpanded by remember { mutableStateOf(false) }
    val selectedCategoryName = state.categories.firstOrNull { it.id == state.selectedCategoryId }?.name ?: "All categories"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("History", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        }
        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChanged,
                label = { Text("Search title or note") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.typeFilter == HistoryTypeFilter.ALL, onClick = { onTypeFilterChanged(HistoryTypeFilter.ALL) }, label = { Text("All") })
                FilterChip(selected = state.typeFilter == HistoryTypeFilter.INCOME, onClick = { onTypeFilterChanged(HistoryTypeFilter.INCOME) }, label = { Text("Income") })
                FilterChip(selected = state.typeFilter == HistoryTypeFilter.EXPENSE, onClick = { onTypeFilterChanged(HistoryTypeFilter.EXPENSE) }, label = { Text("Expenses") })
            }
        }
        item {
            ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = !categoryExpanded }) {
                OutlinedTextField(
                    value = selectedCategoryName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                    DropdownMenuItem(text = { Text("All categories") }, onClick = { onCategorySelected(null); categoryExpanded = false })
                    state.categories.forEach { category ->
                        DropdownMenuItem(text = { Text("${category.name} (${category.type.name.lowercase()})") }, onClick = { onCategorySelected(category.id); categoryExpanded = false })
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = state.startDate, onValueChange = onStartDateChanged, label = { Text("From (yyyy-MM-dd)") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = state.endDate, onValueChange = onEndDateChanged, label = { Text("To (yyyy-MM-dd)") }, modifier = Modifier.weight(1f), singleLine = true)
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${state.filteredTransactions.size} transaction(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onClearFilters) { Text("Clear filters") }
            }
        }
        if (state.filteredTransactions.isEmpty() && !state.isLoading) {
            item {
                Text(
                    "No matching transactions found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
        } else {
            items(state.filteredTransactions, key = { it.id }) { item ->
                TransactionListItem(
                    item = item,
                    currency = state.currency,
                    onEdit = { onTransactionClick(item.id) },
                    onDelete = { onDeleteClick(item) },
                    showActions = true,
                    onClick = { onTransactionClick(item.id) },
                )
            }
        }
    }
}
