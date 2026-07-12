package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BudgetEntity
import com.example.data.ExpenseDatabase
import com.example.data.ExpenseRepository
import com.example.data.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository
    val transactionsState: StateFlow<List<TransactionEntity>>
    val budgetsState: StateFlow<List<BudgetEntity>>

    // UI Configuration & Filter States
    var currencySymbol by mutableStateOf("$")
        private set

    var isDarkThemeOverride by mutableStateOf<Boolean?>(null)
        private set

    var searchQuery by mutableStateOf("")
    var selectedFilterTimeframe by mutableStateOf("All") // "Today", "This Week", "This Month", "Custom", "All"
    var customStartDate by mutableStateOf<Long?>(null)
    var customEndDate by mutableStateOf<Long?>(null)

    // Alert & Message states
    var budgetWarningMessage by mutableStateOf<String?>(null)
    var csvImportResultMessage by mutableStateOf<String?>(null)

    init {
        val db = ExpenseDatabase.getDatabase(application)
        repository = ExpenseRepository(db.dao)
        transactionsState = repository.allTransactions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Fetch budgets for current month
        val currentMonthYear = getCurrentMonthYearString()
        budgetsState = repository.getBudgetsForMonth(currentMonthYear)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Check and pre-populate mock data if empty
        viewModelScope.launch {
            if (repository.allTransactions.first().isEmpty()) {
                prePopulateMockData()
            }
        }
    }

    private fun getCurrentMonthYearString(): String {
        val cal = Calendar.getInstance()
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        return String.format("%02d-%d", month, year)
    }

    private suspend fun prePopulateMockData() {
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L

        val mockList = listOf(
            TransactionEntity(amount = 4500.00, type = "INCOME", category = "Salary", note = "Monthly paycheck", dateMillis = now - 5 * oneDay),
            TransactionEntity(amount = 45.50, type = "EXPENSE", category = "Food", note = "Dinner with friends", dateMillis = now - 4 * oneDay),
            TransactionEntity(amount = 120.00, type = "EXPENSE", category = "Bills", note = "Electricity bill", dateMillis = now - 3 * oneDay),
            TransactionEntity(amount = 15.00, type = "EXPENSE", category = "Transport", note = "Uber ride", dateMillis = now - 2 * oneDay),
            TransactionEntity(amount = 89.99, type = "EXPENSE", category = "Shopping", note = "Winter jacket", dateMillis = now - oneDay),
            TransactionEntity(amount = 250.00, type = "INCOME", category = "Gift", note = "Birthday present", dateMillis = now),
            TransactionEntity(amount = 30.00, type = "EXPENSE", category = "Entertainment", note = "Cinema tickets", dateMillis = now)
        )

        for (t in mockList) {
            repository.insertTransaction(t)
        }

        // Add some default budget limits
        repository.saveBudget(BudgetEntity("Food", 300.0, getCurrentMonthYearString()))
        repository.saveBudget(BudgetEntity("Shopping", 200.0, getCurrentMonthYearString()))
        repository.saveBudget(BudgetEntity("Entertainment", 100.0, getCurrentMonthYearString()))
        repository.saveBudget(BudgetEntity("Global", 1000.0, getCurrentMonthYearString()))
    }

    // Filtered Transactions Flow
    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        transactionsState,
        MutableStateFlow("") // Placeholder to allow triggering re-evaluation or combining with other states
    ) { txs, _ ->
        txs.filter { t ->
            // Search filter
            val matchesSearch = t.note.contains(searchQuery, ignoreCase = true) ||
                    t.category.contains(searchQuery, ignoreCase = true)

            // Date filter
            val matchesDate = when (selectedFilterTimeframe) {
                "Today" -> isSameDay(t.dateMillis, System.currentTimeMillis())
                "This Week" -> isThisWeek(t.dateMillis)
                "This Month" -> isThisMonth(t.dateMillis)
                "Custom" -> {
                    val start = customStartDate ?: 0L
                    val end = customEndDate ?: Long.MAX_VALUE
                    t.dateMillis in start..end
                }
                else -> true
            }

            matchesSearch && matchesDate
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun addTransaction(amount: Double, type: String, category: String, note: String, dateMillis: Long, isEncrypted: Boolean = false) {
        viewModelScope.launch {
            val t = TransactionEntity(
                amount = amount,
                type = type,
                category = category,
                note = note,
                dateMillis = dateMillis,
                isEncrypted = isEncrypted
            )
            repository.insertTransaction(t)
            checkBudgetLimits(category)
        }
    }

    fun updateTransaction(id: Int, amount: Double, type: String, category: String, note: String, dateMillis: Long, isEncrypted: Boolean = false) {
        viewModelScope.launch {
            val t = TransactionEntity(
                id = id,
                amount = amount,
                type = type,
                category = category,
                note = note,
                dateMillis = dateMillis,
                isEncrypted = isEncrypted
            )
            repository.updateTransaction(t)
            checkBudgetLimits(category)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun saveBudget(category: String, limit: Double) {
        viewModelScope.launch {
            repository.saveBudget(BudgetEntity(category, limit, getCurrentMonthYearString()))
        }
    }

    fun deleteBudget(category: String) {
        viewModelScope.launch {
            repository.deleteBudget(category)
        }
    }

    fun setCurrency(symbol: String) {
        currencySymbol = symbol
    }

    fun toggleTheme(isDark: Boolean) {
        isDarkThemeOverride = isDark
    }

    fun resetThemeToSystem() {
        isDarkThemeOverride = null
    }

    fun decryptString(input: String): String {
        return repository.decryptString(input)
    }

    // Export & Import CSV
    fun exportToCsv(): String {
        return repository.exportToCsv(transactionsState.value)
    }

    fun importFromCsv(csvContent: String) {
        viewModelScope.launch {
            val result = repository.importFromCsv(csvContent)
            csvImportResultMessage = if (result.isSuccess) {
                "Imported ${result.getOrNull()} transactions successfully!"
            } else {
                "Error importing CSV: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun clearCsvResultMessage() {
        csvImportResultMessage = null
    }

    fun clearBudgetWarning() {
        budgetWarningMessage = null
    }

    // Budget Limit Checks
    private fun checkBudgetLimits(category: String) {
        viewModelScope.launch {
            val budgets = budgetsState.value
            val transactions = transactionsState.value

            // 1. Check Category Specific Budget
            val catBudget = budgets.find { it.category.equals(category, ignoreCase = true) }
            if (catBudget != null) {
                val spent = transactions
                    .filter { it.type == "EXPENSE" && it.category.equals(category, ignoreCase = true) && isThisMonth(it.dateMillis) }
                    .sumOf { it.amount }
                if (spent > catBudget.limitAmount) {
                    budgetWarningMessage = "Warning! You have exceeded your $category budget limit of $currencySymbol${catBudget.limitAmount} (Spent: $currencySymbol$spent)!"
                    return@launch
                }
            }

            // 2. Check Global Budget
            val globalBudget = budgets.find { it.category.equals("Global", ignoreCase = true) }
            if (globalBudget != null) {
                val totalSpent = transactions
                    .filter { it.type == "EXPENSE" && isThisMonth(it.dateMillis) }
                    .sumOf { it.amount }
                if (totalSpent > globalBudget.limitAmount) {
                    budgetWarningMessage = "Warning! You have exceeded your Global Monthly budget of $currencySymbol${globalBudget.limitAmount} (Spent: $currencySymbol$totalSpent)!"
                }
            }
        }
    }

    // Helper functions for Date check
    private fun isSameDay(t1: Long, t2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isThisWeek(millis: Long): Boolean {
        val cal = Calendar.getInstance()
        val currentWeek = cal.get(Calendar.WEEK_OF_YEAR)
        val currentYear = cal.get(Calendar.YEAR)

        cal.timeInMillis = millis
        return cal.get(Calendar.WEEK_OF_YEAR) == currentWeek && cal.get(Calendar.YEAR) == currentYear
    }

    private fun isThisMonth(millis: Long): Boolean {
        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)

        cal.timeInMillis = millis
        return cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear
    }
}
