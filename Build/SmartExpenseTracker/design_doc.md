# Expense Tracker App - Design Document

## 1. Application Overview

### 1.1 Purpose
A mobile expense tracking application built with Jetpack Compose and Kotlin that helps users manage their budget, track expenses, and analyze spending patterns.

### 1.2 Technology Stack
- **Framework**: Jetpack Compose
- **Language**: Kotlin
- **Design System**: Material 3 (Material You)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room (SQLite)
- **Navigation**: Jetpack Navigation Compose

---

## 2. Data Models

### 2.1 Expense Entity
```kotlin
data class Expense(
    val id: String,
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val date: LocalDate,
    val timestamp: Long
)
```

### 2.2 Budget Category Entity
```kotlin
data class BudgetCategory(
    val id: String,
    val name: String,
    val allocatedAmount: Double,
    val spentAmount: Double,
    val icon: String, // emoji or icon identifier
    val color: String? // optional custom color
)
```

### 2.3 Expense Category Enum
```kotlin
enum class ExpenseCategory(val displayName: String, val emoji: String) {
    FOOD("Food", "🍕"),
    TRANSPORT("Transportation", "🚗"),
    ENTERTAINMENT("Entertainment", "🎬"),
    BILLS("Bills", "📄"),
    SHOPPING("Shopping", "🛍️"),
    HEALTH("Health", "🏥"),
    OTHER("Other", "📦")
}
```

### 2.4 User Settings
```kotlin
data class UserSettings(
    val userName: String,
    val userEmail: String,
    val currency: String, // "USD ($)", "EUR (€)", etc.
    val isDarkMode: Boolean,
    val notificationsEnabled: Boolean
)
```

### 2.5 Budget Summary
```kotlin
data class BudgetSummary(
    val totalIncome: Double,
    val totalBudget: Double,
    val totalSpent: Double,
    val remainingBudget: Double,
    val percentageUsed: Float
)
```

---

## 3. Application Structure

### 3.1 Navigation Graph
```
Bottom Navigation Bar (5 tabs):
├── Home
├── Expenses
├── Budget
├── Reports
└── Settings
```

### 3.2 Screen Hierarchy
- **HomeScreen**: Overview dashboard
- **ExpensesScreen**: List and manage expenses
- **BudgetScreen**: Manage budget categories
- **ReportsScreen**: Analytics and insights
- **SettingsScreen**: App preferences and user profile

---

## 4. Screen Specifications

### 4.1 Home Screen

#### Layout Structure
```
TopAppBar
└── Greeting with user name ("Hi, Carlos 👋")
└── Month selector dropdown (October 2025)

ScrollableColumn
├── Income Card (Green)
│   ├── Icon + "Total Income"
│   ├── Amount: $3,500
│   └── Progress bar
│
├── Expenses Card (Red)
│   ├── Icon + "Total Expenses"
│   ├── Amount: $302.92
│   └── Progress bar
│
├── Remaining Budget Card (Blue)
│   ├── Icon + "Remaining Budget"
│   ├── Amount: $3,197.08
│   └── Progress bar
│
├── Spending by Category Section
│   ├── Title: "Spending by Category"
│   ├── Pie Chart
│   │   ├── Food: 50% ($152.43)
│   │   ├── Bills: 29%
│   │   ├── Transport: 15%
│   │   └── Entertainment: 5%
│   └── Legend with colors
│
├── Add Expense Button
└── View Reports Button

BottomNavigationBar
```

#### Component Specifications

**Summary Cards**
- Use Material 3 ElevatedCard
- Rounded corners (16dp)
- Padding: 20dp
- Card colors: Green (Income), Red (Expenses), Blue (Remaining)
- Typography: 
  - Label: bodyMedium
  - Amount: displayMedium, bold
- Progress bar: LinearProgressIndicator, height 8dp, rounded

**Pie Chart**
- Canvas-based custom composable
- Display percentages on chart
- Show tooltip on segment hover/tap
- Legend below chart with color indicators

**Action Buttons**
- Full-width
- Material 3 OutlinedButton
- Icon + Text
- 16dp spacing between buttons

---

### 4.2 Expenses Screen

#### Layout Structure
```
TopAppBar
└── Title: "Expenses"
└── Filter icon (trailing)

SearchBar
└── Placeholder: "Search expenses..."

FilterRow
├── Category Dropdown ("All Categories")
└── Sort Dropdown ("Newest First")

LazyColumn (Expense List)
├── ExpenseItem 1
│   ├── Icon (category emoji)
│   ├── Title + Date
│   └── Amount (right-aligned)
│
├── ExpenseItem 2
└── ...

FloatingActionButton
└── Add expense (bottom-right)

BottomNavigationBar
```

