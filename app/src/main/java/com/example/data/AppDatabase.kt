package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = try {
        TransactionType.valueOf(value)
    } catch (e: Exception) {
        TransactionType.EXPENSE
    }

    @TypeConverter
    fun fromAccountType(value: AccountType?): String? = value?.name

    @TypeConverter
    fun toAccountType(value: String?): AccountType? = value?.let {
        try {
            AccountType.valueOf(it)
        } catch (e: Exception) {
            null
        }
    }
}

@Database(entities = [TransactionEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "catatan_keuangan.db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.transactionDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(dao: TransactionDao) {
            val now = System.currentTimeMillis()
            val dayMillis = 86400000L

            val sampleList = listOf(
                TransactionEntity(
                    title = "Gaji Bulanan",
                    amount = 8500000.0,
                    type = TransactionType.INCOME,
                    accountType = AccountType.CASHLESS,
                    subAccount = "BCA",
                    category = "Gaji",
                    timestamp = now - (dayMillis * 3),
                    note = "Transfer gaji kantor bulanan"
                ),
                TransactionEntity(
                    title = "Tarik Tunai ATM",
                    amount = 1000000.0,
                    type = TransactionType.TRANSFER,
                    accountType = AccountType.CASHLESS,
                    subAccount = "BCA",
                    transferToAccountType = AccountType.CASH,
                    transferToSubAccount = "Dompet Tunai",
                    category = "Transfer",
                    timestamp = now - (dayMillis * 2),
                    note = "Tarik tunai untuk pegangan harian"
                ),
                TransactionEntity(
                    title = "Makan Siang Warteg",
                    amount = 28000.0,
                    type = TransactionType.EXPENSE,
                    accountType = AccountType.CASH,
                    subAccount = "Dompet Tunai",
                    category = "Makanan & Minuman",
                    timestamp = now - (dayMillis * 1),
                    note = "Nasi rames + es teh manis"
                ),
                TransactionEntity(
                    title = "Kopi & Snack Cafe",
                    amount = 45000.0,
                    type = TransactionType.EXPENSE,
                    accountType = AccountType.CASHLESS,
                    subAccount = "QRIS GoPay",
                    category = "Makanan & Minuman",
                    timestamp = now - (dayMillis * 1) + 3600000L,
                    note = "Bayar pakai scan QRIS"
                ),
                TransactionEntity(
                    title = "Belanja Bulanan Supermarket",
                    amount = 620000.0,
                    type = TransactionType.EXPENSE,
                    accountType = AccountType.CASHLESS,
                    subAccount = "Mandiri",
                    category = "Belanja",
                    timestamp = now - (dayMillis * 1) + 7200000L,
                    note = "Kebutuhan pokok dan sabun"
                ),
                TransactionEntity(
                    title = "Bensin Motor",
                    amount = 50000.0,
                    type = TransactionType.EXPENSE,
                    accountType = AccountType.CASH,
                    subAccount = "Dompet Tunai",
                    category = "Transportasi",
                    timestamp = now - 18000000L,
                    note = "Isi Pertamax SPBU"
                ),
                TransactionEntity(
                    title = "Bonus Freelance Desain",
                    amount = 1250000.0,
                    type = TransactionType.INCOME,
                    accountType = AccountType.CASHLESS,
                    subAccount = "DANA",
                    category = "Freelance",
                    timestamp = now - 10800000L,
                    note = "Hasil project logo klien"
                ),
                TransactionEntity(
                    title = "Beli Pulsa & Paket Data",
                    amount = 100000.0,
                    type = TransactionType.EXPENSE,
                    accountType = AccountType.CASHLESS,
                    subAccount = "OVO",
                    category = "Tagihan & Pulsa",
                    timestamp = now - 3600000L,
                    note = "Paket internet bulanan"
                )
            )
            dao.insertAll(sampleList)
        }
    }
}
