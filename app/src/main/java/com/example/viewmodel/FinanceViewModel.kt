package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountType
import com.example.data.AppDatabase
import com.example.data.TransactionEntity
import com.example.data.TransactionRepository
import com.example.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class TimePeriodFilter {
    ALL,
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    THIS_YEAR
}

data class FinanceSummary(
    val totalCashBalance: Double = 0.0,
    val totalCashlessBalance: Double = 0.0,
    val netBalance: Double = 0.0,
    val periodIncome: Double = 0.0,
    val periodExpense: Double = 0.0,
    val periodCashExpense: Double = 0.0,
    val periodCashlessExpense: Double = 0.0,
    val periodCashIncome: Double = 0.0,
    val periodCashlessIncome: Double = 0.0,
    val expenseCategoryBreakdown: Map<String, Double> = emptyMap(),
    val incomeCategoryBreakdown: Map<String, Double> = emptyMap(),
    val cashVsCashlessExpenseRatio: Float = 0f // 0 to 1, cash ratio
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository

    init {
        val db = AppDatabase.getDatabase(application, viewModelScope)
        repository = TransactionRepository(db.transactionDao())
    }

    val rawTransactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val searchQuery = MutableStateFlow("")
    val selectedPeriod = MutableStateFlow(TimePeriodFilter.THIS_MONTH)
    val selectedAccountFilter = MutableStateFlow<AccountType?>(null) // null = all
    val selectedTypeFilter = MutableStateFlow<TransactionType?>(null) // null = all
    val selectedCategoryFilter = MutableStateFlow<String?>(null)

    // Current editing transaction for modal bottom sheet
    val editingTransaction = MutableStateFlow<TransactionEntity?>(null)
    val isAddEditSheetOpen = MutableStateFlow(false)

    data class FilterParams(
        val query: String,
        val period: TimePeriodFilter,
        val accountFilter: AccountType?,
        val typeFilter: TransactionType?,
        val categoryFilter: String?
    )

    private val filterParams: StateFlow<FilterParams> = combine(
        searchQuery,
        selectedPeriod,
        selectedAccountFilter,
        selectedTypeFilter,
        selectedCategoryFilter
    ) { query, period, acc, type, cat ->
        FilterParams(query, period, acc, type, cat)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FilterParams("", TimePeriodFilter.THIS_MONTH, null, null, null)
    )

    // Filtered transactions
    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        rawTransactions,
        filterParams
    ) { txList, filters ->
        val now = Calendar.getInstance()

        txList.filter { tx ->
            // Account filter
            val matchesAccount = when (filters.accountFilter) {
                null -> true
                AccountType.CASH -> tx.accountType == AccountType.CASH || tx.transferToAccountType == AccountType.CASH
                AccountType.CASHLESS -> tx.accountType == AccountType.CASHLESS || tx.transferToAccountType == AccountType.CASHLESS
            }

            // Type filter
            val matchesType = filters.typeFilter == null || tx.type == filters.typeFilter

            // Category filter
            val matchesCategory = filters.categoryFilter == null || tx.category == filters.categoryFilter

            // Search query filter
            val matchesQuery = filters.query.isBlank() ||
                    tx.title.contains(filters.query, ignoreCase = true) ||
                    tx.subAccount.contains(filters.query, ignoreCase = true) ||
                    tx.category.contains(filters.query, ignoreCase = true) ||
                    tx.note.contains(filters.query, ignoreCase = true)

            // Period filter
            val txCal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
            val matchesPeriod = when (filters.period) {
                TimePeriodFilter.ALL -> true
                TimePeriodFilter.TODAY -> {
                    now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
                            now.get(Calendar.DAY_OF_YEAR) == txCal.get(Calendar.DAY_OF_YEAR)
                }
                TimePeriodFilter.THIS_WEEK -> {
                    now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
                            now.get(Calendar.WEEK_OF_YEAR) == txCal.get(Calendar.WEEK_OF_YEAR)
                }
                TimePeriodFilter.THIS_MONTH -> {
                    now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
                            now.get(Calendar.MONTH) == txCal.get(Calendar.MONTH)
                }
                TimePeriodFilter.THIS_YEAR -> {
                    now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR)
                }
            }

            matchesAccount && matchesType && matchesCategory && matchesQuery && matchesPeriod
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Finance Summary Calculation
    val financeSummary: StateFlow<FinanceSummary> = combine(
        rawTransactions,
        selectedPeriod
    ) { txList, period ->
        var totalCash = 0.0
        var totalCashless = 0.0

        var periodInc = 0.0
        var periodExp = 0.0
        var periodCashExp = 0.0
        var periodCashlessExp = 0.0
        var periodCashInc = 0.0
        var periodCashlessInc = 0.0

        val expCatMap = mutableMapOf<String, Double>()
        val incCatMap = mutableMapOf<String, Double>()

        val now = Calendar.getInstance()

        for (tx in txList) {
            // Lifetime Balance calculation
            when (tx.type) {
                TransactionType.INCOME -> {
                    if (tx.accountType == AccountType.CASH) {
                        totalCash += tx.amount
                    } else {
                        totalCashless += tx.amount
                    }
                }
                TransactionType.EXPENSE -> {
                    if (tx.accountType == AccountType.CASH) {
                        totalCash -= tx.amount
                    } else {
                        totalCashless -= tx.amount
                    }
                }
                TransactionType.TRANSFER -> {
                    if (tx.accountType == AccountType.CASH && tx.transferToAccountType == AccountType.CASHLESS) {
                        totalCash -= tx.amount
                        totalCashless += tx.amount
                    } else if (tx.accountType == AccountType.CASHLESS && tx.transferToAccountType == AccountType.CASH) {
                        totalCashless -= tx.amount
                        totalCash += tx.amount
                    }
                }
            }

            // Check if tx falls within selected period
            val txCal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
            val inPeriod = when (period) {
                TimePeriodFilter.ALL -> true
                TimePeriodFilter.TODAY -> {
                    now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
                            now.get(Calendar.DAY_OF_YEAR) == txCal.get(Calendar.DAY_OF_YEAR)
                }
                TimePeriodFilter.THIS_WEEK -> {
                    now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
                            now.get(Calendar.WEEK_OF_YEAR) == txCal.get(Calendar.WEEK_OF_YEAR)
                }
                TimePeriodFilter.THIS_MONTH -> {
                    now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
                            now.get(Calendar.MONTH) == txCal.get(Calendar.MONTH)
                }
                TimePeriodFilter.THIS_YEAR -> {
                    now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR)
                }
            }

            if (inPeriod) {
                when (tx.type) {
                    TransactionType.INCOME -> {
                        periodInc += tx.amount
                        incCatMap[tx.category] = (incCatMap[tx.category] ?: 0.0) + tx.amount
                        if (tx.accountType == AccountType.CASH) {
                            periodCashInc += tx.amount
                        } else {
                            periodCashlessInc += tx.amount
                        }
                    }
                    TransactionType.EXPENSE -> {
                        periodExp += tx.amount
                        expCatMap[tx.category] = (expCatMap[tx.category] ?: 0.0) + tx.amount
                        if (tx.accountType == AccountType.CASH) {
                            periodCashExp += tx.amount
                        } else {
                            periodCashlessExp += tx.amount
                        }
                    }
                    TransactionType.TRANSFER -> {
                        // Transfer doesn't alter net period income/expense
                    }
                }
            }
        }

        val totalExp = periodCashExp + periodCashlessExp
        val cashRatio = if (totalExp > 0) (periodCashExp / totalExp).toFloat() else 0.5f

        FinanceSummary(
            totalCashBalance = totalCash,
            totalCashlessBalance = totalCashless,
            netBalance = totalCash + totalCashless,
            periodIncome = periodInc,
            periodExpense = periodExp,
            periodCashExpense = periodCashExp,
            periodCashlessExpense = periodCashlessExp,
            periodCashIncome = periodCashInc,
            periodCashlessIncome = periodCashlessInc,
            expenseCategoryBreakdown = expCatMap.toList().sortedByDescending { it.second }.toMap(),
            incomeCategoryBreakdown = incCatMap.toList().sortedByDescending { it.second }.toMap(),
            cashVsCashlessExpenseRatio = cashRatio
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceSummary()
    )

    fun openAddSheet(presetType: TransactionType = TransactionType.EXPENSE) {
        editingTransaction.value = null
        isAddEditSheetOpen.value = true
    }

    fun openEditSheet(transaction: TransactionEntity) {
        editingTransaction.value = transaction
        isAddEditSheetOpen.value = true
    }

    fun closeSheet() {
        isAddEditSheetOpen.value = false
        editingTransaction.value = null
    }

    fun saveTransaction(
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
    ) {
        viewModelScope.launch {
            val current = editingTransaction.value
            if (current == null) {
                val newTx = TransactionEntity(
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
                repository.insert(newTx)
            } else {
                val updatedTx = current.copy(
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
                repository.update(updatedTx)
            }
            closeSheet()
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    fun resetSampleData() {
        viewModelScope.launch {
            repository.resetSampleData()
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}