#### Component Specifications

**Search Bar**
- Material 3 OutlinedTextField
- Leading icon: Search icon
- Full width with horizontal padding

**Filter Dropdowns**
- Material 3 ExposedDropdownMenuBox
- Show current selection
- Options expand on click

**Expense List Item**
- Material 3 ListItem or custom Card
- Height: 80dp
- Layout: Row
  - Leading: Category icon (emoji, 40dp circle background)
  - Content: Column
    - Title: bodyLarge
    - Date: bodySmall, secondary color
  - Trailing: Amount (headlineSmall, primary color)
- Divider between items

**FAB**
- Material 3 FloatingActionButton
- Icon: Add/Plus icon
- Position: bottom-right with 16dp margin

---

### 4.3 Budget Screen

#### Layout Structure
```
TopAppBar
└── Title: "Budget"
└── Add Category Button (trailing)

ScrollableColumn
├── Total Budget Overview Card
│   ├── Total Budget: $1,100
│   ├── Total Spent: $302.92
│   ├── Progress bar
│   ├── Remaining: $797.08
│   └── Percentage used: 28%
│
├── Category Card 1: Food & Dining
│   ├── Icon + Name
│   ├── Spent: $152.43 of $500.00
│   ├── Progress bar
│   ├── Percentage remaining: 70%
│   ├── Percentage used: 30%
│   └── Actions: Edit, Delete
│
├── Category Card 2: Transportation
├── Category Card 3: Entertainment
└── ...

BottomNavigationBar
```

#### Component Specifications

**Budget Overview Card**
- Material 3 ElevatedCard
- Background: Gradient (primary color)
- Text color: onPrimary
- Padding: 20dp
- Typography:
  - Labels: bodyMedium
  - Amounts: displaySmall, bold

**Category Cards**
- Material 3 OutlinedCard
- Padding: 16dp
- Layout:
  - Header Row: Icon + Name, Edit Icon, Delete Icon
  - Spent amount: bodyLarge
  - Progress bar: 8dp height
  - Footer Row: Remaining % (left), Used % (right)
- Progress bar colors based on usage:
  - < 50%: Success color
  - 50-75%: Warning color
  - > 75%: Error color

**Add Category Button**
- Material 3 FilledTonalButton
- Icon + "Add Category" text
- Top-right in TopAppBar

---

### 4.4 Reports Screen

#### Layout Structure
```
TopAppBar
└── Title: "Reports"
└── Subtitle: "Financial insights & analytics"
└── Month selector (October 2025)

ScrollableColumn
├── Avg. Daily Spend Card
│   ├── Icon
│   ├── Amount: $33.66
│   └── Subtitle: "Per day this month"
│
├── Top Category Card
│   ├── Icon
│   ├── Category: "Food"
│   └── Subtitle: "Highest spending"
│
├── Monthly Change Card
│   ├── Icon (trend)
│   ├── Percentage: -87.4%
│   └── Subtitle: "vs. last month"
│
├── Spending Trends Chart
│   ├── Line/Bar chart
│   └── X-axis: Days/Weeks
│   └── Y-axis: Amount
│
└── Category Breakdown Section
    └── Horizontal bar chart per category

BottomNavigationBar
```

#### Component Specifications

**Metric Cards**
- Material 3 ElevatedCard
- Padding: 20dp
- Layout: Column
  - Icon + Label (Row)
  - Large value (displayMedium)
  - Subtitle (bodySmall, secondary color)
- Card spacing: 12dp vertical

**Charts**
- Use Canvas or library like MPAndroidChart/Vico
- Line chart for trends over time
- Bar chart for category comparison
- Colors from Material 3 theme
- Animate on load

---

### 4.5 Settings Screen

#### Layout Structure
```
TopAppBar
└── Title: "Settings"

ScrollableColumn
├── Profile Section
│   ├── Avatar (circular, with initial)
│   ├── Name: "Carlos"
│   ├── Email: "carlos@example.com"
│   └── Edit button
│
├── Preferences Section
│   ├── Dark Mode Toggle
│   ├── Currency Dropdown (USD ($))
│   └── Notifications Toggle
│
├── Data Management Section
│   └── Export Data Button
│
└── About Section (optional)
    ├── App Version
    └── Terms & Privacy

BottomNavigationBar
```

