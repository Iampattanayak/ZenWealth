package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class FinanceRepository(private val db: AppDatabase) {

    private val accountDao = db.accountDao()
    private val transactionDao = db.transactionDao()
    private val budgetDao = db.budgetDao()
    private val scheduledDao = db.scheduledTransactionDao()
    private val debtDao = db.debtDao()

    val allAccounts: Flow<List<DbAccount>> = accountDao.getAllAccounts()
    val allTransactions: Flow<List<DbTransaction>> = transactionDao.getAllTransactions()
    val allBudgets: Flow<List<DbBudget>> = budgetDao.getAllBudgets()
    val allScheduled: Flow<List<DbScheduledTransaction>> = scheduledDao.getAllScheduled()
    val allDebts: Flow<List<DbDebt>> = debtDao.getAllDebts()

    // Smart transaction insertion that updates account balances
    suspend fun insertTransaction(tx: DbTransaction) = withContext(Dispatchers.IO) {
        // 1. Insert transaction
        transactionDao.insertTransaction(tx)

        // 2. Adjust account balances
        when (tx.type) {
            "EXPENSE" -> {
                val acc = accountDao.getAccountById(tx.accountFromId)
                if (acc != null) {
                    val newBalance = acc.balance - tx.amount
                    accountDao.updateAccount(acc.copy(balance = newBalance))
                }
            }
            "INCOME" -> {
                val acc = accountDao.getAccountById(tx.accountFromId)
                if (acc != null) {
                    val newBalance = acc.balance + tx.amount
                    accountDao.updateAccount(acc.copy(balance = newBalance))
                }
            }
            "TRANSFER" -> {
                val accFrom = accountDao.getAccountById(tx.accountFromId)
                val accTo = accountDao.getAccountById(tx.accountToId)
                if (accFrom != null) {
                    val newFromBalance = accFrom.balance - tx.amount
                    accountDao.updateAccount(accFrom.copy(balance = newFromBalance))
                }
                if (accTo != null) {
                    val newToBalance = accTo.balance + tx.amount
                    accountDao.updateAccount(accTo.copy(balance = newToBalance))
                }
            }
        }
    }

    suspend fun deleteTransaction(tx: DbTransaction) = withContext(Dispatchers.IO) {
        transactionDao.deleteTransaction(tx)

        // Reverse account balance adjustment
        when (tx.type) {
            "EXPENSE" -> {
                val acc = accountDao.getAccountById(tx.accountFromId)
                if (acc != null) {
                    val newBalance = acc.balance + tx.amount
                    accountDao.updateAccount(acc.copy(balance = newBalance))
                }
            }
            "INCOME" -> {
                val acc = accountDao.getAccountById(tx.accountFromId)
                if (acc != null) {
                    val newBalance = acc.balance - tx.amount
                    accountDao.updateAccount(acc.copy(balance = newBalance))
                }
            }
            "TRANSFER" -> {
                val accFrom = accountDao.getAccountById(tx.accountFromId)
                val accTo = accountDao.getAccountById(tx.accountToId)
                if (accFrom != null) {
                    val newFromBalance = accFrom.balance + tx.amount
                    accountDao.updateAccount(accFrom.copy(balance = newFromBalance))
                }
                if (accTo != null) {
                    val newToBalance = accTo.balance - tx.amount
                    accountDao.updateAccount(accTo.copy(balance = newToBalance))
                }
            }
        }
    }

    // Account methods
    suspend fun insertAccount(account: DbAccount) = withContext(Dispatchers.IO) {
        accountDao.insertAccount(account)
    }

    suspend fun updateAccount(account: DbAccount) = withContext(Dispatchers.IO) {
        accountDao.updateAccount(account)
    }

    suspend fun deleteAccount(account: DbAccount) = withContext(Dispatchers.IO) {
        accountDao.deleteAccount(account)
    }

    // Budget methods
    suspend fun insertBudget(budget: DbBudget) = withContext(Dispatchers.IO) {
        budgetDao.insertBudget(budget)
    }

    suspend fun deleteBudget(budget: DbBudget) = withContext(Dispatchers.IO) {
        budgetDao.deleteBudget(budget)
    }

    // Scheduled Transaction methods
    suspend fun insertScheduled(scheduled: DbScheduledTransaction) = withContext(Dispatchers.IO) {
        scheduledDao.insertScheduled(scheduled)
    }

    suspend fun deleteScheduled(id: Int) = withContext(Dispatchers.IO) {
        scheduledDao.deleteScheduled(id)
    }

    // Debt methods
    suspend fun insertDebt(debt: DbDebt) = withContext(Dispatchers.IO) {
        debtDao.insertDebt(debt)
    }

    suspend fun deleteDebt(id: Int) = withContext(Dispatchers.IO) {
        debtDao.deleteDebt(id)
    }

    suspend fun updateDebt(debt: DbDebt) = withContext(Dispatchers.IO) {
        debtDao.updateDebt(debt)
    }

    // Seed realistic demo data from the screenshots if database is empty
    suspend fun seedDemoDataIfEmpty() = withContext(Dispatchers.IO) {
        val existingAccounts = allAccounts.first()
        if (existingAccounts.isEmpty()) {
            // Seed Bank Accounts
            val seedAccounts = listOf(
                DbAccount(name = "Kotak Savings", type = "BANK", balance = 15591.0),
                DbAccount(name = "SBI", type = "BANK", balance = 108599.0),
                DbAccount(name = "Jupiter", type = "BANK", balance = 0.0),
                DbAccount(name = "Indie", type = "BANK", balance = 0.0),
                DbAccount(name = "Fi", type = "BANK", balance = 0.0),
                DbAccount(name = "Kotak Spendz", type = "BANK", balance = 0.0),
                
                // Seed Credit Cards
                DbAccount(name = "IDFC First WoW", type = "CREDIT_CARD", balance = 2500.0, creditLimit = 50000.0),
                DbAccount(name = "One Card", type = "CREDIT_CARD", balance = 3500.0, creditLimit = 100000.0),
                DbAccount(name = "RBL Bank CC", type = "CREDIT_CARD", balance = 25000.0, creditLimit = 150000.0),
                DbAccount(name = "Simpl", type = "CREDIT_CARD", balance = 13000.0, creditLimit = 20000.0),

                // Seed Wallets & Cash
                DbAccount(name = "UPI Lite", type = "WALLET", balance = 0.0),
                DbAccount(name = "Cash", type = "CASH", balance = 0.0)
            )
            accountDao.insertAccounts(seedAccounts)

            // Retrieve generated IDs
            val accountsWithIds = accountDao.getAllAccounts().first()
            val sbiId = accountsWithIds.find { it.name == "SBI" }?.id ?: 1
            val kotakId = accountsWithIds.find { it.name == "Kotak Savings" }?.id ?: 2

            // Seed Transactions
            val cal = Calendar.getInstance()
            cal.set(2026, Calendar.MAY, 31, 23, 59)
            val time31May = cal.timeInMillis

            val seedTransactions = listOf(
                DbTransaction(
                    type = "EXPENSE",
                    amount = 16660.0,
                    category = "Others",
                    accountFromId = sbiId,
                    note = "Total expenses for May 2026",
                    timestamp = time31May,
                    tags = "monthly"
                ),
                DbTransaction(
                    type = "TRANSFER",
                    amount = 3710.0,
                    category = "Transfer",
                    accountFromId = kotakId,
                    accountToId = sbiId,
                    note = "Expenses from Bot",
                    timestamp = time31May - 14 * 60 * 60 * 1000 // Earlier that day
                ),
                DbTransaction(
                    type = "EXPENSE",
                    amount = 4560.0,
                    category = "Rent",
                    accountFromId = sbiId,
                    note = "Rent + Electric Bill",
                    timestamp = time31May - 15 * 60 * 60 * 1000,
                    tags = "bills"
                ),
                DbTransaction(
                    type = "EXPENSE",
                    amount = 1927.0,
                    category = "Shopping",
                    accountFromId = sbiId,
                    note = "Pi Accessories (B)",
                    timestamp = time31May - 16 * 60 * 60 * 1000,
                    tags = "business"
                ),
                DbTransaction(
                    type = "EXPENSE",
                    amount = 615.0,
                    category = "Food and Dining",
                    accountFromId = sbiId,
                    note = "Snacks (B)",
                    timestamp = time31May - 17 * 60 * 60 * 1000
                ),
                DbTransaction(
                    type = "EXPENSE",
                    amount = 444.0,
                    category = "Mobile",
                    accountFromId = sbiId,
                    note = "Recharge (B)",
                    timestamp = time31May - 18 * 60 * 60 * 1000
                ),
                DbTransaction(
                    type = "EXPENSE",
                    amount = 60.0,
                    category = "Rent",
                    accountFromId = sbiId,
                    note = "Room (B)",
                    timestamp = time31May - 19 * 60 * 60 * 1000
                ),
                DbTransaction(
                    type = "EXPENSE",
                    amount = 2160.0,
                    category = "Travelling",
                    accountFromId = sbiId,
                    note = "Hotel",
                    timestamp = time31May - 20 * 60 * 60 * 1000,
                    tags = "kota"
                ),
                DbTransaction(
                    type = "EXPENSE",
                    amount = 60.0,
                    category = "Education",
                    accountFromId = sbiId,
                    note = "Admit Card Print",
                    timestamp = time31May - 21 * 60 * 60 * 1000
                )
            )

            // Insert transactions directly (bypass balance alteration since they match screenshot balances)
            for (t in seedTransactions) {
                transactionDao.insertTransaction(t)
            }

            // Seed Budgets
            val seedBudgets = listOf(
                DbBudget(category = "Food and Dining", limitAmount = 5000.0),
                DbBudget(category = "Rent", limitAmount = 10000.0),
                DbBudget(category = "Travelling", limitAmount = 3000.0)
            )
            for (b in seedBudgets) {
                budgetDao.insertBudget(b)
            }

            // Seed Debt
            val calDebt = Calendar.getInstance()
            calDebt.add(Calendar.DAY_OF_YEAR, -5) // Overdue
            debtDao.insertDebt(
                DbDebt(
                    name = "Pending Donation",
                    amount = 9500.0,
                    isYouOwe = true,
                    note = "Annual charity",
                    dueDate = calDebt.timeInMillis,
                    isSettled = false
                )
            )
        }
    }
}
