package com.example.smartexpensetracker.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.smartexpensetracker.ui.theme.IncomeColor
import com.example.smartexpensetracker.ui.theme.ExpensesColor
import com.example.smartexpensetracker.ui.theme.BudgetColor
import androidx.compose.ui.text.font.FontWeight

@Composable
fun AmountCard(
    label: String,
    amount: Double,
    icon: ImageVector,
    containerColor: Color = BudgetColor,
    progress: Float? = null,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = containerColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$${String.format("%.2f", amount)}",
                style = MaterialTheme.typography.displayMedium,
                color = containerColor,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )

            progress?.let {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { it / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = containerColor,
                    trackColor = containerColor.copy(alpha = 0.2f)
                )
            }
        }
    }
}