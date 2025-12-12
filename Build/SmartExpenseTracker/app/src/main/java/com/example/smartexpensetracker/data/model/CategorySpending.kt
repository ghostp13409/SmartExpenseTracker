package com.example.smartexpensetracker.data.model

data class CategorySpending(
    val category: ExpenseCategory,
    val amount: Double,
    val percentage: Float
)