#### Component Specifications

**Profile Card**
- Material 3 ElevatedCard
- Layout: Row
  - Avatar: 56dp circle, primary color background, white text
  - Column: Name (titleLarge), Email (bodyMedium)
  - Edit IconButton

**Preferences Items**
- Material 3 ListItem or custom Row
- Layout: Icon + Label (left), Control (right)
- Controls:
  - Toggle: Material 3 Switch
  - Dropdown: ExposedDropdownMenuBox
- Divider between items

**Section Headers**
- Typography: labelLarge
- Color: secondary
- Padding: 16dp top, 8dp bottom

**Data Management Buttons**
- Material 3 OutlinedButton
- Full width
- Icon + Text
- 8dp vertical margin

---

## 5. UI Components Library

### 5.1 Reusable Components

#### AmountCard
```kotlin
@Composable
fun AmountCard(
    label: String,
    amount: Double,
    icon: ImageVector,
    containerColor: Color,
    progress: Float? = null
)
```

#### ExpenseListItem
```kotlin
@Composable
fun ExpenseListItem(
    expense: Expense,
    onClick: () -> Unit
)
```

#### BudgetCategoryCard
```kotlin
@Composable
fun BudgetCategoryCard(
    category: BudgetCategory,
    onEdit: () -> Unit,
    onDelete: () -> Unit
)
```

#### MetricCard
```kotlin
@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector
)
```

#### CategoryPieChart
```kotlin
@Composable
fun CategoryPieChart(
    data: List<CategorySpending>,
    modifier: Modifier = Modifier
)
```

---

## 6. Features & Functionality

### 6.1 Core Features

**Expense Management**
- Add new expense (FAB on Expenses screen)
- Edit existing expense (tap on item)
- Delete expense (swipe or edit dialog)
- Search expenses by title
- Filter by category
- Sort by date (newest/oldest), amount (high/low)

**Budget Management**
- Set total budget/income
- Create budget categories
- Allocate amounts to categories
- Edit category budgets
- Delete categories
- Real-time tracking of spent vs. allocated

**Reports & Analytics**
- Average daily spending
- Top spending category
- Month-over-month comparison
- Category breakdown (pie chart)
- Spending trends (line chart)
- Export data (CSV/PDF)

**Settings & Preferences**
- User profile (name, email)
- Dark mode toggle
- Currency selection
- Notification preferences
- Data export

### 6.2 User Interactions

**Add Expense Flow**
1. Tap FAB on Expenses screen
2. Show bottom sheet or dialog:
   - Title field
   - Amount field
   - Category dropdown
   - Date picker
   - Save button
3. Validate input
4. Save to database
5. Update UI and budget calculations

**Edit Budget Category Flow**
1. Tap edit icon on category card
2. Show dialog:
   - Name field (editable)
   - Allocated amount field
   - Icon selector (optional)
   - Save button
3. Validate input
4. Update database
5. Recalculate budget summary

**Month Selection**
- Dropdown on Home and Reports screens
- Filter all data by selected month
- Update all calculations and charts

---

## 7. State Management

### 7.1 ViewModels

#### HomeViewModel
```kotlin
class HomeViewModel : ViewModel() {
    val budgetSummary: StateFlow<BudgetSummary>
    val categorySpending: StateFlow<List<CategorySpending>>
    val selectedMonth: StateFlow<YearMonth>
    
    fun updateSelectedMonth(month: YearMonth)
}
```

#### ExpensesViewModel
```kotlin
class ExpensesViewModel : ViewModel() {
    val expenses: StateFlow<List<Expense>>
    val searchQuery: StateFlow<String>
    val selectedCategory: StateFlow<ExpenseCategory?>
    val sortOrder: StateFlow<SortOrder>
    
    fun updateSearchQuery(query: String)
    fun updateCategoryFilter(category: ExpenseCategory?)
    fun updateSortOrder(order: SortOrder)
    fun addExpense(expense: Expense)
    fun deleteExpense(id: String)
}
```

#### BudgetViewModel
```kotlin
class BudgetViewModel : ViewModel() {
    val budgetSummary: StateFlow<BudgetSummary>
    val categories: StateFlow<List<BudgetCategory>>
    
    fun addCategory(category: BudgetCategory)
    fun updateCategory(category: BudgetCategory)
    fun deleteCategory(id: String)
}
```

