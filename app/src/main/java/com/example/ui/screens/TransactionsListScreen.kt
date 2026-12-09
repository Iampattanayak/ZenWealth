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
import androidx.compose.ui.unit.dp
import com.example.data.DbTransaction
import com.example.ui.FinanceViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsListScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredTransactions by viewModel.filteredTransactions.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategoryFilter.collectAsState()
    val accounts by viewModel.accounts.collectAsState(initial = emptyList())
    val selectedAccountId by viewModel.selectedAccountFilter.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()

    var categoryExpanded by remember { mutableStateOf(false) }
    var accountExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }

    val categories = listOf("All", "Food and Dining", "Shopping", "Travelling", "Rent", "Education", "Medical", "Mobile", "Others")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        // Top Toolbar
        CenterAlignedTopAppBar(
            title = { Text("Transactions Ledger", color = TextPrimaryDark, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimaryDark)
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundDark)
        )

        // Search Bar (matches screenshots!)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Search description or #tags...", color = TextMutedDark) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = TealPrimary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = TextSecondaryDark)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("ledger_search_field"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TealPrimary,
                unfocusedBorderColor = InnerSurfaceDark,
                focusedContainerColor = CardSurfaceDark,
                unfocusedContainerColor = CardSurfaceDark,
                focusedTextColor = TextPrimaryDark,
                unfocusedTextColor = TextPrimaryDark
            ),
            shape = RoundedCornerShape(12.dp)
        )

        // Filters Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Category filter dropdown
            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = { categoryExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceDark),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (selectedCategory == "All") "Categories" else selectedCategory,
                        color = TextPrimaryDark,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TealPrimary, modifier = Modifier.size(14.dp))
                }
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                    modifier = Modifier.background(CardSurfaceDark)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat, color = TextPrimaryDark) },
                            onClick = {
                                viewModel.selectCategoryFilter(cat)
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            // Account filter dropdown
            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = { accountExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceDark),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    val matchingAcc = accounts.find { it.id == selectedAccountId }
                    Text(
                        text = matchingAcc?.name ?: "Accounts",
                        color = TextPrimaryDark,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TealPrimary, modifier = Modifier.size(14.dp))
                }
                DropdownMenu(
                    expanded = accountExpanded,
                    onDismissRequest = { accountExpanded = false },
                    modifier = Modifier.background(CardSurfaceDark)
                ) {
                    DropdownMenuItem(
                        text = { Text("All Accounts", color = TextPrimaryDark) },
                        onClick = {
                            viewModel.selectAccountFilter(null)
                            accountExpanded = false
                        }
                    )
                    accounts.forEach { acc ->
                        DropdownMenuItem(
                            text = { Text(acc.name, color = TextPrimaryDark) },
                            onClick = {
                                viewModel.selectAccountFilter(acc.id)
                                accountExpanded = false
                            }
                        )
                    }
                }
            }

            // Sort order dropdown
            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = { sortExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceDark),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    val label = when (sortOrder) {
                        "DATE_DESC" -> "Newest"
                        "DATE_ASC" -> "Oldest"
                        "AMOUNT_DESC" -> "Highest ₹"
                        "AMOUNT_ASC" -> "Lowest ₹"
                        else -> "Sort"
                    }
                    Text(text = label, color = TextPrimaryDark, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TealPrimary, modifier = Modifier.size(14.dp))
                }
                DropdownMenu(
                    expanded = sortExpanded,
                    onDismissRequest = { sortExpanded = false },
                    modifier = Modifier.background(CardSurfaceDark)
                ) {
                    listOf(
                        "DATE_DESC" to "Newest",
                        "DATE_ASC" to "Oldest",
                        "AMOUNT_DESC" to "Highest ₹",
                        "AMOUNT_ASC" to "Lowest ₹"
                    ).forEach { (code, label) ->
                        DropdownMenuItem(
                            text = { Text(label, color = TextPrimaryDark) },
                            onClick = {
                                viewModel.updateSortOrder(code)
                                sortExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Transactions list view
        if (filteredTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No matching transactions found.", color = TextSecondaryDark)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp, top = 8.dp)
            ) {
                items(filteredTransactions) { tx ->
                    val meta = getCategoryMetadata(tx.category)
                    val accFrom = accounts.find { it.id == tx.accountFromId }
                    val accTo = accounts.find { it.id == tx.accountToId }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ledger_transaction_item_${tx.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Category Icon
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(meta.color.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = meta.icon, contentDescription = tx.category, tint = meta.color)
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.note.ifEmpty { tx.category },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimaryDark
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.AccountBalance, contentDescription = "Account", tint = TextMutedDark, modifier = Modifier.size(12.dp))
                                    Text(
                                        text = if (tx.type == "TRANSFER") {
                                            "${accFrom?.name ?: "Unknown"} ➔ ${accTo?.name ?: "Unknown"}"
                                        } else {
                                            accFrom?.name ?: "Unknown"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondaryDark
                                    )
                                }

                                if (tx.tags.isNotEmpty()) {
                                    Text(
                                        text = tx.tags.split(",").joinToString(" ") { "#${it.trim()}" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TealPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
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

                                val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                                Text(
                                    text = sdf.format(Date(tx.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMutedDark
                                )

                                // Simple delete button
                                IconButton(
                                    onClick = { viewModel.deleteTransaction(tx) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = CoralExpense.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
