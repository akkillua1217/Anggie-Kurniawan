package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CashColor
import com.example.ui.theme.CashlessColor
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.TransferBlue
import com.example.ui.util.FormatUtils
import com.example.viewmodel.FinanceSummary
import com.example.viewmodel.TimePeriodFilter

@Composable
fun AnalyticsScreen(
    summary: FinanceSummary,
    selectedPeriod: TimePeriodFilter,
    onPeriodChange: (TimePeriodFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Statistik & Analisis",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Period Selection Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    TimePeriodFilter.THIS_MONTH to "Bulan Ini",
                    TimePeriodFilter.THIS_WEEK to "Minggu Ini",
                    TimePeriodFilter.TODAY to "Hari Ini",
                    TimePeriodFilter.THIS_YEAR to "Tahun Ini",
                    TimePeriodFilter.ALL to "Semua Waktu"
                ).forEach { (period, label) ->
                    val isSelected = selectedPeriod == period
                    FilterChip(
                        selected = isSelected,
                        onClick = { onPeriodChange(period) },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        // Net Savings / Cashflow Card
        item {
            val netPeriod = summary.periodIncome - summary.periodExpense
            val isSurplus = netPeriod >= 0

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSurplus) IncomeGreen.copy(alpha = 0.12f) else ExpenseRed.copy(alpha = 0.12f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (isSurplus) "Surplus Tabungan Periode Ini" else "Defisit Pengeluaran Periode Ini",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isSurplus) IncomeGreen else ExpenseRed
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = (if (isSurplus) "+" else "") + FormatUtils.formatRupiah(netPeriod),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSurplus) IncomeGreen else ExpenseRed
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Pemasukan",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = FormatUtils.formatRupiah(summary.periodIncome),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = IncomeGreen
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Pengeluaran",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = FormatUtils.formatRupiah(summary.periodExpense),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseRed
                            )
                        }
                    }
                }
            }
        }

        // Analisis Khusus: Pengeluaran Cash vs Cashless
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = null,
                            tint = CashlessColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Metode: Tunai (Cash) vs Non-Tunai (Cashless)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val totalExp = summary.periodExpense
                    val cashExp = summary.periodCashExpense
                    val cashlessExp = summary.periodCashlessExpense
                    val cashPct = if (totalExp > 0) ((cashExp / totalExp) * 100).toInt() else 0
                    val cashlessPct = if (totalExp > 0) 100 - cashPct else 0

                    // Two Split Cards (Cash vs Cashless)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Cash Box
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CashColor.copy(alpha = 0.1f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "💵 Cash",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = CashColor
                                    )
                                    Text(
                                        text = "$cashPct%",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = CashColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = FormatUtils.formatRupiah(cashExp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Uang fisik",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Cashless Box
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CashlessColor.copy(alpha = 0.1f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "💳 Cashless",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = CashlessColor
                                    )
                                    Text(
                                        text = "$cashPct%",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = CashlessColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = FormatUtils.formatRupiah(cashlessExp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Bank / QRIS / E-Wallet",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Visual Progress Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        if (totalExp > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(if (cashPct > 0) cashPct.toFloat() else 0.001f)
                                    .background(CashColor)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(if (cashlessPct > 0) cashlessPct.toFloat() else 0.001f)
                                    .background(CashlessColor)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color.LightGray.copy(alpha = 0.5f))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Insight text
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val insightText = if (totalExp == 0.0) {
                                "Belum ada transaksi pengeluaran pada periode ini."
                            } else if (cashlessPct >= 70) {
                                "Mayoritas pengeluaran Anda ($cashlessPct%) dilakukan secara Non-Tunai (QRIS/Transfer Bank)."
                            } else if (cashPct >= 70) {
                                "Mayoritas pengeluaran Anda ($cashPct%) dilakukan menggunakan Uang Tunai (Cash)."
                            } else {
                                "Pengeluaran Anda seimbang antara Cash ($cashPct%) dan Non-Tunai ($cashlessPct%)."
                            }
                            Text(
                                text = insightText,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Pengeluaran per Kategori
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Rincian Kategori Pengeluaran",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (summary.expenseCategoryBreakdown.isEmpty()) {
                        Text(
                            text = "Belum ada catatan pengeluaran pada periode ini.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val totalExp = summary.periodExpense

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            summary.expenseCategoryBreakdown.forEach { (cat, amount) ->
                                val pct = if (totalExp > 0) (amount / totalExp).toFloat() else 0f
                                val pctInt = (pct * 100).toInt()
                                val catColor = FormatUtils.getCategoryColor(cat)
                                val catIcon = FormatUtils.getCategoryIcon(cat)

                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(catColor.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = catIcon,
                                                    contentDescription = null,
                                                    tint = catColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = cat,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "$pctInt%",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = FormatUtils.formatRupiah(amount),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    LinearProgressIndicator(
                                        progress = { pct },
                                        color = catColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action: Salin Ringkasan Laporan
        item {
            OutlinedButton(
                onClick = {
                    val reportText = buildString {
                        appendLine("📊 *LAPORAN CATATAN KEUANGAN*")
                        appendLine("Periode: ${selectedPeriod.name}")
                        appendLine("━━━━━━━━━━━━━━━━━━━")
                        appendLine("💵 Saldo Tunai (Cash): ${FormatUtils.formatRupiah(summary.totalCashBalance)}")
                        appendLine("💳 Saldo Non-Tunai (Cashless): ${FormatUtils.formatRupiah(summary.totalCashlessBalance)}")
                        appendLine("💰 Total Saldo Bersih: ${FormatUtils.formatRupiah(summary.netBalance)}")
                        appendLine("━━━━━━━━━━━━━━━━━━━")
                        appendLine("🟢 Total Pemasukan: ${FormatUtils.formatRupiah(summary.periodIncome)}")
                        appendLine("🔴 Total Pengeluaran: ${FormatUtils.formatRupiah(summary.periodExpense)}")
                        appendLine("  • Pengeluaran Cash: ${FormatUtils.formatRupiah(summary.periodCashExpense)}")
                        appendLine("  • Pengeluaran Cashless: ${FormatUtils.formatRupiah(summary.periodCashlessExpense)}")
                        appendLine("━━━━━━━━━━━━━━━━━━━")
                        appendLine("Dibuat via Aplikasi Catatan Keuangan")
                    }

                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("Laporan Keuangan", reportText)
                    clipboard.setPrimaryClip(clip)

                    Toast.makeText(context, "Laporan berhasil disalin ke Clipboard!", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("copy_report_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Salin Ringkasan Laporan (Teks)")
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
