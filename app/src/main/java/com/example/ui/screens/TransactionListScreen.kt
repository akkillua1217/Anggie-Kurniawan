package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountType
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.CashColor
import com.example.ui.theme.CashlessColor
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TransferBlue
import com.example.ui.util.FormatUtils
import com.example.viewmodel.TimePeriodFilter

@Composable
fun TransactionListScreen(
    transactions: List<TransactionEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedAccountFilter: AccountType?,
    onAccountFilterChange: (AccountType?) -> Unit,
    selectedTypeFilter: TransactionType?,
    onTypeFilterChange: (TransactionType?) -> Unit,
    selectedPeriodFilter: TimePeriodFilter,
    onPeriodFilterChange: (TimePeriodFilter) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Title
        Text(
            text = "Daftar Transaksi",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Cari transaksi, toko, kategori, catatan...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cari",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hapus teks pencarian"
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tx_search_bar")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Rows (Scrollable Chips)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // Filter Cash vs Cashless
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Semua Akun
                FilterChip(
                    selected = selectedAccountFilter == null,
                    onClick = { onAccountFilterChange(null) },
                    label = { Text("Semua Akun", fontSize = 12.sp) },
                    modifier = Modifier.testTag("filter_account_all")
                )

                // Cash
                FilterChip(
                    selected = selectedAccountFilter == AccountType.CASH,
                    onClick = {
                        onAccountFilterChange(
                            if (selectedAccountFilter == AccountType.CASH) null else AccountType.CASH
                        )
                    },
                    label = { Text("💵 Cash (Tunai)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CashColor.copy(alpha = 0.2f),
                        selectedLabelColor = CashColor
                    ),
                    modifier = Modifier.testTag("filter_account_cash")
                )

                // Cashless
                FilterChip(
                    selected = selectedAccountFilter == AccountType.CASHLESS,
                    onClick = {
                        onAccountFilterChange(
                            if (selectedAccountFilter == AccountType.CASHLESS) null else AccountType.CASHLESS
                        )
                    },
                    label = { Text("💳 Cashless (Bank/E-Wallet)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CashlessColor.copy(alpha = 0.2f),
                        selectedLabelColor = CashlessColor
                    ),
                    modifier = Modifier.testTag("filter_account_cashless")
                )
            }

            // Filter Tipe Transaksi & Periode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Period Filters
                listOf(
                    TimePeriodFilter.THIS_MONTH to "Bulan Ini",
                    TimePeriodFilter.TODAY to "Hari Ini",
                    TimePeriodFilter.THIS_WEEK to "Minggu Ini",
                    TimePeriodFilter.ALL to "Semua Periode"
                ).forEach { (period, label) ->
                    val isSelected = selectedPeriodFilter == period
                    FilterChip(
                        selected = isSelected,
                        onClick = { onPeriodFilterChange(period) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }

                // Type Filters
                FilterChip(
                    selected = selectedTypeFilter == TransactionType.EXPENSE,
                    onClick = {
                        onTypeFilterChange(
                            if (selectedTypeFilter == TransactionType.EXPENSE) null else TransactionType.EXPENSE
                        )
                    },
                    label = { Text("🔴 Pengeluaran", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ExpenseRed.copy(alpha = 0.2f),
                        selectedLabelColor = ExpenseRed
                    )
                )

                FilterChip(
                    selected = selectedTypeFilter == TransactionType.INCOME,
                    onClick = {
                        onTypeFilterChange(
                            if (selectedTypeFilter == TransactionType.INCOME) null else TransactionType.INCOME
                        )
                    },
                    label = { Text("🟢 Pemasukan", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IncomeGreen.copy(alpha = 0.2f),
                        selectedLabelColor = IncomeGreen
                    )
                )

                FilterChip(
                    selected = selectedTypeFilter == TransactionType.TRANSFER,
                    onClick = {
                        onTypeFilterChange(
                            if (selectedTypeFilter == TransactionType.TRANSFER) null else TransactionType.TRANSFER
                        )
                    },
                    label = { Text("🔄 Transfer", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TransferBlue.copy(alpha = 0.2f),
                        selectedLabelColor = TransferBlue
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Total Filtered Stats Bar
        val totalCount = transactions.size
        val totalExp = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val totalInc = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$totalCount transaksi ditemukan",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (totalInc > 0) {
                        Text(
                            text = "+${FormatUtils.formatRupiah(totalInc)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = IncomeGreen
                        )
                    }
                    if (totalExp > 0) {
                        Text(
                            text = "-${FormatUtils.formatRupiah(totalExp)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ExpenseRed
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Transaction List
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Tidak Ada Transaksi Sesuai Filter",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Coba ubah filter atau kata kunci pencarian.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(
                        onClick = {
                            onSearchQueryChange("")
                            onAccountFilterChange(null)
                            onTypeFilterChange(null)
                            onPeriodFilterChange(TimePeriodFilter.ALL)
                        }
                    ) {
                        Text("Reset Semua Filter")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(transactions) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        onClick = { onTransactionClick(tx) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}
