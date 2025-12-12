package com.example.smartexpensetracker.data.model

data class UserSettings(
    val userName: String,
    val userEmail: String,
    val currency: String, // "USD ($)", "EUR (€)", etc.
    val isDarkMode: Boolean,
    val notificationsEnabled: Boolean
)