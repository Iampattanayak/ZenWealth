package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.FinanceViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: FinanceViewModel,
    onSeeAllTransactions: () -> Unit,
    onOpenAddBudget: () -> Unit,
    onOpenAddDebt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.monthlyStats.collectAsState()
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val budgets by viewModel.budgets.collectAsState(initial = emptyList())
    val debts by viewModel.debts.collectAsState(initial = emptyList())
    val syncStatus by viewModel.syncStatus.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    val totalSpending = stats.first
    val totalIncome = stats.second
    val netBalance = stats.third

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Premium Obsidian Greeting Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Good Afternoon,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryDark
                    )
                    Text(
                        text = "Muktadi",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sync Button
                    IconButton(
                        onClick = { viewModel.performCloudSync() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CardSurfaceDark)
                            .size(44.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = TealPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "Sync",
                                tint = TealPrimary
                            )
                        }
                    }

                    // Profile Avatar
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(TealPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "M",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Sync Status message
            if (syncStatus.isNotEmpty()) {
                Text(
                    text = syncStatus,
                    style = MaterialTheme.typography.labelSmall,
                    color = TealAccentLight,
                    modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                )
            }
        }

        // CASH FLOW CARD (Spending, Income, Net Balance)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cash_flow_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CASH FLOW",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondaryDark,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(InnerSurfaceDark)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "This Month",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF21005D),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "SPENDING",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralExpense,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = formatCurrency(totalSpending),
                                style = MaterialTheme.typography.displayMedium,
                                color = TextPrimaryDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "INCOME",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldIncome,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = formatCurrency(totalIncome),
                                style = MaterialTheme.typography.displayMedium,
                                color = TextPrimaryDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Divider(color = InnerSurfaceDark, thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Net Balance",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondaryDark
                        )
                        Text(
                            text = formatCurrency(netBalance),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (netBalance >= 0) EmeraldIncome else CoralExpense,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // RECENT TRANSACTIONS HEADER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimaryDark
                )
                Text(
                    text = "See all",
                    color = TealPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onSeeAllTransactions() }
                        .testTag("see_all_button")
                )
            }
        }

        // RECENT TRANSACTIONS LIST
        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No transactions logged yet.", color = TextSecondaryDark)
                }
            }
        } else {
            items(transactions.take(4)) { tx ->
                val meta = getCategoryMetadata(tx.category)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recent_transaction_item_${tx.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category Circle Icon
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(meta.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = meta.icon,
                                contentDescription = tx.category,
                                tint = meta.color
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = tx.note.ifEmpty { tx.category },
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimaryDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = "Account",
                                    tint = TextMutedDark,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (tx.type == "TRANSFER") "Transfer" else tx.category,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryDark
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = if (tx.type == "EXPENSE") "-${formatCurrency(tx.amount)}" else formatCurrency(tx.amount),
                                style = MaterialTheme.typography.titleMedium,
                                color = when (tx.type) {
                                    "EXPENSE" -> CoralExpense
                                    "INCOME" -> EmeraldIncome
                                    else -> TextPrimaryDark
                                },
                                fontWeight = FontWeight.Bold
                            )
                            val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                            Text(
                                text = sdf.format(Date(tx.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedDark
                            )
                        }
                    }
                }
            }
        }

        // BUDGETS SECTION
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Budgets",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimaryDark
                )
                IconButton(onClick = onOpenAddBudget) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Add Budget",
                        tint = TealPrimary
                    )
                }
            }
        }

        if (budgets.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(InnerSurfaceDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Savings,
                                contentDescription = "Budget",
                                tint = TextSecondaryDark,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = "No Budget Yet?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                        Text(
                            text = "Set a monthly budget to achieve your saving goals.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryDark,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Button(
                            onClick = onOpenAddBudget,
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Set Budget", color = Color.White)
                        }
                    }
                }
            }
        } else {
            items(budgets) { b ->
                // Calculate actual spending for this category
                val spent = transactions
                    .filter { it.type == "EXPENSE" && it.category.equals(b.category, ignoreCase = true) }
                    .sumOf { it.amount }

                val progress = if (b.limitAmount > 0) (spent / b.limitAmount).toFloat() else 0f
                val colorMeta = getCategoryMetadata(b.category)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_item_${b.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(colorMeta.color.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = colorMeta.icon,
                                        contentDescription = b.category,
                                        tint = colorMeta.color,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = b.category,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteBudget(b) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = CoralExpense,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = progress.coerceIn(0f, 1f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (progress > 1f) CoralExpense else colorMeta.color,
                            trackColor = InnerSurfaceDark
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${formatCurrency(spent)} Spent",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (spent > b.limitAmount) CoralExpense else TextSecondaryDark
                            )
                            Text(
                                text = "Limit ${formatCurrency(b.limitAmount)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // UNSETTLED DEBTS SECTION
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Unsettled Debts",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimaryDark
                )
                IconButton(onClick = onOpenAddDebt) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Add Debt",
                        tint = TealPrimary
                    )
                }
            }
        }

        val unsettledDebts = debts.filter { !it.isSettled }
        if (unsettledDebts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No unsettled debts! Splendid.", color = TextSecondaryDark)
                }
            }
        } else {
            items(unsettledDebts) { d ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_item_${d.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CoralExpense.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (d.isYouOwe) Icons.Default.CallMade else Icons.Default.CallReceived,
                                    contentDescription = "Debt",
                                    tint = CoralExpense
                                )
                            }
                            Column {
                                Text(
                                    text = d.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                                Text(
                                    text = if (d.isYouOwe) "you owe" else "owes you",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryDark
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatCurrency(d.amount),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = CoralExpense
                            )
                            Button(
                                onClick = { viewModel.settleDebt(d) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Settle", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
