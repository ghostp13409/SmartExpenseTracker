package com.example.smartexpensetracker.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartexpensetracker.data.model.CategorySpending
import com.example.smartexpensetracker.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CategoryPieChart(
    data: List<CategorySpending>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No data to display",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val radius = minOf(canvasWidth, canvasHeight) / 2 * 0.8f
        val center = Offset(canvasWidth / 2, canvasHeight / 2)

        var startAngle = -90f

        data.forEach { item ->
            val sweepAngle = (item.percentage / 100f) * 360f
            val categoryColor = getCategoryColor(item.category)

            // Draw pie slice
            drawArc(
                color = categoryColor,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )

            // Draw percentage text if slice is large enough
            if (item.percentage > 5) {
                val textAngle = startAngle + sweepAngle / 2
                val textRadius = radius * 0.7f
                val textX = center.x + textRadius * cos(Math.toRadians(textAngle.toDouble())).toFloat()
                val textY = center.y + textRadius * sin(Math.toRadians(textAngle.toDouble())).toFloat()

                val percentageText = "${item.percentage.toInt()}%"
                val textLayoutResult = textMeasurer.measure(
                    text = percentageText,
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = Color.White
                    )
                )

                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(
                        textX - textLayoutResult.size.width / 2,
                        textY - textLayoutResult.size.height / 2
                    )
                )
            }

            startAngle += sweepAngle
        }
    }

    // Legend
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        data.forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(getCategoryColor(item.category))
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = item.category.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "$${String.format("%.2f", item.amount)} (${item.percentage.toInt()}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun getCategoryColor(category: com.example.smartexpensetracker.data.model.ExpenseCategory): Color {
    return when (category) {
        com.example.smartexpensetracker.data.model.ExpenseCategory.FOOD -> FoodColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.TRANSPORT -> TransportColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.ENTERTAINMENT -> EntertainmentColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.BILLS -> BillsColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.SHOPPING -> ShoppingColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.HEALTH -> HealthColor
        com.example.smartexpensetracker.data.model.ExpenseCategory.OTHER -> OtherColor
    }
}