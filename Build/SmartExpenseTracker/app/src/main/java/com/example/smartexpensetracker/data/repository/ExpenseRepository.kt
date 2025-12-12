package com.example.smartexpensetracker.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.smartexpensetracker.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

class ExpenseRepository {
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: Flow<List<Expense>> = _expenses

    private val _budgetCategories = MutableStateFlow<List<BudgetCategory>>(emptyList())
    val budgetCategories: Flow<List<BudgetCategory>> = _budgetCategories

    private val _userSettings = MutableStateFlow<UserSettings>(
        UserSettings(
            userName = "Carlos",
            userEmail = "carlos@example.com",
            currency = "USD ($)",
            isDarkMode = false,
            notificationsEnabled = true
        )
    )
    val userSettings: Flow<UserSettings> = _userSettings

    // Income management
    private val _monthlyIncome = MutableStateFlow<Map<String, Double>>(emptyMap())
    val monthlyIncome: Flow<Map<String, Double>> = _monthlyIncome

    init {
        seedSampleData()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun seedSampleData() {
        // Seed expenses
        val sampleExpenses = listOf(
            Expense(
                id = UUID.randomUUID().toString(),
                title = "Pizza Dinner",
                amount = 45.50,
                category = ExpenseCategory.FOOD,
                date = LocalDate.now().minusDays(2),
                timestamp = System.currentTimeMillis() - 172800000
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                title = "Gas Station",
                amount = 65.00,
                category = ExpenseCategory.TRANSPORT,
                date = LocalDate.now().minusDays(1),
                timestamp = System.currentTimeMillis() - 86400000
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                title = "Movie Tickets",
                amount = 28.00,
                category = ExpenseCategory.ENTERTAINMENT,
                date = LocalDate.now().minusDays(3),
                timestamp = System.currentTimeMillis() - 259200000
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                title = "Electricity Bill",
                amount = 120.00,
                category = ExpenseCategory.BILLS,
                date = LocalDate.now().minusDays(5),
                timestamp = System.currentTimeMillis() - 432000000
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                title = "Grocery Shopping",
                amount = 87.43,
                category = ExpenseCategory.SHOPPING,
                date = LocalDate.now().minusDays(1),
                timestamp = System.currentTimeMillis() - 86400000
            )
        )
        _expenses.value = sampleExpenses

        // Seed budget categories
        val sampleCategories = listOf(
            BudgetCategory(
                id = UUID.randomUUID().toString(),
                name = "Food & Dining",
                allocatedAmount = 500.0,
                spentAmount = 152.43,
                icon = "🍕",
                color = null
            ),
            BudgetCategory(
                id = UUID.randomUUID().toString(),
                name = "Transportation",
                allocatedAmount = 300.0,
                spentAmount = 65.00,
                icon = "🚗",
                color = null
            ),
            BudgetCategory(
                id = UUID.randomUUID().toString(),
                name = "Entertainment",
                allocatedAmount = 200.0,
                spentAmount = 28.00,
                icon = "🎬",
                color = null
            ),
            BudgetCategory(
                id = UUID.randomUUID().toString(),
                name = "Bills & Utilities",
                allocatedAmount = 400.0,
                spentAmount = 120.00,
                icon = "📄",
                color = null
            )
        )
        _budgetCategories.value = sampleCategories

        // Seed income
        val currentMonthKey = YearMonth.now().toString()
        _monthlyIncome.value = mapOf(currentMonthKey to 3500.0)
    }

    // Expense operations
    suspend fun addExpense(expense: Expense) {
        _expenses.value = _expenses.value + expense
        updateBudgetSpentAmounts()
    }

    suspend fun updateExpense(expense: Expense) {
        _expenses.value = _expenses.value.map {
            if (it.id == expense.id) expense else it
        }
        updateBudgetSpentAmounts()
    }

    suspend fun deleteExpense(expenseId: String) {
        _expenses.value = _expenses.value.filter { it.id != expenseId }
        updateBudgetSpentAmounts()
    }

    // Budget category operations
    suspend fun addBudgetCategory(category: BudgetCategory) {
        _budgetCategories.value = _budgetCategories.value + category
    }

    suspend fun updateBudgetCategory(category: BudgetCategory) {
        _budgetCategories.value = _budgetCategories.value.map {
            if (it.id == category.id) category else it
        }
        updateBudgetSpentAmounts()
    }

    suspend fun deleteBudgetCategory(categoryId: String) {
        _budgetCategories.value = _budgetCategories.value.filter { it.id != categoryId }
    }

    // User settings operations
    suspend fun updateUserSettings(settings: UserSettings) {
        _userSettings.value = settings
    }

    // Income operations
    suspend fun setMonthlyIncome(month: YearMonth, amount: Double) {
        val key = month.toString()
        val currentIncome = _monthlyIncome.value[key] ?: 0.0
        _monthlyIncome.value = _monthlyIncome.value + (key to (currentIncome + amount))
    }

    suspend fun addIncome(month: YearMonth, amount: Double) {
        setMonthlyIncome(month, amount)
    }

    // Helper methods
    private fun updateBudgetSpentAmounts() {
        val currentExpenses = _expenses.value
        _budgetCategories.value = _budgetCategories.value.map { category ->
            val spentAmount = currentExpenses
                .filter { it.category.name == category.name.split(" ")[0] } // Simple mapping
                .sumOf { it.amount }
            category.copy(spentAmount = spentAmount)
        }
    }

    fun getExpensesForMonth(month: YearMonth): Flow<List<Expense>> {
        return _expenses.map { expenses ->
            expenses.filter { expense ->
                YearMonth.from(expense.date) == month
            }
        }
    }

    fun getBudgetSummaryForMonth(month: YearMonth): Flow<BudgetSummary> {
        return kotlinx.coroutines.flow.combine(
            getExpensesForMonth(month),
            _budgetCategories,
            _monthlyIncome
        ) { expenses, categories, income ->
            val monthKey = month.toString()
            val totalIncome = income[monthKey] ?: 0.0
            val totalBudget = categories.sumOf { it.allocatedAmount }
            val totalSpent = expenses.sumOf { it.amount }
            val remainingBudget = totalIncome - totalSpent
            val percentageUsed = if (totalBudget > 0) (totalSpent / totalBudget * 100).toFloat() else 0f

            BudgetSummary(
                totalIncome = totalIncome,
                totalBudget = totalBudget,
                totalSpent = totalSpent,
                remainingBudget = remainingBudget,
                percentageUsed = percentageUsed
            )
        }
    }

    fun getCategorySpendingForMonth(month: YearMonth): Flow<List<CategorySpending>> {
        return getExpensesForMonth(month).map { expenses ->
            expenses
                .groupBy { it.category }
                .map { (category, expenseList) ->
                    val amount = expenseList.sumOf { it.amount }
                    val totalSpent = expenses.sumOf { it.amount }
                    val percentage = if (totalSpent > 0) (amount / totalSpent * 100).toFloat() else 0f
                    CategorySpending(category, amount, percentage)
                }
                .sortedByDescending { it.amount }
        }
    }
}