#### ReportsViewModel
```kotlin
class ReportsViewModel : ViewModel() {
    val avgDailySpend: StateFlow<Double>
    val topCategory: StateFlow<String>
    val monthlyChange: StateFlow<Float>
    val selectedMonth: StateFlow<YearMonth>
    
    fun updateSelectedMonth(month: YearMonth)
}
```

#### SettingsViewModel
```kotlin
class SettingsViewModel : ViewModel() {
    val userSettings: StateFlow<UserSettings>
    
    fun updateUserName(name: String)
    fun updateDarkMode(enabled: Boolean)
    fun updateCurrency(currency: String)
    fun updateNotifications(enabled: Boolean)
    fun exportData()
}
```

---

## 8. Material 3 Theme Configuration

### 8.1 Color Scheme
- Use Material 3 dynamic color scheme
- Support light and dark mode
- Custom colors for summary cards:
  - Income: Green color family
  - Expenses: Red/Error color family
  - Remaining: Blue/Primary color family

### 8.2 Typography
```kotlin
Typography(
    displayLarge = TextStyle(fontSize = 57.sp, fontWeight = FontWeight.Bold),
    displayMedium = TextStyle(fontSize = 45.sp, fontWeight = FontWeight.Bold),
    displaySmall = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold),
    headlineLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Normal),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
)
```

### 8.3 Shape
```kotlin
Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)
```

---

## 9. Database Schema

### 9.1 Tables

**expenses**
| Column | Type | Constraints |
|--------|------|-------------|
| id | TEXT | PRIMARY KEY |
| title | TEXT | NOT NULL |
| amount | REAL | NOT NULL |
| category | TEXT | NOT NULL |
| date | INTEGER | NOT NULL |
| timestamp | INTEGER | NOT NULL |

**budget_categories**
| Column | Type | Constraints |
|--------|------|-------------|
| id | TEXT | PRIMARY KEY |
| name | TEXT | NOT NULL |
| allocated_amount | REAL | NOT NULL |
| icon | TEXT | NOT NULL |
| color | TEXT | NULL |

**settings**
| Column | Type | Constraints |
|--------|------|-------------|
| id | INTEGER | PRIMARY KEY (always 1) |
| user_name | TEXT | NOT NULL |
| user_email | TEXT | NOT NULL |
| currency | TEXT | NOT NULL |
| is_dark_mode | INTEGER | NOT NULL |
| notifications_enabled | INTEGER | NOT NULL |

**income**
| Column | Type | Constraints |
|--------|------|-------------|
| id | TEXT | PRIMARY KEY |
| amount | REAL | NOT NULL |
| month | INTEGER | NOT NULL (YYYYMM) |

---

## 10. Implementation Notes

### 10.1 Dependencies
```gradle
// Compose
implementation "androidx.compose.ui:ui"
implementation "androidx.compose.material3:material3"
implementation "androidx.compose.ui:ui-tooling-preview"

// Navigation
implementation "androidx.navigation:navigation-compose"

// ViewModel
implementation "androidx.lifecycle:lifecycle-viewmodel-compose"

// Room
implementation "androidx.room:room-runtime"
implementation "androidx.room:room-ktx"
kapt "androidx.room:room-compiler"

// Coroutines
implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android"

// Charts (optional - choose one)
implementation "com.patrykandpatrick.vico:compose"
// OR
implementation "com.github.PhilJay:MPAndroidChart"
```

### 10.2 File Structure
```
app/
├── data/
│   ├── database/
│   │   ├── AppDatabase.kt
│   │   ├── ExpenseDao.kt
│   │   └── BudgetCategoryDao.kt
│   ├── model/
│   │   ├── Expense.kt
│   │   ├── BudgetCategory.kt
│   │   └── UserSettings.kt
│   └── repository/
│       ├── ExpenseRepository.kt
│       └── BudgetRepository.kt
├── ui/
│   ├── navigation/
│   │   └── AppNavigation.kt
│   ├── screens/
│   │   ├── home/
│   │   │   ├── HomeScreen.kt
│   │   │   └── HomeViewModel.kt
│   │   ├── expenses/
│   │   │   ├── ExpensesScreen.kt
│   │   │   └── ExpensesViewModel.kt
│   │   ├── budget/
│   │   │   ├── BudgetScreen.kt
│   │   │   └── BudgetViewModel.kt
│   │   ├── reports/
│   │   │   ├── ReportsScreen.kt
│   │   │   └── ReportsViewModel.kt
│   │   └── settings/
│   │       ├── SettingsScreen.kt
│   │       └── SettingsViewModel.kt
│   ├── components/
│   │   ├── AmountCard.kt
│   │   ├── ExpenseListItem.kt
│   │   ├── BudgetCategoryCard.kt
│   │   ├── CategoryPieChart.kt
│   │   └── MetricCard.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
└── MainActivity.kt
```

