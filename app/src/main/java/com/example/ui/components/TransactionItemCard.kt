package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountType
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.theme.CashBg
import com.example.ui.theme.CashColor
import com.example.ui.theme.CashlessBg
import com.example.ui.theme.CashlessColor
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TransferBlue
import com.example.ui.util.FormatUtils

@Composable
fun TransactionItemCard(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = FormatUtils.getCategoryColor(transaction.category)
    val categoryIcon = FormatUtils.getCategoryIcon(transaction.category)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("tx_item_${transaction.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category / Type Icon with colored background
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        when (transaction.type) {
                            TransactionType.TRANSFER -> TransferBlue.copy(alpha = 0.12f)
                            else -> categoryColor.copy(alpha = 0.14f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (transaction.type) {
                        TransactionType.TRANSFER -> Icons.Default.SyncAlt
                        else -> categoryIcon
                    },
                    contentDescription = transaction.category,
                    tint = when (transaction.type) {
                        TransactionType.TRANSFER -> TransferBlue
                        else -> categoryColor
                    },
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details (Title, Method Badge, Date)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Payment Method Badge (Cash vs Cashless)
                    if (transaction.type == TransactionType.TRANSFER) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = TransferBlue.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = transaction.subAccount,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TransferBlue
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = TransferBlue,
                                    modifier = Modifier
                                        .size(10.dp)
                                        .padding(horizontal = 1.dp)
                                )
                                Text(
                                    text = transaction.transferToSubAccount ?: "Kas",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TransferBlue
                                )
                            }
                        }
                    } else {
                        val isCash = transaction.accountType == AccountType.CASH
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isCash) CashBg else CashlessBg
                        ) {
                            Text(
                                text = if (isCash) "💵 Cash • ${transaction.subAccount}" else "💳 Cashless • ${transaction.subAccount}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCash) CashColor else CashlessColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "• " + FormatUtils.formatTime(transaction.timestamp),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (transaction.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = transaction.note,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Amount Column
            Column(horizontalAlignment = Alignment.End) {
                val amountFormatted = FormatUtils.formatRupiah(transaction.amount)
                val (amountSign, amountColor) = when (transaction.type) {
                    TransactionType.INCOME -> "+" to IncomeGreen
                    TransactionType.EXPENSE -> "-" to ExpenseRed
                    TransactionType.TRANSFER -> "⇄" to TransferBlue
                }

                Text(
                    text = "$amountSign $amountFormatted",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = amountColor
                )

                Text(
                    text = transaction.category,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
