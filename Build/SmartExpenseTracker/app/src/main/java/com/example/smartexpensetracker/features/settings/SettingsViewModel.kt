package com.example.smartexpensetracker.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.data.model.UserSettings
import com.example.smartexpensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class SettingsViewModel(
    private val repository: ExpenseRepository = ExpenseRepository()
) : ViewModel() {

    val userSettings: StateFlow<UserSettings> = repository.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings("", "", "", false, false)
        )

    fun updateUserName(name: String) {
        viewModelScope.launch {
            val currentSettings = userSettings.value
            repository.updateUserSettings(currentSettings.copy(userName = name))
        }
    }

    fun updateDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            val currentSettings = userSettings.value
            repository.updateUserSettings(currentSettings.copy(isDarkMode = enabled))
        }
    }

    fun updateCurrency(currency: String) {
        viewModelScope.launch {
            val currentSettings = userSettings.value
            repository.updateUserSettings(currentSettings.copy(currency = currency))
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            val currentSettings = userSettings.value
            repository.updateUserSettings(currentSettings.copy(notificationsEnabled = enabled))
        }
    }

    fun exportData() {
        // TODO: Implement data export functionality
        // For now, this is a placeholder
    }

    fun getAvailableCurrencies(): List<String> {
        return listOf(
            "USD ($)",
            "EUR (€)",
            "GBP (£)",
            "JPY (¥)",
            "CAD (C$)",
            "AUD (A$)"
        )
    }
}