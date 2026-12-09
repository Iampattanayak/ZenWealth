package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class DbAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // BANK, CREDIT_CARD, WALLET, CASH
    val balance: Double,
    val creditLimit: Double = 0.0 // Only for CREDIT_CARD
)

@Entity(tableName = "transactions")
data class DbTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // EXPENSE, INCOME, TRANSFER
    val amount: Double,
    val category: String,
    val accountFromId: Int, // The account from which money is spent/transferred
    val accountToId: Int = 0, // Only used for TRANSFER (to account)
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val tags: String = "", // Comma-separated tags
    val isAutomated: Boolean = false // Set to true if added via AI text parsing
)

@Entity(tableName = "budgets")
data class DbBudget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // e.g., "Food and Dining", "Shopping", "Rent", or "Overall"
    val limitAmount: Double,
    val period: String = "MONTHLY" // MONTHLY, ANNUAL
)

@Entity(tableName = "scheduled_transactions")
data class DbScheduledTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // EXPENSE, INCOME, TRANSFER
    val amount: Double,
    val category: String,
    val accountFromId: Int,
    val accountToId: Int = 0,
    val note: String = "",
    val intervalDays: Int = 30,
    val nextDueDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "debts")
data class DbDebt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val amount: Double,
    val isYouOwe: Boolean = true, // true if you owe, false if they owe you
    val note: String = "",
    val dueDate: Long = System.currentTimeMillis(),
    val isSettled: Boolean = false
)
