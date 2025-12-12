package com.example.smartexpensetracker.features.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.data.model.*
import com.example.smartexpensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import androidx.compose.ui.graphics.Color

class ReportsViewModel(
    private val repository: ExpenseRepository = ExpenseRepository()
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth

    val avgDailySpend: StateFlow<Double> = repository
        .getExpensesForMonth(_selectedMonth.value)
        .map { expenses ->
            val daysInMonth = _selectedMonth.value.lengthOfMonth()
            val totalSpent = expenses.sumOf { it.amount }
            if (daysInMonth > 0) totalSpent / daysInMonth else 0.0
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val topCategory: StateFlow<String> = repository
        .getCategorySpendingForMonth(_selectedMonth.value)
        .map { categorySpending ->
            categorySpending.maxByOrNull { it.amount }?.category?.displayName ?: "None"
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "None"
        )

    val monthlyChange: StateFlow<Float> = combine(
        repository.getExpensesForMonth(_selectedMonth.value),
        repository.getExpensesForMonth(_selectedMonth.value.minusMonths(1))
    ) { currentMonthExpenses, previousMonthExpenses ->
        val currentTotal = currentMonthExpenses.sumOf { it.amount }
        val previousTotal = previousMonthExpenses.sumOf { it.amount }

        if (previousTotal == 0.0) 0f else {
            ((currentTotal - previousTotal) / previousTotal * 100).toFloat()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0f
    )

    val categorySpending: StateFlow<List<CategorySpending>> = repository
        .getCategorySpendingForMonth(_selectedMonth.value)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateSelectedMonth(month: YearMonth) {
        _selectedMonth.value = month
    }

    fun getMonthlyChangeText(): String {
        val change = monthlyChange.value
        val prefix = if (change >= 0) "+" else ""
        return "${prefix}${String.format("%.1f", change)}%"
    }

    fun getMonthlyChangeColor(): androidx.compose.ui.graphics.Color {
        return when {
            monthlyChange.value > 0 -> androidx.compose.ui.graphics.Color.Red
            monthlyChange.value < 0 -> androidx.compose.ui.graphics.Color.Green
            else -> androidx.compose.ui.graphics.Color.Gray
        }
    }
}