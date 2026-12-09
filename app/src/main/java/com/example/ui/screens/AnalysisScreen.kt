package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.FinanceViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun AnalysisScreen(viewModel: FinanceViewModel, modifier: Modifier = Modifier) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val budgets by viewModel.budgets.collectAsState(initial = emptyList())
    val stats by viewModel.monthlyStats.collectAsState()
    val aiForecast by viewModel.aiForecast.collectAsState()
    val isForecastLoading by viewModel.isForecastLoading.collectAsState()

    var selectedInterval by remember { mutableStateOf("Year") } // Week, Month, Year
    var selectedAnalysisType by remember { mutableStateOf("Spending") } // Spending, Income

    // Grouping spending by category
    val spendingByCategory = remember(transactions, selectedAnalysisType) {
        val total = transactions
            .filter {
                if (selectedAnalysisType == "Spending") it.type == "EXPENSE" else it.type == "INCOME"
            }
            .sumOf { it.amount }

        val groups = transactions
            .filter {
                if (selectedAnalysisType == "Spending") it.type == "EXPENSE" else it.type == "INCOME"
            }
            .groupBy { it.category }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                val pct = if (total > 0) (sum / total) * 100 else 0.0
                CategoryShare(cat, sum, pct)
            }
            .sortedByDescending { it.amount }

        total to groups
    }

    val totalAmount = spendingByCategory.first
    val shares = spendingByCategory.second

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Interval Selector Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardSurfaceDark)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Week", "Month", "Year", "Custom").forEach { interval ->
                    val isSelected = selectedInterval == interval
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) InnerSurfaceDark else Color.Transparent)
                            .clickableWithoutRipple { selectedInterval = interval }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = interval,
                            color = if (isSelected) Color(0xFF21005D) else TextSecondaryDark,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Year Header Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Prev", tint = TextPrimaryDark)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "2026",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Text(
                        text = "${transactions.size} TRANSACTIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondaryDark
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next", tint = TextPrimaryDark)
                }
            }
        }

        // Spending / Income summaries
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("SPENDING", style = MaterialTheme.typography.labelSmall, color = CoralExpense, fontWeight = FontWeight.Bold)
                        Text(formatCurrency(stats.first), style = MaterialTheme.typography.titleLarge, color = TextPrimaryDark, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("INCOME", style = MaterialTheme.typography.labelSmall, color = EmeraldIncome, fontWeight = FontWeight.Bold)
                        Text(formatCurrency(stats.second), style = MaterialTheme.typography.titleLarge, color = TextPrimaryDark, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("NET BALANCE", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark, fontWeight = FontWeight.Bold)
                        Text(formatCurrency(stats.third), style = MaterialTheme.typography.titleLarge, color = if (stats.third >= 0) EmeraldIncome else CoralExpense, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // TREND BAR CHART
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Trends",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(InnerSurfaceDark)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Spending", style = MaterialTheme.typography.labelSmall, color = CoralExpense, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Bar Chart drawn on Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        // Demo monthly values matching screenshot
                        val barValues = listOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 28000.0, 18000.0, 19500.0, 17000.0, 16000.0, 15000.0)
                        val barMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxVal = 35000f
                            val width = size.width
                            val height = size.height
                            val barWidth = width / 15f
                            val gap = (width - (barWidth * barValues.size)) / (barValues.size + 1)

                            // Draw average dashed line (e.g. at 9050 rupees)
                            val avgY = height - (9050f / maxVal * height)
                            drawLine(
                                color = TextSecondaryDark.copy(alpha = 0.5f),
                                start = Offset(0f, avgY),
                                end = Offset(width, avgY),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            )

                            // Draw bars
                            barValues.forEachIndexed { i, value ->
                                val x = gap + i * (barWidth + gap)
                                val barHeight = (value.toFloat() / maxVal) * height
                                val y = height - barHeight

                                if (value > 0) {
                                    drawRoundRect(
                                        color = CoralExpense,
                                        topLeft = Offset(x, y),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                                    )
                                }
                            }
                        }

                        // Average Line Overlay Text label
                        Text(
                            text = "Avg: ₹9,050",
                            color = TextSecondaryDark,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(y = 110.dp) // Offset to overlay average line
                        )
                    }

                    // Month Labels Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec").forEach {
                            Text(text = it, style = MaterialTheme.typography.labelSmall, color = TextMutedDark, fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        // CATEGORIES PIE CHART (Donut)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Categories",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(InnerSurfaceDark)
                                .padding(4.dp)
                        ) {
                            listOf("Spending", "Income").forEach { type ->
                                val isSelected = selectedAnalysisType == type
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) CardSurfaceDark else Color.Transparent)
                                        .clickableWithoutRipple { selectedAnalysisType = type }
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = type,
                                        color = if (isSelected) TealPrimary else TextSecondaryDark,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (shares.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No category division data yet.", color = TextSecondaryDark)
                        }
                    } else {
                        // Render Beautiful Donut Chart on Canvas
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(140.dp)) {
                                var startAngle = 0f
                                shares.forEach { share ->
                                    val sweep = (share.percentage.toFloat() / 100f) * 360f
                                    val meta = getCategoryMetadata(share.category)
                                    drawArc(
                                        color = meta.color,
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        style = Stroke(width = 30f)
                                    )
                                    startAngle += sweep
                                }
                            }

                            // Center label
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondaryDark
                                )
                                Text(
                                    text = formatCurrency(totalAmount),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            }
                        }
                    }
                }
            }
        }

        // PREMIUM AI BUDGET ADVISOR PANEL
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_forecast_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark),
                border = BorderStroke(width = 1.dp, color = TealPrimary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(TealPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Advice",
                                tint = TealPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                             text = "AI Budget Forecasting",
                             style = MaterialTheme.typography.titleMedium,
                             fontWeight = FontWeight.Bold,
                             color = TextPrimaryDark
                        )
                    }

                    Text(
                        text = aiForecast,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimaryDark,
                        lineHeight = 20.sp
                    )

                    Button(
                        onClick = { viewModel.runFinancialForecast() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isForecastLoading
                    ) {
                        if (isForecastLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        } else {
                            Icon(imageVector = Icons.Default.TrendingUp, contentDescription = "Forecast")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Refresh secure AI forecast", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // CATEGORY SPREAD LIST
        item {
            Text(
                text = "Category Share",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimaryDark,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(shares) { share ->
            val meta = getCategoryMetadata(share.category)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurfaceDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(meta.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = meta.icon,
                                contentDescription = share.category,
                                tint = meta.color,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = share.category,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                            Text(
                                text = String.format("%.1f%% of overall spend", share.percentage),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryDark
                            )
                        }
                    }

                    Text(
                        text = formatCurrency(share.amount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }
            }
        }
    }
}

// Data holder for share statistics
data class CategoryShare(
    val category: String,
    val amount: Double,
    val percentage: Double
)

// Extension to avoid ripple
@Composable
fun Modifier.clickableWithoutRipple(onClick: () -> Unit): Modifier {
    return this.clickable(
        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
        indication = null,
        onClick = onClick
    )
}
