package com.example.smartexpensetracker.data.model

import androidx.compose.ui.graphics.Color

data class BudgetCategory(
    val id: String,
    val name: String,
    val allocatedAmount: Double,
    val spentAmount: Double,
    val icon: String, // emoji or icon identifier
    val color: Color? // optional custom color
)