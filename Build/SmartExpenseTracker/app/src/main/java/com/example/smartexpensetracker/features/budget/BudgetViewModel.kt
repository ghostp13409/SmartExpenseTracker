package com.example.smartexpensetracker.features.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.data.model.*
import com.example.smartexpensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class BudgetViewModel(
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

    val categories: StateFlow<List<BudgetCategory>> = repository.budgetCategories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addCategory(category: BudgetCategory) {
        viewModelScope.launch {
            repository.addBudgetCategory(category)
        }
    }

    fun updateCategory(category: BudgetCategory) {
        viewModelScope.launch {
            repository.updateBudgetCategory(category)
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteBudgetCategory(categoryId)
        }
    }

    fun getTotalBudget(): Double {
        return categories.value.sumOf { it.allocatedAmount }
    }

    fun getTotalSpent(): Double {
        return categories.value.sumOf { it.spentAmount }
    }

    fun getRemainingBudget(): Double {
        return getTotalBudget() - getTotalSpent()
    }

    fun getBudgetUsagePercentage(): Float {
        val total = getTotalBudget()
        return if (total > 0) (getTotalSpent() / total * 100).toFloat() else 0f
    }

    fun updateSelectedMonth(month: YearMonth) {
        _selectedMonth.value = month
    }
}