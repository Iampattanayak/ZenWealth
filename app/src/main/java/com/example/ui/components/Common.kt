package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.*

// Formats a monetary value to standard Indian Rupee format (e.g. ₹1,08,599)
fun formatCurrency(amount: Double): String {
    val isNegative = amount < 0
    val absAmount = kotlin.math.abs(amount)
    val formatted = if (absAmount % 1.0 == 0.0) {
        String.format("%,.0f", absAmount)
    } else {
        String.format("%,.1f", absAmount)
    }
    return if (isNegative) "-₹$formatted" else "₹$formatted"
}

// Category Definition Helper
data class CategoryMetadata(
    val name: String,
    val icon: ImageVector,
    val color: Color
)

fun getCategoryMetadata(categoryName: String): CategoryMetadata {
    return when (categoryName.trim()) {
        "Rent" -> CategoryMetadata("Rent", Icons.Default.Home, Color(0xFF5C6BC0))
        "Food and Dining" -> CategoryMetadata("Food and Dining", Icons.Default.Favorite, Color(0xFFFF7043))
        "Shopping" -> CategoryMetadata("Shopping", Icons.Default.ShoppingCart, Color(0xFF26A69A))
        "Travelling" -> CategoryMetadata("Travelling", Icons.Default.Place, Color(0xFFAB47BC))
        "Education" -> CategoryMetadata("Education", Icons.Default.Edit, Color(0xFF26C6DA))
        "Medical" -> CategoryMetadata("Medical", Icons.Default.Warning, Color(0xFFEC407A))
        "Mobile" -> CategoryMetadata("Mobile", Icons.Default.Send, Color(0xFF29B6F6))
        "Others" -> CategoryMetadata("Others", Icons.Default.MoreVert, Color(0xFF78909C))
        else -> CategoryMetadata(categoryName, Icons.Default.List, TealPrimary)
    }
}

fun getAccountIcon(accountType: String): ImageVector {
    return when (accountType) {
        "BANK" -> Icons.Default.Home
        "CREDIT_CARD" -> Icons.Default.Star
        "WALLET" -> Icons.Default.AccountCircle
        "CASH" -> Icons.Default.Done
        else -> Icons.Default.Home
    }
}

fun getAccountColor(accountType: String): Color {
    return when (accountType) {
        "BANK" -> TealPrimary
        "CREDIT_CARD" -> GoldCredit
        "WALLET" -> TealAccentLight
        "CASH" -> EmeraldIncome
        else -> TextSecondaryDark
    }
}
