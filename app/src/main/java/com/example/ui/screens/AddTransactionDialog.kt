package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.FinanceViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    viewModel: FinanceViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accounts by viewModel.accounts.collectAsState(initial = emptyList())
    val aiState by viewModel.aiParsingState.collectAsState()

    // Form states
    var selectedTab by remember { mutableStateOf("EXPENSE") } // EXPENSE, INCOME, TRANSFER
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Food and Dining") }
    var selectedFromAccountId by remember { mutableStateOf<Int?>(null) }
    var selectedToAccountId by remember { mutableStateOf<Int?>(null) }
    var tagsInput by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("12 Jul 2026") }
    var timeStr by remember { mutableStateOf("03:48 PM") }

    // AI Natural Language input text
    var aiTextLine by remember { mutableStateOf("") }

    // Dropdown open states
    var categoryExpanded by remember { mutableStateOf(false) }
    var fromAccountExpanded by remember { mutableStateOf(false) }
    var toAccountExpanded by remember { mutableStateOf(false) }

    // Set default selected account once accounts load
    LaunchedEffect(accounts) {
        if (accounts.isNotEmpty()) {
            if (selectedFromAccountId == null) {
                selectedFromAccountId = accounts.firstOrNull()?.id
            }
            if (selectedToAccountId == null) {
                selectedToAccountId = accounts.getOrNull(1)?.id ?: accounts.firstOrNull()?.id
            }
        }
    }

    // Monitor AI Parse status and auto-fill form fields
    LaunchedEffect(aiState) {
        if (aiState is FinanceViewModel.AiState.Success) {
            val success = aiState as FinanceViewModel.AiState.Success
            selectedCategory = success.category
            amountStr = success.amount.toString()
            note = success.note
            if (success.accountId != 0) {
                selectedFromAccountId = success.accountId
            }
            // Clear status after consuming
            viewModel.clearAiState()
        }
    }

    val categories = listOf("Food and Dining", "Shopping", "Travelling", "Rent", "Education", "Medical", "Mobile", "Others")

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
        content = {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text("Add transaction", color = TextPrimaryDark, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium) },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimaryDark)
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundDark)
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            val amount = amountStr.toDoubleOrNull() ?: 0.0
                            val fromId = selectedFromAccountId ?: 0
                            val toId = if (selectedTab == "TRANSFER") (selectedToAccountId ?: 0) else 0

                            viewModel.addTransaction(
                                type = selectedTab,
                                amount = amount,
                                category = if (selectedTab == "TRANSFER") "Transfer" else selectedCategory,
                                accountFromId = fromId,
                                accountToId = toId,
                                note = note,
                                tags = tagsInput
                            )
                            onDismiss()
                        },
                        containerColor = TealPrimary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .testTag("save_transaction_button")
                            .size(60.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save", modifier = Modifier.size(28.dp))
                    }
                },
                containerColor = BackgroundDark
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    // TABS SELECTOR (Expense, Income, Transfer)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CardSurfaceDark)
                                .padding(4.dp)
                        ) {
                            listOf("EXPENSE", "INCOME", "TRANSFER").forEach { tab ->
                                val isSelected = selectedTab == tab
                                val label = when(tab) {
                                    "EXPENSE" -> "Expense"
                                    "INCOME" -> "Income"
                                    else -> "Transfer"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) InnerSurfaceDark else Color.Transparent)
                                        .clickableWithoutRipple { selectedTab = tab }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color(0xFF21005D) else TextSecondaryDark,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }

                    // DATE & TIME PICKER (Placeholder)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.CalendarToday, contentDescription = "Date", tint = TealPrimary, modifier = Modifier.size(16.dp))
                                    Text(text = dateStr, color = TextPrimaryDark, style = MaterialTheme.typography.bodyLarge)
                                }
                            }

                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.AccessTime, contentDescription = "Time", tint = TealPrimary, modifier = Modifier.size(16.dp))
                                    Text(text = timeStr, color = TextPrimaryDark, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }

                    // AMOUNT BOX
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Amount", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "₹",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = TealPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    BasicTextField(
                                        value = amountStr,
                                        onValueChange = { amountStr = it },
                                        textStyle = MaterialTheme.typography.displayLarge.copy(color = TextPrimaryDark, fontWeight = FontWeight.Bold),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("amount_field"),
                                        cursorBrush = androidx.compose.ui.graphics.SolidColor(TealPrimary)
                                    )
                                }
                            }
                        }
                    }

                    // --- PREMIUM FEATURE: AI AUTO-FILL INPUT ---
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, TealPrimary.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI", tint = TealPrimary, modifier = Modifier.size(16.dp))
                                    Text("AI Natural Language Auto-Fill", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                                }

                                Text(
                                    text = "Type how much you spent, what it was for, and from which account to auto-categorize instantly!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryDark
                                )

                                OutlinedTextField(
                                    value = aiTextLine,
                                    onValueChange = { aiTextLine = it },
                                    placeholder = { Text("e.g., spent 450 on hotel from SBI", color = TextMutedDark) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_input_field"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TealPrimary,
                                        unfocusedBorderColor = InnerSurfaceDark,
                                        focusedTextColor = TextPrimaryDark,
                                        unfocusedTextColor = TextPrimaryDark
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Button(
                                    onClick = { if (aiTextLine.isNotEmpty()) viewModel.runAiAutoFill(aiTextLine) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = aiState !is FinanceViewModel.AiState.Loading
                                ) {
                                    if (aiState is FinanceViewModel.AiState.Loading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                                    } else {
                                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Sparkles")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("AI Auto-Fill Form", fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (aiState is FinanceViewModel.AiState.Error) {
                                    Text(
                                        text = (aiState as FinanceViewModel.AiState.Error).message,
                                        color = CoralExpense,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    // CATEGORY DROPDOWN (Hides if TRANSFER is active!)
                    if (selectedTab != "TRANSFER") {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Category", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryDark)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CardSurfaceDark)
                                        .clickable { categoryExpanded = true }
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val currentMeta = getCategoryMetadata(selectedCategory)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(imageVector = currentMeta.icon, contentDescription = selectedCategory, tint = currentMeta.color, modifier = Modifier.size(18.dp))
                                            Text(text = selectedCategory, color = TextPrimaryDark, style = MaterialTheme.typography.bodyLarge)
                                        }
                                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TextSecondaryDark)
                                    }

                                    DropdownMenu(
                                        expanded = categoryExpanded,
                                        onDismissRequest = { categoryExpanded = false },
                                        modifier = Modifier
                                            .fillMaxWidth(0.9f)
                                            .background(CardSurfaceDark)
                                    ) {
                                        categories.forEach { cat ->
                                            DropdownMenuItem(
                                                text = { Text(cat, color = TextPrimaryDark) },
                                                onClick = {
                                                    selectedCategory = cat
                                                    categoryExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // FROM ACCOUNT DROPDOWN
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(if (selectedTab == "TRANSFER") "From Account" else "Payment Mode / Account", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryDark)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardSurfaceDark)
                                    .clickable { fromAccountExpanded = true }
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val currentAcc = accounts.find { it.id == selectedFromAccountId }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(
                                            imageVector = currentAcc?.let { getAccountIcon(it.type) } ?: Icons.Default.Home,
                                            contentDescription = "Account",
                                            tint = currentAcc?.let { getAccountColor(it.type) } ?: TealPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(text = currentAcc?.name ?: "Select Account", color = TextPrimaryDark, style = MaterialTheme.typography.bodyLarge)
                                    }
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TextSecondaryDark)
                                }

                                DropdownMenu(
                                    expanded = fromAccountExpanded,
                                    onDismissRequest = { fromAccountExpanded = false },
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .background(CardSurfaceDark)
                                ) {
                                    accounts.forEach { acc ->
                                        DropdownMenuItem(
                                            text = { Text("${acc.name} (₹${acc.balance})", color = TextPrimaryDark) },
                                            onClick = {
                                                selectedFromAccountId = acc.id
                                                fromAccountExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TO ACCOUNT DROPDOWN (Only active if TRANSFER is selected!)
                    if (selectedTab == "TRANSFER") {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("To Account", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryDark)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CardSurfaceDark)
                                        .clickable { toAccountExpanded = true }
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val currentAcc = accounts.find { it.id == selectedToAccountId }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(
                                                imageVector = currentAcc?.let { getAccountIcon(it.type) } ?: Icons.Default.Home,
                                                contentDescription = "Account",
                                                tint = currentAcc?.let { getAccountColor(it.type) } ?: TealPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(text = currentAcc?.name ?: "Select Target Account", color = TextPrimaryDark, style = MaterialTheme.typography.bodyLarge)
                                        }
                                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = TextSecondaryDark)
                                    }

                                    DropdownMenu(
                                        expanded = toAccountExpanded,
                                        onDismissRequest = { toAccountExpanded = false },
                                        modifier = Modifier
                                            .fillMaxWidth(0.9f)
                                            .background(CardSurfaceDark)
                                    ) {
                                        accounts.forEach { acc ->
                                            DropdownMenuItem(
                                                text = { Text("${acc.name} (₹${acc.balance})", color = TextPrimaryDark) },
                                                onClick = {
                                                    selectedToAccountId = acc.id
                                                    toAccountExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // NOTES FIELD
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Other details / Notes", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryDark)
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                placeholder = { Text("Write a note...", color = TextMutedDark) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("note_field"),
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
                        }
                    }

                    // TAGS CHIPS ROW (business, kota, vacation matches screenshots!)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Add tags", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryDark)
                            
                            OutlinedTextField(
                                value = tagsInput,
                                onValueChange = { tagsInput = it },
                                placeholder = { Text("e.g. kota, business", color = TextMutedDark) },
                                modifier = Modifier.fillMaxWidth(),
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

                            // Quick select chips as seen in original screens!
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf("business", "kota", "vacation 🌴").forEach { tag ->
                                    val isSelected = tagsInput.contains(tag)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (isSelected) TealPrimary else CardSurfaceDark)
                                            .clickable {
                                                if (isSelected) {
                                                    tagsInput = tagsInput.replace(tag, "").trim().replace(",,", ",").removePrefix(",").removeSuffix(",")
                                                } else {
                                                    tagsInput = if (tagsInput.isEmpty()) tag else "$tagsInput, $tag"
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = "# $tag", color = if (isSelected) Color.White else TextSecondaryDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // ATTACHMENT ACTION
                    item {
                        Card(
                            modifier = Modifier
                                        .fillMaxWidth()
                                .clickable { },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(imageVector = Icons.Default.AttachFile, contentDescription = "Attach", tint = TealPrimary)
                                    Text("Add attachment", color = TextPrimaryDark, style = MaterialTheme.typography.bodyLarge)
                                }
                                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Go", tint = TextMutedDark)
                            }
                        }
                    }
                }
            }
        }
    )
}
