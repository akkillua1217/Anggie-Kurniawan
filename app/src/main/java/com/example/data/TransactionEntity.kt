package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER
}

enum class AccountType {
    CASH,
    CASHLESS
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val accountType: AccountType,
    val subAccount: String = "Tunai", // e.g., "Dompet Kas", "BCA", "GoPay", "OVO", "Dana", "Mandiri", "QRIS"
    val transferToAccountType: AccountType? = null,
    val transferToSubAccount: String? = null,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
)
