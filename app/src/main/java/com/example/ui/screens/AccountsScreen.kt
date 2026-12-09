package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.layout
import com.example.data.DbAccount
import com.example.ui.FinanceViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun AccountsScreen(
    viewModel: FinanceViewModel,
    onOpenAddAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accounts by viewModel.accounts.collectAsState(initial = emptyList())
    var showBalances by remember { mutableStateOf(true) }

    // Aggregate available balance vs credit
    val (availableBalance, availableCredit) = remember(accounts) {
        var bal = 0.0
        var cred = 0.0
        for (acc in accounts) {
            when (acc.type) {
                "BANK", "WALLET", "CASH" -> bal += acc.balance
                "CREDIT_CARD" -> {
                    // Credit card's remaining available spending limit
                    cred += (acc.creditLimit - acc.balance)
                }
            }
        }
        bal to cred
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Accounts Screen Header with "+ Add account" Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "All Accounts",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        tint = TextSecondaryDark,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Button(
                    onClick = onOpenAddAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = InnerSurfaceDark),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_account_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = TealPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add account", color = Color(0xFF21005D), style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Subtitle disclaimer and Show Balance Switch (matches screenshots!)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transactions based balance, actual may vary.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryDark,
                    modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Show balance", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                    Switch(
                        checked = showBalances,
                        onCheckedChange = { showBalances = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TealPrimary,
                            checkedTrackColor = TealPrimary.copy(alpha = 0.3f),
                            uncheckedThumbColor = TextMutedDark,
                            uncheckedTrackColor = InnerSurfaceDark
                        ),
                        modifier = Modifier.scale(0.8f)
                    )
                }
            }
        }

        // Balance summaries layout (Side-by-Side as seen in original app screenshot)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Available Balance Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Available Balance", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                            Icon(imageVector = Icons.Default.Info, contentDescription = "Info", tint = TextMutedDark, modifier = Modifier.size(12.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (showBalances) formatCurrency(availableBalance) else "••••••",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimaryDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Available Credit Card Limit Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Available Credit", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                            Icon(imageVector = Icons.Default.Info, contentDescription = "Info", tint = TextMutedDark, modifier = Modifier.size(12.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (showBalances) formatCurrency(availableCredit) else "••••••",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimaryDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // --- ACCOUNT SECTIONS RENDER ---
        val accountTypes = listOf(
            AccountGroup("Bank Accounts", "BANK", Icons.Default.Home),
            AccountGroup("Credit Cards", "CREDIT_CARD", Icons.Default.Star),
            AccountGroup("Wallets", "WALLET", Icons.Default.AccountCircle),
            AccountGroup("Cash", "CASH", Icons.Default.Done)
        )

        for (group in accountTypes) {
            val groupAccounts = accounts.filter { it.type == group.typeCode }
            if (groupAccounts.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = group.icon, contentDescription = group.name, tint = getAccountColor(group.typeCode), modifier = Modifier.size(18.dp))
                        Text(
                            text = group.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }
                }

                items(groupAccounts) { acc ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("account_item_${acc.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = acc.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimaryDark
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (showBalances) formatCurrency(acc.balance) else "••••••",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (acc.type == "CREDIT_CARD") GoldCredit else TextPrimaryDark
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Details",
                                    tint = TextMutedDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class AccountGroup(
    val name: String,
    val typeCode: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// Helper extension to scale Compose elements
fun Modifier.scale(scale: Float): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                scaleX = scale
                scaleY = scale
            }
        }
    }
)
