package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountType
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.theme.CashColor
import com.example.ui.theme.CashlessColor
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TransferBlue
import com.example.ui.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    initialTransaction: TransactionEntity?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        amount: Double,
        type: TransactionType,
        accountType: AccountType,
        subAccount: String,
        transferToAccountType: AccountType?,
        transferToSubAccount: String?,
        category: String,
        timestamp: Long,
        note: String
    ) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember {
        mutableStateOf(initialTransaction?.type ?: TransactionType.EXPENSE)
    }

    var title by remember {
        mutableStateOf(initialTransaction?.title ?: "")
    }

    var amountText by remember {
        mutableStateOf(
            if (initialTransaction != null) {
                if (initialTransaction.amount % 1.0 == 0.0) {
                    initialTransaction.amount.toLong().toString()
                } else {
                    initialTransaction.amount.toString()
                }
            } else ""
        )
    }

    var selectedAccountType by remember {
        mutableStateOf(initialTransaction?.accountType ?: AccountType.CASHLESS)
    }

    var selectedSubAccount by remember {
        mutableStateOf(
            initialTransaction?.subAccount ?: if (selectedAccountType == AccountType.CASH) "Dompet Tunai" else "QRIS / Digital"
        )
    }

    var transferToAccountType by remember {
        mutableStateOf(initialTransaction?.transferToAccountType ?: AccountType.CASH)
    }

    var transferToSubAccount by remember {
        mutableStateOf(initialTransaction?.transferToSubAccount ?: "Dompet Tunai")
    }

    var selectedCategory by remember {
        mutableStateOf(
            initialTransaction?.category ?: if (selectedType == TransactionType.INCOME) "Gaji" else "Makanan & Minuman"
        )
    }

    var note by remember {
        mutableStateOf(initialTransaction?.note ?: "")
    }

    val isEditing = initialTransaction != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .imePadding()
            .testTag("add_edit_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "Edit Transaksi" else "Catat Transaksi Baru",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row {
                    if (isEditing && onDelete != null) {
                        IconButton(
                            onClick = {
                                onDelete(initialTransaction!!)
                                onDismiss()
                            },
                            modifier = Modifier.testTag("delete_tx_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Transaksi",
                                tint = ExpenseRed
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Transaction Type Selector (Expense / Income / Transfer)
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                val types = listOf(
                    Triple(TransactionType.EXPENSE, "Pengeluaran", ExpenseRed),
                    Triple(TransactionType.INCOME, "Pemasukan", IncomeGreen),
                    Triple(TransactionType.TRANSFER, "Transfer", TransferBlue)
                )

                types.forEachIndexed { index, (type, label, color) ->
                    val isSelected = selectedType == type
                    SegmentedButton(
                        selected = isSelected,
                        onClick = {
                            selectedType = type
                            if (type == TransactionType.INCOME && selectedCategory in FormatUtils.expenseCategories) {
                                selectedCategory = "Gaji"
                            } else if (type == TransactionType.EXPENSE && selectedCategory in FormatUtils.incomeCategories) {
                                selectedCategory = "Makanan & Minuman"
                            } else if (type == TransactionType.TRANSFER) {
                                selectedCategory = "Transfer"
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = color.copy(alpha = 0.15f),
                            activeContentColor = color,
                            inactiveContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("tx_type_button_${type.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Amount Input Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Nominal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rp",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = when (selectedType) {
                                    TransactionType.EXPENSE -> ExpenseRed
                                    TransactionType.INCOME -> IncomeGreen
                                    TransactionType.TRANSFER -> TransferBlue
                                }
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() || it == '.' }) {
                                    amountText = input
                                }
                            },
                            placeholder = { Text("0", fontSize = 24.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("amount_input")
                        )
                    }

                    // Quick increment chips
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            10000L to "+10rb",
                            20000L to "+20rb",
                            50000L to "+50rb",
                            100000L to "+100rb",
                            500000L to "+500rb"
                        )
                        presets.forEach { (addAmount, label) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier.clickable {
                                    val current = amountText.toDoubleOrNull() ?: 0.0
                                    val newAmount = (current + addAmount).toLong()
                                    amountText = newAmount.toString()
                                }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cash / Cashless Payment Method Selection
            if (selectedType != TransactionType.TRANSFER) {
                Text(
                    text = "Metode Pembayaran (Cash / Cashless)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cash Option
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedAccountType == AccountType.CASH) CashColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (selectedAccountType == AccountType.CASH) 2.dp else 1.dp,
                            color = if (selectedAccountType == AccountType.CASH) CashColor else Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedAccountType = AccountType.CASH
                                selectedSubAccount = "Dompet Tunai"
                            }
                            .testTag("select_account_cash")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CashColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = CashColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "💵 Cash",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Uang Tunai Fisik",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Cashless Option
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedAccountType == AccountType.CASHLESS) CashlessColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (selectedAccountType == AccountType.CASHLESS) 2.dp else 1.dp,
                            color = if (selectedAccountType == AccountType.CASHLESS) CashlessColor else Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedAccountType = AccountType.CASHLESS
                                selectedSubAccount = "QRIS / Digital"
                            }
                            .testTag("select_account_cashless")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CashlessColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = CashlessColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "💳 Cashless",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Bank / E-Wallet",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sub-Account Chips
                val subAccounts = if (selectedAccountType == AccountType.CASH) {
                    FormatUtils.cashAccounts
                } else {
                    FormatUtils.cashlessAccounts
                }

                Text(
                    text = "Pilih Akun / Dompet",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subAccounts.forEach { subAcc ->
                        val isSelected = selectedSubAccount == subAcc
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedSubAccount = subAcc },
                            label = { Text(subAcc, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (selectedAccountType == AccountType.CASH) CashColor.copy(alpha = 0.2f) else CashlessColor.copy(alpha = 0.2f),
                                selectedLabelColor = if (selectedAccountType == AccountType.CASH) CashColor else CashlessColor
                            )
                        )
                    }
                }
            } else {
                // Transfer Mode: Source -> Destination
                Text(
                    text = "Pengaturan Transfer Dompet",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dari Akun (Sumber):",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilterChip(
                                        selected = selectedAccountType == AccountType.CASHLESS,
                                        onClick = {
                                            selectedAccountType = AccountType.CASHLESS
                                            selectedSubAccount = "BCA"
                                            transferToAccountType = AccountType.CASH
                                            transferToSubAccount = "Dompet Tunai"
                                        },
                                        label = { Text("💳 Cashless (Bank/E-Wallet)", fontSize = 11.sp) }
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilterChip(
                                        selected = selectedAccountType == AccountType.CASH,
                                        onClick = {
                                            selectedAccountType = AccountType.CASH
                                            selectedSubAccount = "Dompet Tunai"
                                            transferToAccountType = AccountType.CASHLESS
                                            transferToSubAccount = "BCA"
                                        },
                                        label = { Text("💵 Cash (Tunai)", fontSize = 11.sp) }
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = TransferBlue,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ke Akun (Tujuan):",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilterChip(
                                        selected = transferToAccountType == AccountType.CASH,
                                        onClick = {
                                            transferToAccountType = AccountType.CASH
                                            transferToSubAccount = "Dompet Tunai"
                                        },
                                        label = { Text("💵 Cash (Tarik Tunai)", fontSize = 11.sp) }
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilterChip(
                                        selected = transferToAccountType == AccountType.CASHLESS,
                                        onClick = {
                                            transferToAccountType = AccountType.CASHLESS
                                            transferToSubAccount = "GoPay / BCA"
                                        },
                                        label = { Text("💳 Cashless (Setor/TopUp)", fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Categories Section (if not transfer)
            if (selectedType != TransactionType.TRANSFER) {
                Text(
                    text = "Kategori",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                val categories = if (selectedType == TransactionType.INCOME) {
                    FormatUtils.incomeCategories
                } else {
                    FormatUtils.expenseCategories
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        val catColor = FormatUtils.getCategoryColor(cat)
                        val catIcon = FormatUtils.getCategoryIcon(cat)

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) catColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isSelected) catColor else Color.Transparent
                            ),
                            modifier = Modifier.clickable { selectedCategory = cat }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = catIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) catColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = cat,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) catColor else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Title / Description Field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul / Keterangan (cth: Makan Siang, Gaji)") },
                placeholder = {
                    Text(
                        if (selectedType == TransactionType.TRANSFER) "Transfer Tarik Tunai / Top-up"
                        else if (selectedType == TransactionType.INCOME) "Pemasukan Gaji / Jualan"
                        else "Beli Kopi, Bensin, dll"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("title_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Note Field (Optional)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan Tambahan (Opsional)") },
                placeholder = { Text("cth: Bersama teman kantor") },
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_input")
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            val amountNum = amountText.toDoubleOrNull() ?: 0.0
            val isValid = amountNum > 0.0 && (title.isNotBlank() || selectedType == TransactionType.TRANSFER)

            Button(
                onClick = {
                    if (isValid) {
                        val finalTitle = if (title.isBlank()) {
                            if (selectedType == TransactionType.TRANSFER) "Transfer Saldo" else selectedCategory
                        } else title

                        onSave(
                            finalTitle,
                            amountNum,
                            selectedType,
                            selectedAccountType,
                            selectedSubAccount,
                            if (selectedType == TransactionType.TRANSFER) transferToAccountType else null,
                            if (selectedType == TransactionType.TRANSFER) transferToSubAccount else null,
                            if (selectedType == TransactionType.TRANSFER) "Transfer" else selectedCategory,
                            initialTransaction?.timestamp ?: System.currentTimeMillis(),
                            note
                        )
                    }
                },
                enabled = isValid,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (selectedType) {
                        TransactionType.EXPENSE -> ExpenseRed
                        TransactionType.INCOME -> IncomeGreen
                        TransactionType.TRANSFER -> TransferBlue
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditing) "Simpan Perubahan" else "Simpan Transaksi",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
