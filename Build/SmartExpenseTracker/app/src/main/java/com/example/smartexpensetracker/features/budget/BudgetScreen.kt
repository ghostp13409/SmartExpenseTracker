package com.example.smartexpensetracker.features.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartexpensetracker.ui.theme.SuccessColor
import com.example.smartexpensetracker.ui.theme.WarningColor
import com.example.smartexpensetracker.ui.theme.DangerColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.wear.compose.material3.TextButton
import com.example.smartexpensetracker.data.model.BudgetCategory
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel = viewModel()
) {
    val budgetSummary by viewModel.budgetSummary.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showEditCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<BudgetCategory?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budget") },
                actions = {
                    IconButton(onClick = { showAddCategoryDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Category"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Total Budget Overview Card
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Total Budget: $${String.format("%.2f", viewModel.getTotalBudget())}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Total Spent: $${String.format("%.2f", viewModel.getTotalSpent())}",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { viewModel.getBudgetUsagePercentage() / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = when {
                                viewModel.getBudgetUsagePercentage() < 50 -> SuccessColor
                                viewModel.getBudgetUsagePercentage() < 75 -> WarningColor
                                else -> DangerColor
                            },
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Remaining: $${String.format("%.2f", viewModel.getRemainingBudget())} (${String.format("%.1f", viewModel.getBudgetUsagePercentage())}% used)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Category Cards
            items(categories) { category ->
                BudgetCategoryCard(
                    category = category,
                    onEdit = {
                        editingCategory = category
                        showEditCategoryDialog = true
                    },
                    onDelete = { viewModel.deleteCategory(category.id) }
                )
            }
        }
    }
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AddCategoryDialog(
        onDismiss: () -> Unit,
        onConfirm: (BudgetCategory) -> Unit
    ) {
        var name by remember { mutableStateOf("") }
        var allocatedAmount by remember { mutableStateOf("") }
        var selectedIcon by remember { mutableStateOf("🍽️") }
    
        val icons = listOf("🍽️", "🏠", "🚗", "🎬", "💡", "🛒", "🏥", "✈️", "📚", "🎵")
    
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Add Budget Category") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Category Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
    
                    OutlinedTextField(
                        value = allocatedAmount,
                        onValueChange = { allocatedAmount = it },
                        label = { Text("Budget Amount") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        )
                    )
    
                    // Icon Selector
                    var iconExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = iconExpanded,
                        onExpandedChange = { iconExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = "$selectedIcon",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Icon") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = iconExpanded)
                            },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = iconExpanded,
                            onDismissRequest = { iconExpanded = false }
                        ) {
                            icons.forEach { icon ->
                                DropdownMenuItem(
                                    text = { Text("$icon") },
                                    onClick = {
                                        selectedIcon = icon
                                        iconExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton (
                    onClick = {
                        val amount = allocatedAmount.toDoubleOrNull() ?: 0.0
                        val category = BudgetCategory(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            allocatedAmount = amount,
                            spentAmount = 0.0,
                            icon = selectedIcon,
                            color = Color.Unspecified
                        )
                        onConfirm(category)
                    },
                    enabled = name.isNotEmpty() && allocatedAmount.isNotEmpty()
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        )
    }
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun EditCategoryDialog(
        category: BudgetCategory,
        onDismiss: () -> Unit,
        onConfirm: (BudgetCategory) -> Unit
    ) {
        var name by remember { mutableStateOf(category.name) }
        var allocatedAmount by remember { mutableStateOf(category.allocatedAmount.toString()) }
        var selectedIcon by remember { mutableStateOf(category.icon) }
    
        val icons = listOf("🍽️", "🏠", "🚗", "🎬", "💡", "🛒", "🏥", "✈️", "📚", "🎵")
    
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Edit Budget Category") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Category Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
    
                    OutlinedTextField(
                        value = allocatedAmount,
                        onValueChange = { allocatedAmount = it },
                        label = { Text("Budget Amount") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        )
                    )
    
                    // Icon Selector
                    var iconExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = iconExpanded,
                        onExpandedChange = { iconExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = "$selectedIcon",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Icon") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = iconExpanded)
                            },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = iconExpanded,
                            onDismissRequest = { iconExpanded = false }
                        ) {
                            icons.forEach { icon ->
                                DropdownMenuItem(
                                    text = { Text("$icon") },
                                    onClick = {
                                        selectedIcon = icon
                                        iconExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amount = allocatedAmount.toDoubleOrNull() ?: category.allocatedAmount
                        val updatedCategory = category.copy(
                            name = name,
                            allocatedAmount = amount,
                            icon = selectedIcon
                        )
                        onConfirm(updatedCategory)
                    },
                    enabled = name.isNotEmpty() && allocatedAmount.isNotEmpty()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Category Dialog
    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { category ->
                viewModel.addCategory(category)
                showAddCategoryDialog = false
            }
        )
    }

    // Edit Category Dialog
    if (showEditCategoryDialog && editingCategory != null) {
        EditCategoryDialog(
            category = editingCategory!!,
            onDismiss = {
                showEditCategoryDialog = false
                editingCategory = null
            },
            onConfirm = { updatedCategory ->
                viewModel.updateCategory(updatedCategory)
                showEditCategoryDialog = false
                editingCategory = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BudgetCategoryCard(
    category: BudgetCategory,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (category.allocatedAmount > 0) {
        (category.spentAmount / category.allocatedAmount).toFloat()
    } else 0f

    val progressColor = when {
        progress < 0.5f -> SuccessColor
        progress < 0.75f -> WarningColor
        else -> DangerColor
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with icon, name, and actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = category.icon,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit"
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Spent amount
            Text(
                text = "$${String.format("%.2f", category.spentAmount)} of $${String.format("%.2f", category.allocatedAmount)}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Footer with percentages
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${String.format("%.1f", (1 - progress) * 100)}% remaining",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${String.format("%.1f", progress * 100)}% used",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}