### 10.3 Business Logic

**Budget Calculation**
```kotlin
fun calculateBudgetSummary(
    income: Double,
    expenses: List<Expense>,
    categories: List<BudgetCategory>
): BudgetSummary {
    val totalBudget = categories.sumOf { it.allocatedAmount }
    val totalSpent = expenses.sumOf { it.amount }
    val remainingBudget = income - totalSpent
    val percentageUsed = (totalSpent / totalBudget * 100).toFloat()
    
    return BudgetSummary(
        totalIncome = income,
        totalBudget = totalBudget,
        totalSpent = totalSpent,
        remainingBudget = remainingBudget,
        percentageUsed = percentageUsed
    )
}
```

**Category Spending Calculation**
```kotlin
fun calculateCategorySpending(
    expenses: List<Expense>
): List<CategorySpending> {
    return expenses
        .groupBy { it.category }
        .map { (category, expenseList) ->
            CategorySpending(
                category = category,
                amount = expenseList.sumOf { it.amount },
                percentage = (expenseList.sumOf { it.amount } / 
                             expenses.sumOf { it.amount } * 100).toFloat()
            )
        }
        .sortedByDescending { it.amount }
}
```

**Average Daily Spend**
```kotlin
fun calculateAvgDailySpend(
    expenses: List<Expense>,
    month: YearMonth
): Double {
    val daysInMonth = month.lengthOfMonth()
    val totalSpent = expenses.sumOf { it.amount }
    return totalSpent / daysInMonth
}
```

**Month-over-Month Change**
```kotlin
fun calculateMonthlyChange(
    currentMonthExpenses: List<Expense>,
    previousMonthExpenses: List<Expense>
): Float {
    val currentTotal = currentMonthExpenses.sumOf { it.amount }
    val previousTotal = previousMonthExpenses.sumOf { it.amount }
    
    if (previousTotal == 0.0) return 0f
    
    return ((currentTotal - previousTotal) / previousTotal * 100).toFloat()
}
```

---

## 11. Accessibility

### 11.1 Requirements
- All interactive elements must have content descriptions
- Minimum touch target size: 48dp
- Support TalkBack screen reader
- Text must scale with system font size
- Sufficient color contrast ratios (WCAG AA)

### 11.2 Implementation
```kotlin
// Example: Expense list item
ListItem(
    modifier = Modifier
        .semantics {
            contentDescription = "${expense.title}, " +
                "${expense.category.displayName}, " +
                "${expense.amount} dollars, " +
                "${expense.date.format()}"
        }
)

// Example: Button with icon
IconButton(
    onClick = { /* delete */ },
    modifier = Modifier.semantics {
        contentDescription = "Delete category"
    }
)
```

---

## 12. Testing Considerations

### 12.1 Unit Tests
- ViewModel logic
- Repository methods
- Business calculations
- Data transformations

### 12.2 UI Tests
- Navigation flows
- Form validation
- List filtering and sorting
- Dialog interactions

### 12.3 Integration Tests
- Database operations
- End-to-end user flows
- Data persistence

---

## 13. Future Enhancements

### 13.1 Phase 2 Features
- Recurring expenses
- Bill reminders
- Budget goals and savings
- Multiple accounts
- Photo receipts
- Cloud sync

### 13.2 Advanced Analytics
- Year-over-year comparison
- Spending predictions
- Budget recommendations
- Expense trends and patterns

### 13.3 Social Features
- Shared budgets
- Split expenses
- Group tracking

---

## 14. Performance Optimization

### 14.1 Database
- Index on date column for faster queries
- Use transactions for bulk operations
- Lazy loading for large lists

### 14.2 UI
- Remember scroll state
- Use keys in LazyColumn
- Avoid recomposition with remember and derivedStateOf
- Use Flow for reactive data

### 14.3 Memory
- Paginate expense list (LazyPagingItems)
- Cache chart data
- Release resources in onDispose

---

## End of Design Document

This document provides comprehensive specifications for building an expense tracker app with Jetpack Compose. All components use Material 3 design system and follow Android development best practices.