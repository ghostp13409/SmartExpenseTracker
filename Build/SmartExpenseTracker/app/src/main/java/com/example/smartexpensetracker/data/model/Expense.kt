package com.example.smartexpensetracker.data.model

import java.time.LocalDate

data class Expense(
    val id: String,
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val date: LocalDate,
    val timestamp: Long,
    val type: TransactionType = TransactionType.EXPENSE
)