package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.example.ui.FinanceViewModel
import com.example.ui.theme.*

@Composable
fun MoreScreen(
    viewModel: FinanceViewModel,
    onNavigateToTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val syncStatus by viewModel.syncStatus.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    var showPinLockSetting by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // More Screen User Header with Avatar & Sync trigger
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("more_profile_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(TealPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("M", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Muktadi", style = MaterialTheme.typography.titleLarge, color = TextPrimaryDark)
                                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondaryDark, modifier = Modifier.size(16.dp))
                                }
                                Text("mhassan10r@gmail.com", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryDark)
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Encrypted",
                            tint = TealPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // G-Drive backup block (matches screenshots!)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(InnerSurfaceDark)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Last backup:",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryDark
                            )
                            Text(
                                text = syncStatus.replace("Synced (Encrypted)", "G-Drive backup active"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimaryDark,
                                maxLines = 2
                            )
                        }

                        Button(
                            onClick = { viewModel.performCloudSync() },
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            enabled = !isSyncing
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Backup now", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // QUICK TILES SHORTCUTS GRID
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TileItem(icon = Icons.Default.ReceiptLong, label = "Transactions", color = TealPrimary, modifier = Modifier.weight(1f)) {
                        onNavigateToTransactions()
                    }
                    TileItem(icon = Icons.Default.Schedule, label = "Scheduled Txns", color = GoldCredit, modifier = Modifier.weight(1f)) {}
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TileItem(icon = Icons.Default.Savings, label = "Budgets", color = EmeraldIncome, modifier = Modifier.weight(1f)) {}
                    TileItem(icon = Icons.Default.Category, label = "Categories", color = Color(0xFFFF7043), modifier = Modifier.weight(1f)) {}
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TileItem(icon = Icons.Default.Tag, label = "Tags", color = Color(0xFFAB47BC), modifier = Modifier.weight(1f)) {}
                    TileItem(icon = Icons.Default.CallMade, label = "Debts", color = CoralExpense, modifier = Modifier.weight(1f)) {}
                }
            }
        }

        // VIEWS SECTION
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Views", style = MaterialTheme.typography.titleMedium, color = TextPrimaryDark)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ViewItem(icon = Icons.Default.ViewDay, label = "Day", modifier = Modifier.weight(1f))
                    ViewItem(icon = Icons.Default.CalendarMonth, label = "Calendar", modifier = Modifier.weight(1f))
                    ViewItem(icon = Icons.Default.Tune, label = "Custom", modifier = Modifier.weight(1f))
                }
            }
        }

        // MORE OPTIONS SETTINGS LIST
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        showSwitch = true,
                        switchValue = showPinLockSetting,
                        onSwitchChanged = { showPinLockSetting = it },
                        subtitle = "Enable secure biometrics & ledger encryption"
                    )
                    Divider(color = InnerSurfaceDark, thickness = 1.dp)
                    SettingsRow(icon = Icons.Default.CardGiftcard, label = "Gift Premium")
                    Divider(color = InnerSurfaceDark, thickness = 1.dp)
                    SettingsRow(icon = Icons.Default.Star, label = "Rate app")
                    Divider(color = InnerSurfaceDark, thickness = 1.dp)
                    SettingsRow(icon = Icons.Default.RequestQuote, label = "Request & Vote on features")
                    Divider(color = InnerSurfaceDark, thickness = 1.dp)
                    SettingsRow(icon = Icons.Default.Feedback, label = "Query / feedback")
                    Divider(color = InnerSurfaceDark, thickness = 1.dp)
                    SettingsRow(icon = Icons.Default.Help, label = "FAQs")
                    Divider(color = InnerSurfaceDark, thickness = 1.dp)
                    SettingsRow(icon = Icons.Default.Info, label = "About app")
                    Divider(color = InnerSurfaceDark, thickness = 1.dp)
                    SettingsRow(icon = Icons.Default.Logout, label = "Sign out", tint = CoralExpense)
                }
            }
        }
    }
}

@Composable
fun TileItem(
    icon: ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(56.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(16.dp))
            }
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = TextPrimaryDark, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ViewItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = TealPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
        }
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    label: String,
    showSwitch: Boolean = false,
    switchValue: Boolean = false,
    onSwitchChanged: (Boolean) -> Unit = {},
    subtitle: String? = null,
    tint: Color = TextPrimaryDark
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (showSwitch) onSwitchChanged(!switchValue) }
            .padding(vertical = 14.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = if (tint == TextPrimaryDark) TealPrimary else tint, modifier = Modifier.size(20.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.bodyLarge, color = tint, fontWeight = FontWeight.SemiBold)
                if (subtitle != null) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondaryDark)
                }
            }
        }

        if (showSwitch) {
            Switch(
                checked = switchValue,
                onCheckedChange = onSwitchChanged,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TealPrimary,
                    checkedTrackColor = TealPrimary.copy(alpha = 0.3f),
                    uncheckedThumbColor = TextMutedDark,
                    uncheckedTrackColor = InnerSurfaceDark
                )
            )
        } else {
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Go", tint = TextMutedDark, modifier = Modifier.size(16.dp))
        }
    }
}
