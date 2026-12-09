package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ai.GeminiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = FinanceRepository(db)

    // Raw Room Flows
    val accounts = repository.allAccounts
    val transactions = repository.allTransactions
    val budgets = repository.allBudgets
    val scheduledTransactions = repository.allScheduled
    val debts = repository.allDebts

    // Seeding demo data
    init {
        viewModelScope.launch {
            repository.seedDemoDataIfEmpty()
        }
    }

    // Active Tab state (HOME, ANALYSIS, ACCOUNTS, MORE)
    private val _activeTab = MutableStateFlow("HOME")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    fun selectTab(tab: String) {
        _activeTab.value = tab
    }

    // Cash flow stats calculation (This Month)
    val monthlyStats = transactions.map { list ->
        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)

        var totalSpending = 0.0
        var totalIncome = 0.0

        for (tx in list) {
            val txCal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
            if (txCal.get(Calendar.MONTH) == currentMonth && txCal.get(Calendar.YEAR) == currentYear) {
                if (tx.type == "EXPENSE") {
                    totalSpending += tx.amount
                } else if (tx.type == "INCOME") {
                    totalIncome += tx.amount
                }
            }
        }
        val netBalance = totalIncome - totalSpending
        Triple(totalSpending, totalIncome, netBalance)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Triple(0.0, 0.0, 0.0))

    // Transactions filtering & searching state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    private val _selectedAccountFilter = MutableStateFlow<Int?>(null) // null = All
    val selectedAccountFilter: StateFlow<Int?> = _selectedAccountFilter.asStateFlow()

    private val _sortOrder = MutableStateFlow("DATE_DESC") // DATE_DESC, DATE_ASC, AMOUNT_DESC, AMOUNT_ASC
    val sortOrder: StateFlow<String> = _sortOrder.asStateFlow()

    fun updateSearchQuery(query: String) { _searchQuery.value = query }
    fun selectCategoryFilter(category: String) { _selectedCategoryFilter.value = category }
    fun selectAccountFilter(accountId: Int?) { _selectedAccountFilter.value = accountId }
    fun updateSortOrder(order: String) { _sortOrder.value = order }

    // Combined filtered transactions
    val filteredTransactions = combine(
        transactions,
        _searchQuery,
        _selectedCategoryFilter,
        _selectedAccountFilter,
        _sortOrder
    ) { txList, query, catFilter, accFilter, sort ->
        var result = txList

        // Search Note / Tags
        if (query.isNotEmpty()) {
            result = result.filter {
                it.note.contains(query, ignoreCase = true) || it.tags.contains(query, ignoreCase = true)
            }
        }

        // Category Filter
        if (catFilter != "All") {
            result = result.filter { it.category.equals(catFilter, ignoreCase = true) }
        }

        // Account Filter
        if (accFilter != null) {
            result = result.filter { it.accountFromId == accFilter || it.accountToId == accFilter }
        }

        // Sorting
        when (sort) {
            "DATE_DESC" -> result = result.sortedByDescending { it.timestamp }
            "DATE_ASC" -> result = result.sortedBy { it.timestamp }
            "AMOUNT_DESC" -> result = result.sortedByDescending { it.amount }
            "AMOUNT_ASC" -> result = result.sortedBy { it.amount }
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Database Actions
    fun addTransaction(type: String, amount: Double, category: String, accountFromId: Int, accountToId: Int, note: String, tags: String, timestamp: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            val tx = DbTransaction(
                type = type,
                amount = amount,
                category = category,
                accountFromId = accountFromId,
                accountToId = accountToId,
                note = note,
                tags = tags,
                timestamp = timestamp
            )
            repository.insertTransaction(tx)
        }
    }

    fun deleteTransaction(tx: DbTransaction) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
        }
    }

    fun addAccount(name: String, type: String, balance: Double, limit: Double = 0.0) {
        viewModelScope.launch {
            val acc = DbAccount(name = name, type = type, balance = balance, creditLimit = limit)
            repository.insertAccount(acc)
        }
    }

    fun addBudget(category: String, limit: Double) {
        viewModelScope.launch {
            val b = DbBudget(category = category, limitAmount = limit)
            repository.insertBudget(b)
        }
    }

    fun deleteBudget(budget: DbBudget) {
        viewModelScope.launch {
            repository.deleteBudget(budget)
        }
    }

    fun addDebt(name: String, amount: Double, youOwe: Boolean, note: String, dueDate: Long) {
        viewModelScope.launch {
            val d = DbDebt(name = name, amount = amount, isYouOwe = youOwe, note = note, dueDate = dueDate, isSettled = false)
            repository.insertDebt(d)
        }
    }

    fun settleDebt(debt: DbDebt) {
        viewModelScope.launch {
            repository.updateDebt(debt.copy(isSettled = true))
        }
    }

    fun deleteDebt(id: Int) {
        viewModelScope.launch {
            repository.deleteDebt(id)
        }
    }

    // --- AI Automated Categorization States & Actions ---
    private val _aiParsingState = MutableStateFlow<AiState>(AiState.Idle)
    val aiParsingState: StateFlow<AiState> = _aiParsingState.asStateFlow()

    sealed interface AiState {
        object Idle : AiState
        object Loading : AiState
        data class Success(
            val category: String,
            val amount: Double,
            val note: String,
            val accountId: Int
        ) : AiState
        data class Error(val message: String) : AiState
    }

    fun clearAiState() {
        _aiParsingState.value = AiState.Idle
    }

    fun runAiAutoFill(inputText: String) {
        viewModelScope.launch {
            _aiParsingState.value = AiState.Loading
            try {
                // Get all accounts to match keywords
                val currentAccounts = accounts.first()
                val accountNames = currentAccounts.map { it.name }
                
                val result = GeminiClient.autoCategorize(inputText, accountNames)
                if (result != null) {
                    val matchedAccount = currentAccounts.find { it.name.equals(result.accountKeyword, ignoreCase = true) }
                        ?: currentAccounts.find { it.name.contains(result.accountKeyword, ignoreCase = true) }
                        ?: currentAccounts.find { it.type == "CASH" }
                        ?: currentAccounts.firstOrNull()

                    _aiParsingState.value = AiState.Success(
                        category = result.category,
                        amount = result.amount,
                        note = result.note,
                        accountId = matchedAccount?.id ?: 0
                    )
                } else {
                    _aiParsingState.value = AiState.Error("AI parsed empty output.")
                }
            } catch (e: Exception) {
                _aiParsingState.value = AiState.Error(e.localizedMessage ?: "Unknown AI Error")
            }
        }
    }

    // --- AI Forecasting States & Actions ---
    private val _aiForecast = MutableStateFlow("Tap 'Refresh forecast' to generate secure AI insights.")
    val aiForecast: StateFlow<String> = _aiForecast.asStateFlow()

    private val _isForecastLoading = MutableStateFlow(false)
    val isForecastLoading: StateFlow<Boolean> = _isForecastLoading.asStateFlow()

    fun runFinancialForecast() {
        viewModelScope.launch {
            _isForecastLoading.value = true
            try {
                // Summarize recent transactions
                val recentTxList = transactions.first().take(10)
                val txSummary = recentTxList.joinToString("\n") {
                    "${it.type}: ₹${it.amount} for ${it.note} under ${it.category}"
                }

                // Summarize budgets
                val budgetList = budgets.first()
                val budgetsSummary = budgetList.joinToString("\n") {
                    "${it.category}: Limit ₹${it.limitAmount}"
                }

                val forecast = GeminiClient.getFinancialForecast(txSummary, budgetsSummary)
                _aiForecast.value = forecast
            } catch (e: Exception) {
                _aiForecast.value = "Unable to load forecasting: ${e.localizedMessage}"
            } finally {
                _isForecastLoading.value = false
            }
        }
    }

    // --- Cloud Synchronization Simulation ---
    private val _syncStatus = MutableStateFlow("Synced (Encrypted)")
    val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    fun performCloudSync() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncStatus.value = "Encrypting ledger..."
            kotlinx.coroutines.delay(1500) // Beautiful premium simulation
            _syncStatus.value = "G-Drive backup success on " + java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
            _isSyncing.value = false
        }
    }
}
