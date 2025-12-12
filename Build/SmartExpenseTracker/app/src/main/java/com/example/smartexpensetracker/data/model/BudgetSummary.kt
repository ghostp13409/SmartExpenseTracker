package com.example.smartexpensetracker.data.model

data class BudgetSummary(
    val totalIncome: Double,
    val totalBudget: Double,
    val totalSpent: Double,
    val remainingBudget: Double,
    val percentageUsed: Float
)