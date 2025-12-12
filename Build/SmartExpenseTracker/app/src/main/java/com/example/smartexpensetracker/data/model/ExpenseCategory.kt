package com.example.smartexpensetracker.data.model

enum class ExpenseCategory(val displayName: String, val emoji: String) {
    FOOD("Food", "🍕"),
    TRANSPORT("Transportation", "🚗"),
    ENTERTAINMENT("Entertainment", "🎬"),
    BILLS("Bills", "📄"),
    SHOPPING("Shopping", "🛍️"),
    HEALTH("Health", "🏥"),
    OTHER("Other", "📦")
}