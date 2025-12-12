package com.example.smartexpensetracker.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.data.model.*
import com.example.smartexpensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val repository: ExpenseRepository = ExpenseRepository()
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth

    val budgetSummary: StateFlow<BudgetSummary> = _selectedMonth
        .flatMapLatest { month ->
            repository.getBudgetSummaryForMonth(month)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BudgetSummary(0.0, 0.0, 0.0, 0.0, 0f)
        )

    val categorySpending: StateFlow<List<CategorySpending>> = _selectedMonth
        .flatMapLatest { month ->
            repository.getCategorySpendingForMonth(month)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val userSettings: StateFlow<UserSettings> = repository.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings("", "", "", false, false)
        )

    fun updateSelectedMonth(month: YearMonth) {
        _selectedMonth.value = month
    }

    fun getGreeting(): String {
        val userName = userSettings.value.userName
        return if (userName.isNotEmpty()) "Hi, $userName 👋" else "Hi there 👋"
    }

    fun getCurrentMonthDisplay(): String {
        val month = _selectedMonth.value
        return "${month.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${month.year}"
    }
}