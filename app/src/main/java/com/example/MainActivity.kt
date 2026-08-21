package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.TransactionType
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.TransactionListScreen
import com.example.ui.screens.WalletsScreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: FinanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: FinanceViewModel) {
    var currentTab by rememberSaveable { mutableIntStateOf(0) }

    val rawTransactions by viewModel.rawTransactions.collectAsStateWithLifecycle()
    val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val summary by viewModel.financeSummary.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    val selectedAccountFilter by viewModel.selectedAccountFilter.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()

    val isSheetOpen by viewModel.isAddEditSheetOpen.collectAsStateWithLifecycle()
    val editingTx by viewModel.editingTransaction.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddSheet(TransactionType.EXPENSE) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("main_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Catat Transaksi"
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("bottom_nav_bar")
            ) {
                val navItems = listOf(
                    Triple("Beranda", Icons.Default.Home, Icons.Outlined.Home),
                    Triple("Transaksi", Icons.Default.ReceiptLong, Icons.Outlined.ReceiptLong),
                    Triple("Statistik", Icons.Default.BarChart, Icons.Outlined.BarChart),
                    Triple("Dompet", Icons.Default.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
                )

                navItems.forEachIndexed { index, (label, filledIcon, outlinedIcon) ->
                    val isSelected = currentTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = index },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) filledIcon else outlinedIcon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_tab_$index")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> DashboardScreen(
                    summary = summary,
                    recentTransactions = rawTransactions,
                    selectedPeriod = selectedPeriod,
                    onPeriodChange = { viewModel.selectedPeriod.value = it },
                    onAddTransaction = { type -> viewModel.openAddSheet(type) },
                    onEditTransaction = { tx -> viewModel.openEditSheet(tx) },
                    onViewAllTransactions = { currentTab = 1 },
                    onViewAnalytics = { currentTab = 2 },
                    onResetData = { viewModel.resetSampleData() }
                )
                1 -> TransactionListScreen(
                    transactions = filteredTransactions,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.searchQuery.value = it },
                    selectedAccountFilter = selectedAccountFilter,
                    onAccountFilterChange = { viewModel.selectedAccountFilter.value = it },
                    selectedTypeFilter = selectedTypeFilter,
                    onTypeFilterChange = { viewModel.selectedTypeFilter.value = it },
                    selectedPeriodFilter = selectedPeriod,
                    onPeriodFilterChange = { viewModel.selectedPeriod.value = it },
                    onTransactionClick = { tx -> viewModel.openEditSheet(tx) }
                )
                2 -> AnalyticsScreen(
                    summary = summary,
                    selectedPeriod = selectedPeriod,
                    onPeriodChange = { viewModel.selectedPeriod.value = it }
                )
                3 -> WalletsScreen(
                    summary = summary,
                    transactions = rawTransactions,
                    onTransferClick = { viewModel.openAddSheet(TransactionType.TRANSFER) },
                    onEditTransaction = { tx -> viewModel.openEditSheet(tx) }
                )
            }
        }

        // Add / Edit Transaction Modal Bottom Sheet
        if (isSheetOpen) {
            AddEditTransactionSheet(
                initialTransaction = editingTx,
                onDismiss = { viewModel.closeSheet() },
                onSave = { title, amount, type, accountType, subAccount, transferToAccountType, transferToSubAccount, category, timestamp, note ->
                    viewModel.saveTransaction(
                        title = title,
                        amount = amount,
                        type = type,
                        accountType = accountType,
                        subAccount = subAccount,
                        transferToAccountType = transferToAccountType,
                        transferToSubAccount = transferToSubAccount,
                        category = category,
                        timestamp = timestamp,
                        note = note
                    )
                },
                onDelete = { tx ->
                    viewModel.deleteTransaction(tx)
                }
            )
        }
    }
}

