package com.example.smartexpensetracker.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.smartexpensetracker.data.model.Expense
import com.example.smartexpensetracker.ui.theme.*
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun ExpenseListItem(
    expense: Expense,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = when (expense.category) {
        com.example.smartexpensetracker.data.model.ExpenseCategory.FOOD -> FoodColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.TRANSPORT -> TransportColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.ENTERTAINMENT -> EntertainmentColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.BILLS -> BillsColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.SHOPPING -> ShoppingColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.HEALTH -> HealthColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.OTHER -> OtherColor
    }

    ListItem(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(categoryColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = expense.category.emoji,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        },
        headlineContent = {
            Text(
                text = expense.title,
                style = MaterialTheme.typography.bodyLarge
            )
        },
        supportingContent = {
            Text(
                text = expense.date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingContent = {
            Text(
                text = "$${String.format("%.2f", expense.amount)}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    )

    Divider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}