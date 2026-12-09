package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FinanceViewModel
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val viewModel: FinanceViewModel = viewModel()

    val activeTab by viewModel.activeTab.collectAsState()

    // Screen/Modal visibility controllers
    var showAddTransaction by remember { mutableStateOf(false) }
    var showAddAccount by remember { mutableStateOf(false) }
    var showAddBudget by remember { mutableStateOf(false) }
    var showAddDebt by remember { mutableStateOf(false) }
    var viewAllTransactionsScreen by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        bottomBar = {
            if (!viewAllTransactionsScreen) {
                BottomAppBar(
                    containerColor = InnerSurfaceDark,
                    tonalElevation = 0.dp, // Flat clean look matching layout
                    modifier = Modifier
                        .height(80.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // HOME TAB
                        BottomNavItem(
                            icon = Icons.Default.Home,
                            label = "Home",
                            isSelected = activeTab == "HOME",
                            onClick = { viewModel.selectTab("HOME") },
                            modifier = Modifier.testTag("nav_tab_home")
                        )

                        // ANALYSIS TAB
                        BottomNavItem(
                            icon = Icons.Default.TrendingUp,
                            label = "Analysis",
                            isSelected = activeTab == "ANALYSIS",
                            onClick = { viewModel.selectTab("ANALYSIS") },
                            modifier = Modifier.testTag("nav_tab_analysis")
                        )

                        // CENTRED AI SPARKS ADD FAB (Rounded-2xl style)
                        Box(
                            modifier = Modifier
                                .offset(y = (-10).dp) // Floating visual effect
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(TealAccentLight)
                                .border(4.dp, BackgroundDark, RoundedCornerShape(16.dp))
                                .clickable { showAddTransaction = true }
                                .testTag("open_add_transaction_fab"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add transaction",
                                tint = Color(0xFF21005D),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        // ACCOUNTS TAB
                        BottomNavItem(
                            icon = Icons.Default.AccountBalance,
                            label = "Accounts",
                            isSelected = activeTab == "ACCOUNTS",
                            onClick = { viewModel.selectTab("ACCOUNTS") },
                            modifier = Modifier.testTag("nav_tab_accounts")
                        )

                        // MORE TAB
                        BottomNavItem(
                            icon = Icons.Default.Menu,
                            label = "More",
                            isSelected = activeTab == "MORE",
                            onClick = { viewModel.selectTab("MORE") },
                            modifier = Modifier.testTag("nav_tab_more")
                        )
                    }
                }
            }
        },
        containerColor = BackgroundDark,
        contentWindowInsets = WindowInsets.systemBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (viewAllTransactionsScreen) {
                TransactionsListScreen(
                    viewModel = viewModel,
                    onBack = { viewAllTransactionsScreen = false }
                )
            } else {
                when (activeTab) {
                    "HOME" -> HomeScreen(
                        viewModel = viewModel,
                        onSeeAllTransactions = { viewAllTransactionsScreen = true },
                        onOpenAddBudget = { showAddBudget = true },
                        onOpenAddDebt = { showAddDebt = true }
                    )
                    "ANALYSIS" -> AnalysisScreen(viewModel = viewModel)
                    "ACCOUNTS" -> AccountsScreen(
                        viewModel = viewModel,
                        onOpenAddAccount = { showAddAccount = true }
                    )
                    "MORE" -> MoreScreen(
                        viewModel = viewModel,
                        onNavigateToTransactions = { viewAllTransactionsScreen = true }
                    )
                }
            }

            // Overlay Dialog Modals
            if (showAddTransaction) {
                AddTransactionDialog(
                    viewModel = viewModel,
                    onDismiss = { showAddTransaction = false }
                )
            }

            if (showAddAccount) {
                AddAccountDialog(
                    viewModel = viewModel,
                    onDismiss = { showAddAccount = false }
                )
            }

            if (showAddBudget) {
                AddBudgetDialog(
                    viewModel = viewModel,
                    onDismiss = { showAddBudget = false }
                )
            }

            if (showAddDebt) {
                AddDebtDialog(
                    viewModel = viewModel,
                    onDismiss = { showAddDebt = false }
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) Color(0xFFE8DEF8) else Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color(0xFF21005D) else TextSecondaryDark,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isSelected) Color(0xFF1D1B20) else TextSecondaryDark,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
