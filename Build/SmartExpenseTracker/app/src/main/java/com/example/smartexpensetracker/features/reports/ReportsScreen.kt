package com.example.smartexpensetracker.features.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartexpensetracker.components.MetricCard
import com.example.smartexpensetracker.components.CategoryPieChart
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = viewModel()
) {
    val avgDailySpend by viewModel.avgDailySpend.collectAsState()
    val topCategory by viewModel.topCategory.collectAsState()
    val monthlyChange by viewModel.monthlyChange.collectAsState()
    val categorySpending by viewModel.categorySpending.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopAppBar(
            title = {
                Column {
                    Text("Reports")
                    Text(
                        "Financial insights & analytics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Metric Cards
            MetricCard(
                title = "Avg. Daily Spend",
                value = "$${String.format("%.2f", avgDailySpend)}",
                subtitle = "Per day this month",
                icon = androidx.compose.material.icons.Icons.Default.TrendingUp
            )

            MetricCard(
                title = "Top Category",
                value = topCategory,
                subtitle = "Highest spending",
                icon = androidx.compose.material.icons.Icons.Default.Star
            )

            MetricCard(
                title = "Monthly Change",
                value = viewModel.getMonthlyChangeText(),
                subtitle = "vs. last month",
                icon = if (monthlyChange >= 0)
                    androidx.compose.material.icons.Icons.Default.TrendingUp
                else
                    androidx.compose.material.icons.Icons.Default.TrendingDown
            )

            // Category Breakdown
            if (categorySpending.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Category Breakdown",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                CategoryPieChart(
                    data = categorySpending,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}