package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY type ASC, name ASC")
    fun getAllAccounts(): Flow<List<DbAccount>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccountById(id: Int): DbAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: DbAccount)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<DbAccount>)

    @Update
    suspend fun updateAccount(account: DbAccount)

    @Delete
    suspend fun deleteAccount(account: DbAccount)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<DbTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: DbTransaction)

    @Update
    suspend fun updateTransaction(transaction: DbTransaction)

    @Delete
    suspend fun deleteTransaction(transaction: DbTransaction)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Int)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets")
    fun getAllBudgets(): Flow<List<DbBudget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: DbBudget)

    @Update
    suspend fun updateBudget(budget: DbBudget)

    @Delete
    suspend fun deleteBudget(budget: DbBudget)
}

@Dao
interface ScheduledTransactionDao {
    @Query("SELECT * FROM scheduled_transactions ORDER BY nextDueDate ASC")
    fun getAllScheduled(): Flow<List<DbScheduledTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduled(scheduled: DbScheduledTransaction)

    @Query("DELETE FROM scheduled_transactions WHERE id = :id")
    suspend fun deleteScheduled(id: Int)
}

@Dao
interface DebtDao {
    @Query("SELECT * FROM debts ORDER BY isSettled ASC, dueDate ASC")
    fun getAllDebts(): Flow<List<DbDebt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DbDebt)

    @Update
    suspend fun updateDebt(debt: DbDebt)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteDebt(id: Int)
}
