package com.example.smartexpensetracker.features.expenses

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

class ExpensesViewModel(
    private val repository: ExpenseRepository = ExpenseRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow<ExpenseCategory?>(null)
    val selectedCategory: StateFlow<ExpenseCategory?> = _selectedCategory

    private val _sortOrder = MutableStateFlow(SortOrder.NEWEST_FIRST)
    val sortOrder: StateFlow<SortOrder> = _sortOrder

    private val _selectedMonth = MutableStateFlow(YearMonth.now())

    val expenses: StateFlow<List<Expense>> = _selectedMonth
        .flatMapLatest { month ->
            combine(
                repository.getExpensesForMonth(month),
                _searchQuery,
                _selectedCategory,
                _sortOrder
            ) { expenses, query, category, sortOrder ->
        var filtered = expenses

        // Apply search filter
        if (query.isNotEmpty()) {
            filtered = filtered.filter { expense ->
                expense.title.contains(query, ignoreCase = true) ||
                expense.category.displayName.contains(query, ignoreCase = true)
            }
        }

        // Apply category filter
        if (category != null) {
            filtered = filtered.filter { it.category == category }
        }

        // Apply sorting
        filtered = when (sortOrder) {
            SortOrder.NEWEST_FIRST -> filtered.sortedByDescending { it.timestamp }
            SortOrder.OLDEST_FIRST -> filtered.sortedBy { it.timestamp }
            SortOrder.HIGHEST_AMOUNT -> filtered.sortedByDescending { it.amount }
            SortOrder.LOWEST_AMOUNT -> filtered.sortedBy { it.amount }
        }

                filtered
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategoryFilter(category: ExpenseCategory?) {
        _selectedCategory.value = category
    }

    fun updateSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            repository.addExpense(expense)
        }
    }

    fun editExpense(expense: Expense) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
        }
    }

    fun getFilteredExpensesCount(): Int {
        return expenses.value.size
    }

    fun getTotalAmount(): Double {
        return expenses.value.sumOf { it.amount }
    }

    fun addIncome(amount: Double) {
        viewModelScope.launch {
            repository.setMonthlyIncome(_selectedMonth.value, amount)
        }
    }
}