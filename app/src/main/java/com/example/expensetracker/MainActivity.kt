package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.expensetracker.core.designsystem.theme.ExpenseTrackerTheme
import com.example.expensetracker.feature.dashboard.DashboardRoute
import com.example.expensetracker.feature.dashboard.DashboardViewModel
import com.example.expensetracker.feature.history.HistoryRoute
import com.example.expensetracker.feature.history.HistoryViewModel
import com.example.expensetracker.feature.reports.ReportsRoute
import com.example.expensetracker.feature.reports.ReportsViewModel
import com.example.expensetracker.feature.settings.SettingsRoute
import com.example.expensetracker.feature.settings.SettingsViewModel
import com.example.expensetracker.feature.transaction.TransactionDeleteDialogHost
import com.example.expensetracker.feature.transaction.TransactionFormSheetHost
import com.example.expensetracker.feature.transaction.TransactionViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val transactionViewModel: TransactionViewModel by viewModels()
    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val historyViewModel: HistoryViewModel by viewModels()
    private val reportsViewModel: ReportsViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
                AppRoot(
                    transactionViewModel = transactionViewModel,
                    dashboardViewModel = dashboardViewModel,
                    historyViewModel = historyViewModel,
                    reportsViewModel = reportsViewModel,
                    settingsViewModel = settingsViewModel,
                )
            }
        }
    }
}

private enum class AppTab(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    DASHBOARD(label = "Dashboard", icon = Icons.Filled.Home),
    HISTORY(label = "History", icon = Icons.AutoMirrored.Filled.List),
    REPORTS(label = "Reports", icon = Icons.Filled.Info),
    SETTINGS(label = "Settings", icon = Icons.Filled.Settings),
}

@Composable
private fun AppRoot(
    transactionViewModel: TransactionViewModel,
    dashboardViewModel: DashboardViewModel,
    historyViewModel: HistoryViewModel,
    reportsViewModel: ReportsViewModel,
    settingsViewModel: SettingsViewModel,
) {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.DASHBOARD) }
    val txState by transactionViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(txState.errorMessage) {
        val message = txState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        transactionViewModel.clearError()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            AppTab.DASHBOARD -> DashboardRoute(
                viewModel = dashboardViewModel,
                onTransactionClick = { id -> transactionViewModel.openEditForm(id) },
                onAddTransaction = { transactionViewModel.openAddForm() },
                modifier = modifier,
            )
            AppTab.HISTORY -> HistoryRoute(
                viewModel = historyViewModel,
                onTransactionClick = { id -> transactionViewModel.openEditForm(id) },
                onDeleteClick = transactionViewModel::requestDelete,
                modifier = modifier,
            )
            AppTab.REPORTS -> ReportsRoute(viewModel = reportsViewModel, modifier = modifier)
            AppTab.SETTINGS -> SettingsRoute(viewModel = settingsViewModel, modifier = modifier)
        }
    }

    if (txState.showForm) {
        TransactionFormSheetHost(
            state = txState,
            onDismissForm = transactionViewModel::dismissForm,
            onTitleChanged = transactionViewModel::onTitleChanged,
            onAmountChanged = transactionViewModel::onAmountChanged,
            onTypeChanged = transactionViewModel::onTypeChanged,
            onCategorySelected = transactionViewModel::onCategorySelected,
            onDateChanged = transactionViewModel::onDateChanged,
            onNoteChanged = transactionViewModel::onNoteChanged,
            onSave = transactionViewModel::save,
        )
    }

    if (txState.pendingDelete != null) {
        TransactionDeleteDialogHost(
            state = txState,
            onDismissDelete = transactionViewModel::dismissDelete,
            onConfirmDelete = transactionViewModel::confirmDelete,
        )
    }
}
