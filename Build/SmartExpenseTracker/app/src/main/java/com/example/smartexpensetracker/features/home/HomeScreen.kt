package com.example.smartexpensetracker.features.home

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
import com.example.smartexpensetracker.components.AmountCard
import com.example.smartexpensetracker.components.CategoryPieChart
import com.example.smartexpensetracker.ui.theme.IncomeColor
import com.example.smartexpensetracker.ui.theme.ExpensesColor
import com.example.smartexpensetracker.ui.theme.BudgetColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onNavigateToAddIncome: () -> Unit = {},
    onNavigateToAddExpense: () -> Unit = {},
    onNavigateToReports: () -> Unit = {}
) {
    val budgetSummary by viewModel.budgetSummary.collectAsState()
    val categorySpending by viewModel.categorySpending.collectAsState()
    val userSettings by viewModel.userSettings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Top App Bar with greeting and month selector
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = viewModel.getGreeting(),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = viewModel.getCurrentMonthDisplay(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            )
        )

        // Summary Cards
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Income Card
            AmountCard(
                label = "Total Income",
                amount = budgetSummary.totalIncome,
                icon = androidx.compose.material.icons.Icons.Default.TrendingUp,
                containerColor = IncomeColor,
                progress = null
            )

            // Expenses Card
            AmountCard(
                label = "Total Expenses",
                amount = budgetSummary.totalSpent,
                icon = androidx.compose.material.icons.Icons.Default.TrendingDown,
                containerColor = ExpensesColor,
                progress = budgetSummary.percentageUsed
            )

            // Remaining Budget Card
            AmountCard(
                label = "Remaining Budget",
                amount = budgetSummary.remainingBudget,
                icon = androidx.compose.material.icons.Icons.Default.AccountBalance,
                containerColor = BudgetColor,
                progress = null
            )

            // Spending by Category Section
            if (categorySpending.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Spending by Category",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                CategoryPieChart(
                    data = categorySpending,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Action Buttons
            Spacer(modifier = Modifier.height(24.dp))

            // Add Income and Expense buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateToAddIncome,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = IncomeColor
                    )
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.TrendingUp,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Income")
                }

                OutlinedButton(
                    onClick = onNavigateToAddExpense,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ExpensesColor
                    )
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.TrendingDown,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Expense")
                }
            }

            // View Reports button
            OutlinedButton(
                onClick = onNavigateToReports,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.BarChart,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Reports")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}