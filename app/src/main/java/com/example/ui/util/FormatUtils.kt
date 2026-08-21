package com.example.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.AccountType
import com.example.data.TransactionType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val indonesianLocale = Locale("id", "ID")
    private val currencyFormat = NumberFormat.getCurrencyInstance(indonesianLocale).apply {
        maximumFractionDigits = 0
    }

    fun formatRupiah(amount: Double): String {
        return try {
            val formatted = currencyFormat.format(amount)
            // Replace standard "Rp" spacing if needed
            formatted.replace("Rp", "Rp ").trim()
        } catch (e: Exception) {
            "Rp " + String.format(Locale.GERMANY, "%,.0f", amount)
        }
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", indonesianLocale)
        return sdf.format(Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("HH:mm", indonesianLocale)
        return sdf.format(Date(timestamp))
    }

    fun formatHeaderDate(timestamp: Long): String {
        val calNow = Calendar.getInstance()
        val calTx = Calendar.getInstance().apply { timeInMillis = timestamp }

        val isToday = calNow.get(Calendar.YEAR) == calTx.get(Calendar.YEAR) &&
                calNow.get(Calendar.DAY_OF_YEAR) == calTx.get(Calendar.DAY_OF_YEAR)

        calNow.add(Calendar.DAY_OF_YEAR, -1)
        val isYesterday = calNow.get(Calendar.YEAR) == calTx.get(Calendar.YEAR) &&
                calNow.get(Calendar.DAY_OF_YEAR) == calTx.get(Calendar.DAY_OF_YEAR)

        return when {
            isToday -> "Hari Ini • " + formatDate(timestamp)
            isYesterday -> "Kemarin • " + formatDate(timestamp)
            else -> formatDate(timestamp)
        }
    }

    fun getCategoryIcon(category: String): ImageVector {
        return when (category) {
            "Makanan & Minuman" -> Icons.Default.Fastfood
            "Transportasi" -> Icons.Default.DirectionsBus
            "Belanja" -> Icons.Default.ShoppingBag
            "Tagihan & Pulsa", "Tagihan" -> Icons.Default.Receipt
            "Hiburan" -> Icons.Default.Movie
            "Kesehatan" -> Icons.Default.LocalHospital
            "Pendidikan" -> Icons.Default.School
            "Olahraga" -> Icons.Default.FitnessCenter
            "Gaji" -> Icons.Default.Work
            "Bisnis & Jualan" -> Icons.Default.Storefront
            "Freelance" -> Icons.Default.Work
            "Bonus & THR" -> Icons.Default.CardGiftcard
            "Investasi" -> Icons.Default.TrendingUp
            "Transfer" -> Icons.Default.SyncAlt
            else -> Icons.Default.Sell
        }
    }

    fun getCategoryColor(category: String): Color {
        return when (category) {
            "Makanan & Minuman" -> Color(0xFFF97316) // Orange
            "Transportasi" -> Color(0xFF3B82F6) // Blue
            "Belanja" -> Color(0xFFEC4899) // Pink
            "Tagihan & Pulsa", "Tagihan" -> Color(0xFFEAB308) // Amber
            "Hiburan" -> Color(0xFF8B5CF6) // Purple
            "Kesehatan" -> Color(0xFFEF4444) // Red
            "Pendidikan" -> Color(0xFF06B6D4) // Cyan
            "Gaji" -> Color(0xFF10B981) // Emerald
            "Bisnis & Jualan" -> Color(0xFF059669) // Dark green
            "Freelance" -> Color(0xFF14B8A6) // Teal
            "Bonus & THR" -> Color(0xFFF59E0B) // Golden
            "Investasi" -> Color(0xFF6366F1) // Indigo
            "Transfer" -> Color(0xFF2563EB) // Royal blue
            else -> Color(0xFF64748B) // Slate
        }
    }

    val expenseCategories = listOf(
        "Makanan & Minuman",
        "Transportasi",
        "Belanja",
        "Tagihan & Pulsa",
        "Hiburan",
        "Kesehatan",
        "Pendidikan",
        "Lainnya"
    )

    val incomeCategories = listOf(
        "Gaji",
        "Bisnis & Jualan",
        "Freelance",
        "Bonus & THR",
        "Investasi",
        "Hadiah",
        "Lainnya"
    )

    val cashAccounts = listOf(
        "Dompet Tunai",
        "Kas Kecil (Petty Cash)",
        "Celengan / Brankas"
    )

    val cashlessAccounts = listOf(
        "QRIS / Digital",
        "BCA",
        "Mandiri",
        "BRI",
        "BNI",
        "Bank Jago",
        "GoPay",
        "OVO",
        "DANA",
        "ShopeePay",
        "Kartu Kredit / Debit"
    )
}
